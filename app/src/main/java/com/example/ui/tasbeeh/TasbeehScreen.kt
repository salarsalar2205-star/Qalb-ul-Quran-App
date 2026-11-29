package com.example.ui.tasbeeh

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.PreferencesRepository
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlayfairFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TasbeehScreen(
    viewModel: TasbeehViewModel,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val activePreset = remember(prefs.selectedDhikrId) {
        DhikrCatalog.findById(prefs.selectedDhikrId)
    }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundPlayer = remember { TasbeehSoundPlayer() }

    DisposableEffect(Unit) {
        onDispose { soundPlayer.release() }
    }

    var pulseTrigger by remember { mutableStateOf(false) }
    var targetCelebration by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showDailyGoalDialog by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pulseTrigger) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tasbeeh_pulse"
    )

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger) {
            delay(90L)
            pulseTrigger = false
        }
    }

    LaunchedEffect(targetCelebration) {
        if (targetCelebration) {
            delay(1800L)
            targetCelebration = false
        }
    }

    val target = prefs.tasbeehTarget.coerceAtLeast(1)
    val cyclePosition = if (prefs.tasbeehCount == 0) 0 else ((prefs.tasbeehCount - 1) % target) + 1
    val completedRounds = prefs.tasbeehCount / target
    val targetFraction = (cyclePosition.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbeeh_sweep"
    )

    val todayKey = PreferencesRepository.currentDayKey()
    val dailyCount = PreferencesRepository.resolveDailyCount(
        storedCount = prefs.dailyDhikrCount,
        storedDateKey = prefs.dailyDhikrDateKey,
        todayKey = todayKey
    )
    val dailyGoal = prefs.dailyDhikrGoal.coerceAtLeast(1)
    val dailyProgress = TasbeehViewModel.computeDailyGoalProgress(dailyCount, dailyGoal)
    val dailyGoalReached = dailyCount >= dailyGoal
    val animatedDailyProgress by animateFloatAsState(
        targetValue = dailyProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "daily_goal_progress"
    )
    val dailyBarColor by animateColorAsState(
        targetValue = if (dailyGoalReached) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "daily_goal_bar_color"
    )
    val sevenDayHistory = remember(prefs.dailyDhikrHistory, dailyCount, dailyGoal, todayKey) {
        PreferencesRepository.buildSevenDayHistory(
            history = prefs.dailyDhikrHistory,
            todayCount = dailyCount,
            dailyGoal = dailyGoal
        )
    }
    val sevenDayTotal = remember(sevenDayHistory) { sevenDayHistory.sumOf { it.count } }
    val sevenDayGoalsMet = remember(sevenDayHistory) { sevenDayHistory.count { it.goalReached } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DHIKR & REMEMBRANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Digital Tasbeeh",
                        fontFamily = PlayfairFontFamily,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Total ${prefs.tasbeehLifetimeCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dhikr Preset Selector
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DhikrCatalog.presets, key = { it.id }) { preset ->
                    val selected = preset.id == activePreset.id
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectPreset(preset) },
                        label = {
                            Text(
                                text = preset.transliteration,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("dhikr_chip_${preset.id}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Active Dhikr Display Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activePreset.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 32.sp,
                        lineHeight = 48.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activePreset.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Interactive Circular Bead Counter
            val ringPrimary = MaterialTheme.colorScheme.primary
            val ringEmerald = MaterialTheme.colorScheme.tertiary
            val ringTrack = MaterialTheme.colorScheme.outline
            val innerFill = MaterialTheme.colorScheme.surfaceContainerLowest
            val innerFillEdge = MaterialTheme.colorScheme.surfaceContainerLow

            Box(
                modifier = Modifier
                    .size(264.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = ringPrimary)
                    ) {
                        pulseTrigger = true
                        viewModel.incrementCount { isMilestone ->
                            if (isMilestone) {
                                targetCelebration = true
                            }
                            if (prefs.hapticEnabled) {
                                runCatching {
                                    haptic.performHapticFeedback(
                                        if (isMilestone) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                    )
                                }
                                triggerTapVibration(context, isMilestone = isMilestone)
                            }
                            if (prefs.tasbeehSoundEnabled) {
                                soundPlayer.play(isMilestone = isMilestone)
                            }
                        }
                    }
                    .testTag("tasbeeh_tap_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    val inset = strokeWidth / 2f + 10.dp.toPx()
                    val diameter = size.minDimension - inset * 2f
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f
                    )
                    val arcSize = Size(diameter, diameter)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = diameter / 2f

                    // Inner warm cream/gold disc with radial depth
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(innerFill, innerFillEdge),
                            center = center,
                            radius = radius - 14.dp.toPx()
                        ),
                        radius = radius - 14.dp.toPx(),
                        center = center
                    )

                    // Subtle 33-bead tick marks around perimeter
                    val tickRadiusOuter = radius + 8.dp.toPx()
                    val tickRadiusInner = radius + 4.dp.toPx()
                    for (i in 0 until 33) {
                        val angleRad = (-90f + (i * 360f / 33f)) * PI.toFloat() / 180f
                        val start = Offset(
                            center.x + tickRadiusInner * cos(angleRad),
                            center.y + tickRadiusInner * sin(angleRad)
                        )
                        val end = Offset(
                            center.x + tickRadiusOuter * cos(angleRad),
                            center.y + tickRadiusOuter * sin(angleRad)
                        )
                        drawLine(
                            color = ringTrack.copy(alpha = 0.7f),
                            start = start,
                            end = end,
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Background track ring
                    drawArc(
                        color = ringTrack.copy(alpha = 0.55f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active gold sweep arc
                    val activeColor = if (targetCelebration) ringEmerald else ringPrimary
                    if (animatedSweep > 0f) {
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        val tipAngleRad = (-90f + animatedSweep) * PI.toFloat() / 180f
                        val tipOffset = Offset(
                            center.x + radius * cos(tipAngleRad),
                            center.y + radius * sin(tipAngleRad)
                        )
                        drawCircle(
                            color = activeColor.copy(alpha = 0.3f),
                            radius = 12.dp.toPx(),
                            center = tipOffset
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.5.dp.toPx(),
                            center = tipOffset
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (targetCelebration) {
                        Text(
                            text = "TARGET COMPLETE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    } else if (completedRounds > 0) {
                        Text(
                            text = "ROUND ${completedRounds + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    Text(
                        text = prefs.tasbeehCount.toString(),
                        fontFamily = PlayfairFontFamily,
                        fontSize = 62.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "$cyclePosition / $target",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tap to count",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Daily Dhikr Goal Progress Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_goal_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (dailyGoalReached) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (dailyGoalReached) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.Flag
                                },
                                contentDescription = null,
                                tint = dailyBarColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DAILY DHIKR GOAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = dailyBarColor,
                                letterSpacing = 1.4.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(
                                0.75.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showDailyGoalDialog = true }
                                .minimumInteractiveComponentSize()
                                .testTag("daily_goal_edit_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit daily dhikr goal",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Set Goal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = dailyCount.toString(),
                                fontFamily = PlayfairFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = " / $dailyGoal",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (dailyGoalReached) {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ) {
                            Text(
                                text = if (dailyGoalReached) {
                                    "100% • Goal Reached"
                                } else {
                                    "${(dailyProgress * 100f).roundToInt()}%"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (dailyGoalReached) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { animatedDailyProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("daily_goal_progress_bar"),
                        color = dailyBarColor,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (dailyGoalReached) {
                            val extra = dailyCount - dailyGoal
                            if (extra > 0) {
                                "MashaAllah — daily goal completed (+$extra extra today)"
                            } else {
                                "MashaAllah — you reached today's dhikr goal"
                            }
                        } else {
                            "${dailyGoal - dailyCount} dhikr remaining to reach today's goal"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Target Selection Row
            Text(
                text = "CYCLE TARGET",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            val presetTargets = listOf(33, 99, 100, 1000)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                presetTargets.forEach { t ->
                    val selected = prefs.tasbeehTarget == t
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setTarget(t) },
                        label = { Text(t.toString()) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        modifier = Modifier.testTag("target_chip_$t")
                    )
                }
                val isCustom = prefs.tasbeehTarget !in presetTargets
                FilterChip(
                    selected = isCustom,
                    onClick = { showCustomTargetDialog = true },
                    label = { Text(if (isCustom) "${prefs.tasbeehTarget}" else "Custom") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.testTag("target_chip_custom")
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Action Buttons (Reset & Quick +1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.resetCurrentCount()
                        if (prefs.hapticEnabled) {
                            runCatching {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            triggerTapVibration(context, isMilestone = false)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("tasbeeh_reset_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Cycle")
                }

                Button(
                    onClick = {
                        pulseTrigger = true
                        viewModel.incrementCount { isMilestone ->
                            if (isMilestone) {
                                targetCelebration = true
                            }
                            if (prefs.hapticEnabled) {
                                runCatching {
                                    haptic.performHapticFeedback(
                                        if (isMilestone) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                    )
                                }
                                triggerTapVibration(context, isMilestone = isMilestone)
                            }
                            if (prefs.tasbeehSoundEnabled) {
                                soundPlayer.play(isMilestone = isMilestone)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("tasbeeh_plus_one_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Text(
                        text = "+1 Count",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tactile & Auditory Feedback Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleHaptic() }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = if (prefs.hapticEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Haptic Feedback",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Light tap pulse • double pattern at 33, 66, 100 & targets",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = prefs.hapticEnabled,
                            onCheckedChange = { viewModel.toggleHaptic() },
                            modifier = Modifier.testTag("tasbeeh_haptic_toggle")
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (!prefs.tasbeehSoundEnabled) {
                                    soundPlayer.play(isMilestone = false)
                                }
                                viewModel.toggleSoundFeedback()
                            }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (prefs.tasbeehSoundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Auditory Feedback",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Soft click on taps • gentle chime at milestones",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = prefs.tasbeehSoundEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    soundPlayer.play(isMilestone = false)
                                }
                                viewModel.toggleSoundFeedback()
                            },
                            modifier = Modifier.testTag("tasbeeh_sound_toggle")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7-Day Dhikr History Log Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_history_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LAST 7 DAYS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.4.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "$sevenDayTotal total • $sevenDayGoalsMet/7 goals",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    sevenDayHistory.forEachIndexed { index, dayEntry ->
                        val rowColor = if (dayEntry.goalReached) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .testTag("history_day_row_${dayEntry.dateKey}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(104.dp)) {
                                Text(
                                    text = dayEntry.displayLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (dayEntry.isToday) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (dayEntry.isToday) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = dayEntry.dateKey,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            LinearProgressIndicator(
                                progress = { dayEntry.progress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = rowColor,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                strokeCap = StrokeCap.Round
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.widthIn(min = 68.dp)
                            ) {
                                if (dayEntry.goalReached) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Goal completed",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = "${dayEntry.count}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (dayEntry.count > 0) rowColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (index < sevenDayHistory.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showCustomTargetDialog) {
        var customInput by remember { mutableStateOf(prefs.tasbeehTarget.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = {
                Text(
                    text = "Custom Tasbeeh Target",
                    fontFamily = PlayfairFontFamily,
                    style = MaterialTheme.typography.headlineLarge
                )
            },
            text = {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 5) {
                            customInput = value
                        }
                    },
                    label = { Text("Target count (1–99,999)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customInput.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            viewModel.setTarget(parsed)
                        }
                        showCustomTargetDialog = false
                    }
                ) {
                    Text("Set Target")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDailyGoalDialog) {
        DailyGoalEditorDialog(
            currentGoal = dailyGoal,
            currentDailyCount = dailyCount,
            onDismiss = { showDailyGoalDialog = false },
            onSaveGoal = { newGoal ->
                viewModel.setDailyDhikrGoal(newGoal)
                showDailyGoalDialog = false
            },
            onResetToday = {
                viewModel.resetDailyCount()
                showDailyGoalDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyGoalEditorDialog(
    currentGoal: Int,
    currentDailyCount: Int,
    onDismiss: () -> Unit,
    onSaveGoal: (Int) -> Unit,
    onResetToday: () -> Unit
) {
    var goalInput by remember(currentGoal) { mutableStateOf(currentGoal.toString()) }
    val quickGoals = listOf(33, 100, 300, 500, 1000)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = {
            Text(
                text = "Daily Dhikr Goal",
                fontFamily = PlayfairFontFamily,
                style = MaterialTheme.typography.headlineLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Set how many dhikr counts you aim to complete each day. Progress resets automatically at midnight.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickGoals.forEach { preset ->
                        val selected = goalInput.toIntOrNull() == preset
                        FilterChip(
                            selected = selected,
                            onClick = { goalInput = preset.toString() },
                            label = { Text(preset.toString()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier.testTag("daily_goal_preset_$preset")
                        )
                    }
                }

                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 5) {
                            goalInput = value
                        }
                    },
                    label = { Text("Daily count target (1–99,999)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_goal_input")
                )

                if (currentDailyCount > 0) {
                    TextButton(
                        onClick = onResetToday,
                        modifier = Modifier.testTag("daily_goal_reset_today_button")
                    ) {
                        Text(
                            text = "Reset today's progress ($currentDailyCount)",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = goalInput.toIntOrNull()
                    if (parsed != null && parsed > 0) {
                        onSaveGoal(parsed)
                    }
                },
                enabled = (goalInput.toIntOrNull() ?: 0) > 0,
                modifier = Modifier.testTag("daily_goal_save_button")
            ) {
                Text("Save Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Suppress("DEPRECATION")
private fun triggerTapVibration(context: Context, isMilestone: Boolean) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (isMilestone) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0L, 45L, 70L, 85L), -1)
                )
            } else {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            }
        } else {
            if (isMilestone) {
                vibrator.vibrate(longArrayOf(0L, 45L, 70L, 85L), -1)
            } else {
                vibrator.vibrate(18L)
            }
        }
    }
}
