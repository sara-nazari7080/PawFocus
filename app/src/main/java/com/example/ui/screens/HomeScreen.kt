package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SessionRewardSummary
import com.example.data.model.SessionType
import com.example.data.model.TaskItem
import com.example.data.model.UserPreferences
import com.example.ui.components.KawaiiPuppyStage
import com.example.ui.theme.PawFocusTheme
import com.example.ui.theme.TimerDisplayStyle
import com.example.ui.viewmodel.ProductivityStats
import com.example.ui.viewmodel.PuppyActivity
import com.example.ui.viewmodel.TimerUiState

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    timerState: TimerUiState,
    puppyActivity: PuppyActivity,
    tasks: List<TaskItem>,
    stats: ProductivityStats,
    onSelectSessionType: (SessionType) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onPetPuppy: () -> Unit,
    onSelectTask: (Long) -> Unit,
    onDismissCelebration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors
    val pendingTasks = tasks.filter { !it.completed }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(extended.canvasTop, extended.canvasBottom)
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // TOP: Small PawFocus Logo + Friendly Greeting + Today's Progress Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = extended.dustyPinkSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.8.dp, extended.outline),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = stringResource(R.string.app_name),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Hi ${prefs.greetingName}! ${prefs.puppyName} is ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Treats pill
                Surface(
                    color = extended.butterYellowSoft,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.6.dp, extended.outline),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Treats",
                            tint = extended.outline,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${prefs.points}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Today's Progress Indicator Pill Card
            Surface(
                color = extended.cardIvory,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.8.dp, extended.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Today's Study Goal",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${stats.todayFocusMinutes} / ${prefs.dailyGoalMinutes} min · ${stats.todaySessionsCount} poms",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    val goalProgress = (stats.todayFocusMinutes.toFloat() / prefs.dailyGoalMinutes.coerceAtLeast(15).toFloat()).coerceIn(0f, 1f)
                    val animatedGoal by animateFloatAsState(
                        targetValue = goalProgress,
                        animationSpec = tween(500),
                        label = "goal_bar",
                    )
                    LinearProgressIndicator(
                        progress = { animatedGoal },
                        color = extended.dustyPink,
                        trackColor = extended.dustyPinkSoft,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                }
            }

            // CENTER: Large Rounded Timer Card with Decorative Stars, Hearts, Clouds & Flowers
            Surface(
                color = extended.cardIvory,
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(2.dp, extended.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Decorative header strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Cloud, contentDescription = null, tint = extended.lavender, modifier = Modifier.size(18.dp))
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = extended.butterYellow, modifier = Modifier.size(16.dp))
                        }
                        Surface(
                            color = when (timerState.sessionType) {
                                SessionType.FOCUS -> extended.dustyPinkSoft
                                SessionType.SHORT_BREAK -> extended.sageMintSoft
                                SessionType.LONG_BREAK -> extended.lavenderSoft
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.3.dp, extended.outline),
                        ) {
                            Text(
                                text = timerState.sessionType.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = extended.dustyPink, modifier = Modifier.size(16.dp))
                            Icon(Icons.Rounded.LocalFlorist, contentDescription = null, tint = extended.peach, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = formatSeconds(timerState.remainingSeconds),
                        style = TimerDisplayStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("timer_countdown_text"),
                    )

                    val timerProgress by animateFloatAsState(
                        targetValue = timerState.progress,
                        animationSpec = tween(400, easing = FastOutSlowInEasing),
                        label = "timer_progress",
                    )
                    LinearProgressIndicator(
                        progress = { timerProgress },
                        color = when (timerState.sessionType) {
                            SessionType.FOCUS -> extended.dustyPink
                            SessionType.SHORT_BREAK -> extended.sageMint
                            SessionType.LONG_BREAK -> extended.lavender
                        },
                        trackColor = extended.butterYellowSoft,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = timerState.motivationalNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // CENTER-LOWER: Cute Hand-Drawn 2D Kawaii Puppy Illustration Stage
            KawaiiPuppyStage(
                puppyName = prefs.puppyName,
                activity = puppyActivity,
                accessory = prefs.equippedAccessory,
                outfit = prefs.equippedOutfit,
                room = prefs.equippedRoom,
                activeDecorations = prefs.activeDecorations,
                petReactionTick = timerState.petReactionTick,
                onPetPuppy = onPetPuppy,
            )

            // BOTTOM: Start / Pause & Reset Buttons + Mode Selector + Session Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { if (timerState.isRunning) onPause() else onStartOrResume() },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, extended.outline),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timerState.isRunning) extended.butterYellow else extended.dustyPink,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(54.dp)
                        .testTag("timer_primary_button"),
                ) {
                    Icon(
                        imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            timerState.isRunning -> stringResource(R.string.action_pause)
                            timerState.hasStarted -> stringResource(R.string.action_resume)
                            else -> stringResource(R.string.action_start)
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, extended.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = extended.cardIvory,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("timer_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_reset),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }

            // Focus / Short Break / Long Break Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SessionType.entries.forEach { type ->
                    val selected = timerState.sessionType == type
                    Surface(
                        color = if (selected) extended.peachSoft else extended.cardIvory,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(if (selected) 2.dp else 1.4.dp, extended.outline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectSessionType(type) }
                            .testTag("mode_${type.name.lowercase()}"),
                    ) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp),
                        )
                    }
                }
            }

            // Current Session Progress (Pawprint Cycle Indicator)
            Surface(
                color = extended.cardIvory,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.6.dp, extended.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val threshold = prefs.sessionsUntilLongBreak.coerceIn(2, 8)
                    val filled = timerState.completedFocusInCycle % threshold
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Cycle Progress",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(threshold) { idx ->
                                val done = idx < filled
                                Surface(
                                    color = if (done) extended.dustyPink else extended.butterYellowSoft,
                                    shape = CircleShape,
                                    border = BorderStroke(1.4.dp, extended.outline),
                                    modifier = Modifier.size(22.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Pets,
                                            contentDescription = null,
                                            tint = extended.outline,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = pendingTasks.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Pair with a study task:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(pendingTasks, key = { it.id }) { task ->
                                    val isSelected = timerState.selectedTaskId == task.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onSelectTask(task.id) },
                                        label = {
                                            Text(
                                                text = task.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = extended.dustyPinkSoft,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (timerState.celebrationSummary != null) {
        KawaiiCelebrationDialog(
            summary = timerState.celebrationSummary,
            puppyName = prefs.puppyName,
            onDismiss = onDismissCelebration,
        )
    }
}

@Composable
private fun KawaiiCelebrationDialog(
    summary: SessionRewardSummary,
    puppyName: String,
    onDismiss: () -> Unit,
) {
    val extended = PawFocusTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extended.cardIvory,
        icon = {
            Surface(
                color = extended.butterYellowSoft,
                shape = CircleShape,
                border = BorderStroke(2.dp, extended.outline),
                modifier = Modifier.size(58.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Celebration,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        },
        title = {
            Text(
                text = "${summary.sessionType.label} Complete!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = summary.encouragingMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    color = extended.dustyPinkSoft,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, extended.outline),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = extended.outline)
                        Text(
                            text = "+${summary.pointsEarned} Treats for $puppyName",
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
                if (summary.newAchievements.isNotEmpty()) {
                    summary.newAchievements.forEach { ach ->
                        Surface(
                            color = extended.sageMintSoft,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.3.dp, extended.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Badge: ${ach.title} (+${ach.badgePoints})",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.8.dp, extended.outline),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.dustyPink,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Text("Yay, $puppyName!")
            }
        },
    )
}

private fun formatSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
