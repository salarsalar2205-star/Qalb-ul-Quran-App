package com.example.ui.quran

import android.media.AudioAttributes
import android.media.MediaDataSource
import android.media.MediaPlayer
import com.example.data.quran.QariCatalog
import com.example.data.quran.QariReciter
import com.example.data.quran.SurahCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

enum class PlaybackStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR
}

data class AudioPlaybackUiState(
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val surahNumber: Int = 1,
    val ayahNumber: Int? = null,
    val qari: QariReciter = QariCatalog.reciters.first(),
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val statusMessage: String = "Ready to recite"
)

private sealed interface ResolvedAudioSource {
    data class LocalFile(val file: File) : ResolvedAudioSource
    data class StreamingRange(
        val url: String,
        val totalSize: Long,
        val headPreview: ByteArray
    ) : ResolvedAudioSource
}

class QuranAudioController(
    private val scope: CoroutineScope,
    private val isOnlineProvider: () -> Boolean = { true },
    private val audioCacheDir: File? = null,
    private val httpClient: OkHttpClient = defaultHttpClient()
) {

    private var mediaPlayer: MediaPlayer? = null
    private var activeDataSource: MediaDataSource? = null
    private var progressJob: Job? = null
    private var streamJob: Job? = null
    private val streamGeneration = AtomicLong(0L)

    private val _audioState = MutableStateFlow(AudioPlaybackUiState())
    val audioState: StateFlow<AudioPlaybackUiState> = _audioState

    fun playSurah(surahNumber: Int, qari: QariReciter) {
        val surahMeta = SurahCatalog.getByNumber(surahNumber)
        val candidates = QariCatalog.surahAudioCandidateUrls(qari, surahNumber)
        startStream(
            candidateUrls = candidates,
            cacheFileName = "surah_${qari.id}_$surahNumber.mp3",
            surahNumber = surahNumber,
            ayahNumber = null,
            qari = qari,
            label = "Surah ${surahMeta.transliteration}"
        )
    }

    fun playAyah(surahNumber: Int, ayahNumber: Int, qari: QariReciter) {
        val surahMeta = SurahCatalog.getByNumber(surahNumber)
        val candidates = QariCatalog.ayahAudioCandidateUrls(qari, surahNumber, ayahNumber)
        startStream(
            candidateUrls = candidates,
            cacheFileName = "ayah_${qari.id}_${surahNumber}_$ayahNumber.mp3",
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            qari = qari,
            label = "${surahMeta.transliteration} • Ayah $ayahNumber"
        )
    }

    fun togglePlayPause(currentSurahNumber: Int, qari: QariReciter) {
        val state = _audioState.value
        when (state.status) {
            PlaybackStatus.PLAYING -> {
                runCatching { mediaPlayer?.pause() }
                progressJob?.cancel()
                _audioState.value = state.copy(
                    status = PlaybackStatus.PAUSED,
                    statusMessage = "Paused"
                )
            }
            PlaybackStatus.PAUSED -> {
                val player = mediaPlayer
                if (player != null && state.surahNumber == currentSurahNumber && state.qari.id == qari.id) {
                    val resumed = runCatching {
                        player.start()
                        startProgressPolling()
                        true
                    }.getOrDefault(false)
                    if (resumed) {
                        _audioState.value = state.copy(
                            status = PlaybackStatus.PLAYING,
                            statusMessage = if (state.ayahNumber != null) {
                                "Reciting Ayah ${state.ayahNumber}"
                            } else {
                                "Reciting Surah ${SurahCatalog.getByNumber(currentSurahNumber).transliteration}"
                            }
                        )
                    } else {
                        playSurah(currentSurahNumber, qari)
                    }
                } else {
                    playSurah(currentSurahNumber, qari)
                }
            }
            PlaybackStatus.IDLE, PlaybackStatus.ERROR -> {
                playSurah(currentSurahNumber, qari)
            }
            PlaybackStatus.BUFFERING -> Unit
        }
    }

    fun seekTo(positionMs: Long) {
        val state = _audioState.value
        if (state.status != PlaybackStatus.PLAYING && state.status != PlaybackStatus.PAUSED) {
            return
        }
        val player = mediaPlayer ?: return
        runCatching {
            val dur = player.duration.coerceAtLeast(0)
            if (dur > 0) {
                val clamped = positionMs.toInt().coerceIn(0, dur)
                player.seekTo(clamped)
                _audioState.value = state.copy(positionMs = clamped.toLong())
            }
        }
    }

    fun stop() {
        streamGeneration.incrementAndGet()
        streamJob?.cancel()
        progressJob?.cancel()
        releasePlayerOnly()
        val current = _audioState.value
        _audioState.value = AudioPlaybackUiState(
            status = PlaybackStatus.IDLE,
            surahNumber = current.surahNumber,
            ayahNumber = null,
            qari = current.qari,
            positionMs = 0L,
            durationMs = 0L,
            statusMessage = "Ready to recite"
        )
    }

    fun syncQari(qari: QariReciter) {
        val current = _audioState.value
        if (current.qari.id != qari.id) {
            if (current.status == PlaybackStatus.PLAYING || current.status == PlaybackStatus.PAUSED) {
                if (current.ayahNumber != null) {
                    playAyah(current.surahNumber, current.ayahNumber, qari)
                } else {
                    playSurah(current.surahNumber, qari)
                }
            } else {
                _audioState.value = current.copy(qari = qari)
            }
        }
    }

    private fun startStream(
        candidateUrls: List<String>,
        cacheFileName: String,
        surahNumber: Int,
        ayahNumber: Int?,
        qari: QariReciter,
        label: String
    ) {
        val generation = streamGeneration.incrementAndGet()
        streamJob?.cancel()
        progressJob?.cancel()
        releasePlayerOnly()

        val cachedFile = resolveCachedFileIfValid(cacheFileName)
        if (cachedFile == null && !isOnlineProvider()) {
            _audioState.value = AudioPlaybackUiState(
                status = PlaybackStatus.ERROR,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                qari = qari,
                positionMs = 0L,
                durationMs = 0L,
                statusMessage = OFFLINE_AUDIO_MESSAGE
            )
            return
        }

        _audioState.value = AudioPlaybackUiState(
            status = PlaybackStatus.BUFFERING,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            qari = qari,
            positionMs = 0L,
            durationMs = 0L,
            statusMessage = if (cachedFile != null) "Preparing $label…" else "Connecting $label…"
        )

        streamJob = scope.launch(Dispatchers.Main) {
            try {
                val source = if (cachedFile != null) {
                    ResolvedAudioSource.LocalFile(cachedFile)
                } else {
                    withContext(Dispatchers.IO) {
                        resolveAndPrepareAudioSource(candidateUrls, cacheFileName)
                    }
                }

                if (!isActive || streamGeneration.get() != generation) {
                    return@launch
                }

                if (source == null) {
                    _audioState.value = _audioState.value.copy(
                        status = PlaybackStatus.ERROR,
                        statusMessage = if (!isOnlineProvider()) {
                            OFFLINE_AUDIO_MESSAGE
                        } else {
                            UNAVAILABLE_AUDIO_MESSAGE
                        }
                    )
                    return@launch
                }

                startMediaPlayerWithSource(
                    source = source,
                    generation = generation,
                    label = label
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                if (streamGeneration.get() == generation) {
                    releasePlayerOnly()
                    _audioState.value = _audioState.value.copy(
                        status = PlaybackStatus.ERROR,
                        statusMessage = UNAVAILABLE_AUDIO_MESSAGE
                    )
                }
            }
        }
    }

    private fun startMediaPlayerWithSource(
        source: ResolvedAudioSource,
        generation: Long,
        label: String
    ) {
        releasePlayerOnly()
        val player = MediaPlayer()
        mediaPlayer = player

        runCatching {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )

            when (source) {
                is ResolvedAudioSource.LocalFile -> {
                    FileInputStream(source.file).use { fis ->
                        player.setDataSource(fis.fd)
                    }
                }
                is ResolvedAudioSource.StreamingRange -> {
                    val dataSource = OkHttpRangeMediaDataSource(
                        httpClient = httpClient,
                        url = source.url,
                        totalSize = source.totalSize,
                        headPreview = source.headPreview
                    )
                    activeDataSource = dataSource
                    player.setDataSource(dataSource)
                }
            }

            player.setOnPreparedListener { mp ->
                if (mediaPlayer !== mp || streamGeneration.get() != generation) {
                    return@setOnPreparedListener
                }
                runCatching {
                    mp.start()
                    _audioState.value = _audioState.value.copy(
                        status = PlaybackStatus.PLAYING,
                        durationMs = mp.duration.toLong().coerceAtLeast(0L),
                        positionMs = 0L,
                        statusMessage = "Reciting $label"
                    )
                    startProgressPolling()
                }.onFailure {
                    progressJob?.cancel()
                    releasePlayerOnly()
                    _audioState.value = _audioState.value.copy(
                        status = PlaybackStatus.ERROR,
                        statusMessage = UNAVAILABLE_AUDIO_MESSAGE
                    )
                }
            }

            player.setOnCompletionListener { mp ->
                if (mediaPlayer !== mp || streamGeneration.get() != generation) {
                    return@setOnCompletionListener
                }
                progressJob?.cancel()
                _audioState.value = _audioState.value.copy(
                    status = PlaybackStatus.IDLE,
                    positionMs = 0L,
                    statusMessage = "Recitation finished"
                )
            }

            player.setOnErrorListener { mp, _, _ ->
                if (mediaPlayer !== mp || streamGeneration.get() != generation) {
                    return@setOnErrorListener true
                }
                progressJob?.cancel()
                releasePlayerOnly()
                _audioState.value = _audioState.value.copy(
                    status = PlaybackStatus.ERROR,
                    statusMessage = if (!isOnlineProvider()) {
                        OFFLINE_AUDIO_MESSAGE
                    } else {
                        UNAVAILABLE_AUDIO_MESSAGE
                    }
                )
                true
            }

            player.prepareAsync()
        }.onFailure {
            releasePlayerOnly()
            _audioState.value = _audioState.value.copy(
                status = PlaybackStatus.ERROR,
                statusMessage = UNAVAILABLE_AUDIO_MESSAGE
            )
        }
    }

    private fun resolveCachedFileIfValid(cacheFileName: String): File? {
        val dir = audioCacheDir ?: return null
        val file = File(dir, cacheFileName)
        if (!file.exists() || file.length() < MIN_VALID_AUDIO_BYTES) return null
        val valid = runCatching {
            FileInputStream(file).use { fis ->
                val header = ByteArray(4096)
                val read = fis.read(header)
                read > 0 && isLikelyValidMp3Payload(header, read, "audio/mpeg")
            }
        }.getOrDefault(false)
        if (!valid) {
            runCatching { file.delete() }
            return null
        }
        file.setLastModified(System.currentTimeMillis())
        return file
    }

    private fun resolveAndPrepareAudioSource(
        candidateUrls: List<String>,
        cacheFileName: String
    ): ResolvedAudioSource? {
        for (url in candidateUrls) {
            val resolved = probeAndBuildSource(url, cacheFileName)
            if (resolved != null) return resolved
        }
        return null
    }

    private fun probeAndBuildSource(
        url: String,
        cacheFileName: String
    ): ResolvedAudioSource? {
        val probeReq = Request.Builder()
            .url(url)
            .header("Range", "bytes=0-${PROBE_BYTES - 1}")
            .build()

        return runCatching {
            httpClient.newCall(probeReq).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val contentType = response.header("Content-Type")
                val body = response.body ?: return@use null

                val isPartial = response.code == 206
                val contentRangeTotal = parseTotalSizeFromContentRange(response.header("Content-Range"))
                val contentLength = response.header("Content-Length")?.toLongOrNull() ?: -1L
                val totalSize = if (isPartial) {
                    contentRangeTotal
                } else {
                    contentLength
                }

                val stream = body.byteStream()
                val firstChunk = readUpToBytes(stream, PROBE_BYTES)
                if (!isLikelyValidMp3Payload(firstChunk, firstChunk.size, contentType)) {
                    return@use null
                }

                // If server ignored Range (200 OK) or total MP3 is small (<= 4 MB), cache to disk
                // so MediaPlayer uses a pure local FileDescriptor with zero native HTTP usage.
                if (!isPartial) {
                    val targetFile = createCacheTargetFile(cacheFileName)
                    val tmpFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
                    var writtenBytes = 0L
                    val success = runCatching {
                        FileOutputStream(tmpFile).use { out ->
                            out.write(firstChunk)
                            writtenBytes += firstChunk.size
                            val buffer = ByteArray(16_384)
                            while (true) {
                                val read = stream.read(buffer)
                                if (read == -1) break
                                out.write(buffer, 0, read)
                                writtenBytes += read
                                if (writtenBytes > MAX_FULL_DOWNLOAD_FALLBACK_BYTES) {
                                    return@runCatching false
                                }
                            }
                            out.fd.sync()
                        }
                        writtenBytes >= MIN_VALID_AUDIO_BYTES
                    }.getOrDefault(false)

                    if (success && finalizeTempCacheFile(tmpFile, targetFile)) {
                        return@use ResolvedAudioSource.LocalFile(targetFile)
                    } else {
                        runCatching { tmpFile.delete() }
                        return@use null
                    }
                }

                if (totalSize in MIN_VALID_AUDIO_BYTES..MAX_DIRECT_CACHE_BYTES) {
                    val downloaded = downloadCompleteFile(url, cacheFileName, firstChunk)
                    if (downloaded != null) {
                        return@use ResolvedAudioSource.LocalFile(downloaded)
                    }
                }

                if (totalSize >= MIN_VALID_AUDIO_BYTES) {
                    return@use ResolvedAudioSource.StreamingRange(
                        url = url,
                        totalSize = totalSize,
                        headPreview = firstChunk
                    )
                }

                null
            }
        }.getOrNull()
    }

    private fun downloadCompleteFile(
        url: String,
        cacheFileName: String,
        firstChunk: ByteArray
    ): File? {
        val targetFile = createCacheTargetFile(cacheFileName)
        val tmpFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        val req = Request.Builder()
            .url(url)
            .header("Range", "bytes=${firstChunk.size}-")
            .build()

        val ok = runCatching {
            httpClient.newCall(req).execute().use { response ->
                if (!response.isSuccessful && response.code != 416) return@use false
                FileOutputStream(tmpFile).use { out ->
                    out.write(firstChunk)
                    if (response.code == 206) {
                        response.body?.byteStream()?.use { input ->
                            val buf = ByteArray(16_384)
                            while (true) {
                                val n = input.read(buf)
                                if (n == -1) break
                                out.write(buf, 0, n)
                            }
                        }
                    } else if (response.code == 200) {
                        // Server returned full body from 0; rewrite cleanly
                        tmpFile.outputStream().use { fullOut ->
                            response.body?.byteStream()?.copyTo(fullOut)
                        }
                        return@use tmpFile.length() >= MIN_VALID_AUDIO_BYTES
                    }
                    out.fd.sync()
                }
                tmpFile.length() >= MIN_VALID_AUDIO_BYTES
            }
        }.getOrDefault(false)

        return if (ok && finalizeTempCacheFile(tmpFile, targetFile)) {
            targetFile
        } else {
            runCatching { tmpFile.delete() }
            null
        }
    }

    private fun createCacheTargetFile(cacheFileName: String): File {
        val dir = audioCacheDir?.apply { mkdirs() }
            ?: File(System.getProperty("java.io.tmpdir") ?: "/tmp", "qalb_audio_cache").apply { mkdirs() }
        return File(dir, cacheFileName)
    }

    private fun finalizeTempCacheFile(tmpFile: File, targetFile: File): Boolean {
        if (!tmpFile.exists()) return false
        if (targetFile.exists()) {
            runCatching { targetFile.delete() }
        }
        val renamed = tmpFile.renameTo(targetFile)
        if (renamed) {
            trimCacheDirectory(targetFile.parentFile)
        } else {
            runCatching { tmpFile.delete() }
        }
        return renamed
    }

    private fun trimCacheDirectory(dir: File?) {
        dir ?: return
        runCatching {
            val files = dir.listFiles()?.filter { it.isFile && it.name.endsWith(".mp3") } ?: return
            var total = files.sumOf { it.length() }
            if (total <= MAX_CACHE_DIR_BYTES) return
            for (oldest in files.sortedBy { it.lastModified() }) {
                if (total <= MAX_CACHE_DIR_BYTES) break
                val len = oldest.length()
                if (oldest.delete()) {
                    total -= len
                }
            }
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                val mp = mediaPlayer
                val current = _audioState.value
                if (mp != null && current.status == PlaybackStatus.PLAYING) {
                    runCatching {
                        val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                        val dur = mp.duration.toLong().coerceAtLeast(0L)
                        _audioState.value = _audioState.value.copy(
                            positionMs = pos,
                            durationMs = dur
                        )
                    }
                }
                delay(400L)
            }
        }
    }

    private fun releasePlayerOnly() {
        val player = mediaPlayer
        mediaPlayer = null
        val dataSource = activeDataSource
        activeDataSource = null

        if (player != null) {
            runCatching {
                player.setOnPreparedListener(null)
                player.setOnCompletionListener(null)
                player.setOnErrorListener(null)
                player.release()
            }
        }
        if (dataSource != null) {
            runCatching { dataSource.close() }
        }
    }

    fun release() {
        streamGeneration.incrementAndGet()
        streamJob?.cancel()
        progressJob?.cancel()
        releasePlayerOnly()
    }

    private class OkHttpRangeMediaDataSource(
        private val httpClient: OkHttpClient,
        private val url: String,
        private val totalSize: Long,
        private val headPreview: ByteArray
    ) : MediaDataSource() {

        private val lock = Any()
        private val chunkCache = object : LinkedHashMap<Long, ByteArray>(16, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, ByteArray>?): Boolean {
                return size > MAX_CHUNKS_IN_MEMORY
            }
        }

        @Volatile
        private var closed = false

        override fun getSize(): Long = totalSize

        override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
            if (closed) return -1
            if (position < 0L || size <= 0) return 0
            if (position >= totalSize) return -1

            val maxReadable = minOf(size.toLong(), totalSize - position).toInt()
            if (maxReadable <= 0) return -1

            if (position < headPreview.size) {
                val posInt = position.toInt()
                val copyLen = minOf(maxReadable, headPreview.size - posInt)
                System.arraycopy(headPreview, posInt, buffer, offset, copyLen)
                return copyLen
            }

            val chunkIndex = position / STREAM_CHUNK_BYTES
            val chunkStart = chunkIndex * STREAM_CHUNK_BYTES
            val chunk = getOrFetchChunk(chunkIndex, chunkStart)
                ?: throw IOException("Failed to fetch audio chunk at $chunkStart")

            val offsetInChunk = (position - chunkStart).toInt()
            if (offsetInChunk >= chunk.size) return -1
            val copyLen = minOf(maxReadable, chunk.size - offsetInChunk)
            System.arraycopy(chunk, offsetInChunk, buffer, offset, copyLen)
            return copyLen
        }

        private fun getOrFetchChunk(chunkIndex: Long, chunkStart: Long): ByteArray? {
            synchronized(lock) {
                if (closed) return null
                chunkCache[chunkIndex]?.let { return it }
            }

            val chunkEnd = minOf(totalSize - 1L, chunkStart + STREAM_CHUNK_BYTES - 1L)
            var fetched: ByteArray? = null
            for (attempt in 0..1) {
                if (closed) return null
                fetched = fetchRangeBytes(chunkStart, chunkEnd)
                if (fetched != null) break
            }
            val result = fetched ?: return null

            synchronized(lock) {
                if (!closed) {
                    chunkCache[chunkIndex] = result
                }
            }
            return result
        }

        private fun fetchRangeBytes(start: Long, end: Long): ByteArray? {
            val req = Request.Builder()
                .url(url)
                .header("Range", "bytes=$start-$end")
                .build()
            return runCatching {
                httpClient.newCall(req).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val bytes = response.body?.bytes() ?: return@use null
                    if (bytes.isEmpty()) null else bytes
                }
            }.getOrNull()
        }

        override fun close() {
            closed = true
            synchronized(lock) {
                chunkCache.clear()
            }
        }
    }

    companion object {
        const val OFFLINE_AUDIO_MESSAGE =
            "You're offline. Audio recitation requires an internet connection."
        const val UNAVAILABLE_AUDIO_MESSAGE =
            "Audio stream unavailable right now. Check connection & retry."

        private const val PROBE_BYTES = 65_536
        private const val STREAM_CHUNK_BYTES = 262_144L
        private const val MAX_CHUNKS_IN_MEMORY = 16
        private const val MIN_VALID_AUDIO_BYTES = 256L
        private const val MAX_DIRECT_CACHE_BYTES = 4L * 1024L * 1024L
        private const val MAX_FULL_DOWNLOAD_FALLBACK_BYTES = 24L * 1024L * 1024L
        private const val MAX_CACHE_DIR_BYTES = 40L * 1024L * 1024L

        fun defaultHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("User-Agent", "QalbUlQuran/1.0 (Android)")
                        .header("Accept", "audio/mpeg, audio/*;q=0.9, */*;q=0.5")
                        .build()
                    chain.proceed(req)
                }
                .build()
        }

        internal fun parseTotalSizeFromContentRange(header: String?): Long {
            if (header.isNullOrBlank()) return -1L
            val slashIdx = header.lastIndexOf('/')
            if (slashIdx < 0 || slashIdx == header.lastIndex) return -1L
            return header.substring(slashIdx + 1).trim().toLongOrNull() ?: -1L
        }

        internal fun isLikelyValidMp3Payload(
            bytes: ByteArray,
            length: Int,
            contentType: String?
        ): Boolean {
            if (length < 4) return false
            val ct = contentType?.lowercase().orEmpty()
            if (ct.contains("text/html") ||
                ct.contains("application/json") ||
                ct.contains("application/xml") ||
                ct.contains("text/xml") ||
                ct.contains("text/plain")
            ) {
                return false
            }

            // Reject HTML/JSON/XML error pages disguised without strict Content-Type
            var nonWs = 0
            while (nonWs < length && nonWs < 64 &&
                (bytes[nonWs] == ' '.code.toByte() ||
                    bytes[nonWs] == '\n'.code.toByte() ||
                    bytes[nonWs] == '\r'.code.toByte() ||
                    bytes[nonWs] == '\t'.code.toByte())
            ) {
                nonWs++
            }
            if (nonWs < length) {
                val firstChar = bytes[nonWs].toInt().toChar()
                if (firstChar == '<' || firstChar == '{') {
                    return false
                }
            }

            if (ct.startsWith("audio/")) {
                return true
            }

            // Look for ID3 tag or MPEG audio frame sync
            val scanLimit = minOf(length, 4096)
            for (i in 0 until scanLimit - 2) {
                if (bytes[i] == 'I'.code.toByte() &&
                    bytes[i + 1] == 'D'.code.toByte() &&
                    bytes[i + 2] == '3'.code.toByte()
                ) {
                    return true
                }
                val b0 = bytes[i].toInt() and 0xFF
                val b1 = bytes[i + 1].toInt() and 0xFF
                val b2 = bytes[i + 2].toInt() and 0xFF
                if (b0 == 0xFF && (b1 and 0xE0) == 0xE0 && (b1 and 0x06) != 0 && (b2 and 0x0C) != 0x0C) {
                    return true
                }
            }
            return false
        }

        private fun readUpToBytes(input: java.io.InputStream, maxBytes: Int): ByteArray {
            val out = ByteArrayOutputStream(minOf(maxBytes, 16_384))
            val buf = ByteArray(8_192)
            var total = 0
            while (total < maxBytes) {
                val toRead = minOf(buf.size, maxBytes - total)
                val n = input.read(buf, 0, toRead)
                if (n == -1) break
                out.write(buf, 0, n)
                total += n
            }
            return out.toByteArray()
        }
    }
}
