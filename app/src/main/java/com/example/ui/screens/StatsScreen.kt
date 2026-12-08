package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FocusSession
import com.example.ui.theme.PawFocusTheme
import com.example.ui.viewmodel.DailyChartPoint
import com.example.ui.viewmodel.ProductivityStats

@Composable
fun StatsScreen(
    stats: ProductivityStats,
    sessions: List<FocusSession>,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors
    var showMonthlyChart by remember { mutableStateOf(false) }
    val activeChartPoints = if (showMonthlyChart) stats.monthlyWeeks else stats.weeklyPoints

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
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Study Insights",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Your cozy consistency and milestones",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatKpiCard(
                        icon = Icons.Rounded.Schedule,
                        title = "Today",
                        value = "${stats.todayFocusMinutes}m",
                        subtitle = "${stats.todaySessionsCount} sessions",
                        containerColor = extended.dustyPinkSoft,
                        modifier = Modifier.weight(1f),
                    )
                    StatKpiCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        title = "Streak",
                        value = "${stats.currentStreakDays}d",
                        subtitle = "Best: ${stats.bestStreakDays}d",
                        containerColor = extended.peachSoft,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatKpiCard(
                        icon = Icons.Rounded.AutoGraph,
                        title = "Weekly",
                        value = "${stats.weekFocusMinutes}m",
                        subtitle = "Last 7 days",
                        containerColor = extended.lavenderSoft,
                        modifier = Modifier.weight(1f),
                    )
                    StatKpiCard(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Monthly",
                        value = "${stats.monthFocusMinutes}m",
                        subtitle = "${stats.totalSessions} total poms",
                        containerColor = extended.sageMintSoft,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extended.cardIvory,
                    border = BorderStroke(1.6.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            color = extended.butterYellowSoft,
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, extended.outline),
                            modifier = Modifier.size(46.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = extended.outline,
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Most Productive Day",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stats.mostProductiveDayLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = extended.cardIvory,
                    border = BorderStroke(1.8.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (showMonthlyChart) "Monthly Focus" else "Daily Focus Chart",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = if (!showMonthlyChart) extended.dustyPinkSoft else extended.creamWarm,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.4.dp, extended.outline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showMonthlyChart = false }
                                        .testTag("chart_weekly_tab"),
                                ) {
                                    Text(
                                        text = "7D",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                                Surface(
                                    color = if (showMonthlyChart) extended.dustyPinkSoft else extended.creamWarm,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.4.dp, extended.outline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showMonthlyChart = true }
                                        .testTag("chart_monthly_tab"),
                                ) {
                                    Text(
                                        text = "4W",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }

                        PastelBarChart(points = activeChartPoints)
                    }
                }
            }

            item {
                Text(
                    text = "Recent Sessions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (sessions.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extended.cardIvory,
                        border = BorderStroke(1.6.dp, extended.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Finish your first study session to see your cute log here!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(sessions.take(15), key = { it.id }) { session ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = extended.cardIvory,
                        border = BorderStroke(1.5.dp, extended.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.taskTitle.ifBlank { session.sessionType.label },
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${session.dateKey} · ${session.sessionType.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                color = extended.sageMintSoft,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.3.dp, extended.outline),
                            ) {
                                Text(
                                    text = "${session.durationMinutes}m · +${session.pointsEarned}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatKpiCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.6.dp, extended.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = extended.outline,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PastelBarChart(points: List<DailyChartPoint>) {
    val extended = PawFocusTheme.colors
    val maxMinutes = (points.maxOfOrNull { it.focusMinutes } ?: 0).coerceAtLeast(30)
    val barColors = listOf(
        extended.dustyPink,
        extended.peach,
        extended.butterYellow,
        extended.lavender,
        extended.sageMint,
        extended.dustyPink,
        extended.peach,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            points.forEachIndexed { index, point ->
                val targetFraction = (point.focusMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.06f, 1f)
                val animatedFraction by animateFloatAsState(
                    targetValue = if (point.focusMinutes == 0) 0.06f else targetFraction,
                    animationSpec = tween(550),
                    label = "bar_$index",
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = if (point.focusMinutes > 0) "${point.focusMinutes}m" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                    ) {
                        val barWidth = size.width * 0.64f
                        val left = (size.width - barWidth) / 2f
                        val barHeight = size.height * animatedFraction
                        val barColor = barColors[index % barColors.size]
                        drawRoundRect(
                            color = extended.creamWarm,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                        drawRoundRect(
                            color = if (point.focusMinutes > 0) barColor else barColor.copy(alpha = 0.35f),
                            topLeft = Offset(left, size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                        drawRoundRect(
                            color = extended.outline,
                            topLeft = Offset(left, size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(14f, 14f),
                            style = Stroke(width = 1.4.dp.toPx()),
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
