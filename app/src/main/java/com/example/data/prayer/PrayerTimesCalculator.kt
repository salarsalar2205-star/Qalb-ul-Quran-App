package com.example.data.prayer

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimesCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    fun calculateSchedule(
        city: CityLocation,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        use24HourFormat: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val safeLat = if (city.latitude.isFinite()) city.latitude.coerceIn(-89.9, 89.9) else KAABA_LAT
        val safeLon = if (city.longitude.isFinite()) city.longitude.coerceIn(-180.0, 180.0) else KAABA_LON
        val tz = TimeZone.getTimeZone(city.timeZoneId.ifBlank { TimeZone.getDefault().id })
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val timeZoneHours = tz.getOffset(nowMillis) / 3_600_000.0

        val rawHours = computePrayerHours(
            year = year,
            month = month,
            day = day,
            latitude = safeLat,
            longitude = safeLon,
            timeZone = timeZoneHours,
            method = method,
            asrFactor = asrMethod.shadowFactor
        )

        val dayStart = Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val entries = rawHours.map { (prayer, decimalHour) ->
            val safeDecimal = if (decimalHour.isFinite()) decimalHour else 12.0
            val totalMinutes = ((safeDecimal % 24.0 + 24.0) % 24.0 * 60.0).roundToInt()
            val h = (totalMinutes / 60) % 24
            val m = totalMinutes % 60
            val entryCal = (dayStart.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
            }
            PrayerTimeEntry(
                prayer = prayer,
                hour = h,
                minute = m,
                epochMillis = entryCal.timeInMillis,
                formattedTime = formatHourMinute(h, m, use24HourFormat)
            )
        }

        val upcoming = entries.firstOrNull { it.epochMillis > nowMillis }
        val nextPrayer: PrayerTimeEntry?
        val countdownSeconds: Long

        if (upcoming != null) {
            nextPrayer = upcoming
            countdownSeconds = ((upcoming.epochMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        } else {
            val tomorrowMillis = nowMillis + 86_400_000L
            val tomorrowCal = Calendar.getInstance(tz).apply { timeInMillis = tomorrowMillis }
            val tomorrowHours = computePrayerHours(
                year = tomorrowCal.get(Calendar.YEAR),
                month = tomorrowCal.get(Calendar.MONTH) + 1,
                day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
                latitude = safeLat,
                longitude = safeLon,
                timeZone = tz.getOffset(tomorrowMillis) / 3_600_000.0,
                method = method,
                asrFactor = asrMethod.shadowFactor
            )
            val rawFajr = tomorrowHours.first().second
            val fajrDecimal = if (rawFajr.isFinite()) rawFajr else 5.0
            val fajrMinutes = ((fajrDecimal % 24.0 + 24.0) % 24.0 * 60.0).roundToInt()
            val fajrH = (fajrMinutes / 60) % 24
            val fajrM = fajrMinutes % 60
            val nextFajrCal = (dayStart.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, fajrH)
                set(Calendar.MINUTE, fajrM)
            }
            nextPrayer = PrayerTimeEntry(
                prayer = PrayerName.FAJR,
                hour = fajrH,
                minute = fajrM,
                epochMillis = nextFajrCal.timeInMillis,
                formattedTime = formatHourMinute(fajrH, fajrM, use24HourFormat),
                isNext = true
            )
            countdownSeconds = ((nextFajrCal.timeInMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        }

        val markedEntries = entries.map { entry ->
            entry.copy(isNext = upcoming != null && entry.prayer == upcoming.prayer)
        }

        val gregorianFmt = SimpleDateFormat("EEE, d MMM yyyy", Locale.ENGLISH).apply {
            timeZone = tz
        }

        return DailyPrayerSchedule(
            city = city,
            gregorianDateText = gregorianFmt.format(cal.time),
            hijriDateText = toHijriDateString(year, month, day),
            entries = markedEntries,
            nextPrayer = nextPrayer,
            countdownText = formatCountdown(countdownSeconds)
        )
    }

    fun calculateQiblaBearingDegrees(latitude: Double, longitude: Double): Float {
        if (!latitude.isFinite() || !longitude.isFinite()) return 0f
        val lat1 = Math.toRadians(latitude.coerceIn(-90.0, 90.0))
        val lon1 = Math.toRadians(longitude.coerceIn(-180.0, 180.0))
        val lat2 = Math.toRadians(KAABA_LAT)
        val lon2 = Math.toRadians(KAABA_LON)
        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = Math.toDegrees(atan2(y, x))
        return if (!bearing.isFinite()) 0f else ((bearing + 360.0) % 360.0).toFloat()
    }

    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Int {
        if (!latitude.isFinite() || !longitude.isFinite()) return 0
        val earthRadiusKm = 6371.0
        val safeLat = latitude.coerceIn(-90.0, 90.0)
        val safeLon = longitude.coerceIn(-180.0, 180.0)
        val dLat = Math.toRadians(KAABA_LAT - safeLat)
        val dLon = Math.toRadians(KAABA_LON - safeLon)
        val a = (sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(safeLat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)).coerceIn(0.0, 1.0)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1.0 - a))
        val km = earthRadiusKm * c
        return if (km.isFinite()) km.roundToInt() else 0
    }

    private fun computePrayerHours(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZone: Double,
        method: CalculationMethod,
        asrFactor: Int
    ): List<Pair<PrayerName, Double>> {
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd)

        val dhuhr = fixHour(12.0 + timeZone - longitude / 15.0 - eqt)

        val sunrise = dhuhr - sunAltitudeTime(-0.833, latitude, decl)
        val sunset = dhuhr + sunAltitudeTime(-0.833, latitude, decl)

        val fajr = dhuhr - sunAltitudeTime(-method.fajrAngle, latitude, decl)

        val asrAltitude = Math.toDegrees(
            atan(1.0 / (asrFactor + tan(Math.toRadians(abs(latitude - decl).coerceAtMost(89.9)))))
        )
        val asr = dhuhr + sunAltitudeTime(asrAltitude, latitude, decl)

        val maghrib = sunset
        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            maghrib + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhr + sunAltitudeTime(-(method.ishaAngle ?: 17.0), latitude, decl)
        }

        return listOf(
            PrayerName.FAJR to fajr,
            PrayerName.SUNRISE to sunrise,
            PrayerName.DHUHR to dhuhr,
            PrayerName.ASR to asr,
            PrayerName.MAGHRIB to maghrib,
            PrayerName.ISHA to isha
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = datan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dasin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun sunAltitudeTime(altitudeDeg: Double, latitude: Double, decl: Double): Double {
        val num = dsin(altitudeDeg) - dsin(latitude) * dsin(decl)
        val den = dcos(latitude) * dcos(decl)
        if (!den.isFinite() || abs(den) < 1e-9) return 6.0
        val ratio = num / den
        if (!ratio.isFinite()) return 6.0
        val cosVal = ratio.coerceIn(-0.9999, 0.9999)
        return dacos(cosVal) / 15.0
    }

    private fun formatHourMinute(hour: Int, minute: Int, use24Hour: Boolean): String {
        return if (use24Hour) {
            String.format(Locale.ENGLISH, "%02d:%02d", hour, minute)
        } else {
            val suffix = if (hour >= 12) "PM" else "AM"
            val displayHour = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            String.format(Locale.ENGLISH, "%d:%02d %s", displayHour, minute, suffix)
        }
    }

    private fun formatCountdown(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.ENGLISH, "%02dh %02dm %02ds", hours, minutes, seconds)
    }

    private fun toHijriDateString(gYear: Int, gMonth: Int, gDay: Int): String {
        val m = if (gMonth > 2) gMonth else gMonth + 12
        val y = if (gMonth > 2) gYear else gYear - 1
        val a = y / 100
        val b = 2 - a + (a / 4)
        val jd = (365.25 * (y + 4716)).toInt() + (30.6001 * (m + 1)).toInt() + gDay + b - 1524

        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = (24 * l3) / 709
        val hDay = l3 - (709 * hMonth) / 24
        val hYear = 30 * n + j - 30

        val hijriMonths = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val monthName = hijriMonths.getOrElse(hMonth - 1) { "Muharram" }
        return "$hDay $monthName $hYear AH"
    }

    private fun dsin(d: Double) = sin(d * PI / 180.0)
    private fun dcos(d: Double) = cos(d * PI / 180.0)
    private fun dasin(x: Double) = asin(x) * 180.0 / PI
    private fun dacos(x: Double) = acos(x) * 180.0 / PI
    private fun datan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun fixAngle(a: Double) = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(a: Double) = ((a % 24.0) + 24.0) % 24.0
}
