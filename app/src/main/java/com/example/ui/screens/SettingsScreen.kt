package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BackgroundTheme
import com.example.data.model.SoundChoice
import com.example.data.model.UserPreferences
import com.example.ui.theme.PawFocusTheme

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onSaveSettings: (
        greetingName: String,
        puppyName: String,
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int,
        sessionsUntilLongBreak: Int,
        dailyGoalMinutes: Int,
        soundEnabled: Boolean,
        selectedSound: SoundChoice,
        backgroundTheme: BackgroundTheme,
    ) -> Unit,
    onPreviewSound: (SoundChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors

    var greetingName by remember(prefs.greetingName) { mutableStateOf(prefs.greetingName) }
    var puppyName by remember(prefs.puppyName) { mutableStateOf(prefs.puppyName) }
    var focusMinutes by remember(prefs.focusMinutes) { mutableIntStateOf(prefs.focusMinutes) }
    var shortBreakMinutes by remember(prefs.shortBreakMinutes) { mutableIntStateOf(prefs.shortBreakMinutes) }
    var longBreakMinutes by remember(prefs.longBreakMinutes) { mutableIntStateOf(prefs.longBreakMinutes) }
    var sessionsUntilLong by remember(prefs.sessionsUntilLongBreak) { mutableIntStateOf(prefs.sessionsUntilLongBreak) }
    var dailyGoalMinutes by remember(prefs.dailyGoalMinutes) { mutableIntStateOf(prefs.dailyGoalMinutes) }
    var soundEnabled by remember(prefs.soundEnabled) { mutableStateOf(prefs.soundEnabled) }
    var selectedSound by remember(prefs.selectedSound) { mutableStateOf(prefs.selectedSound) }
    var backgroundTheme by remember(prefs.backgroundTheme) { mutableStateOf(prefs.backgroundTheme) }

    LaunchedEffect(prefs) {
        greetingName = prefs.greetingName
        puppyName = prefs.puppyName
        focusMinutes = prefs.focusMinutes
        shortBreakMinutes = prefs.shortBreakMinutes
        longBreakMinutes = prefs.longBreakMinutes
        sessionsUntilLong = prefs.sessionsUntilLongBreak
        dailyGoalMinutes = prefs.dailyGoalMinutes
        soundEnabled = prefs.soundEnabled
        selectedSound = prefs.selectedSound
        backgroundTheme = prefs.backgroundTheme
    }

    fun persistNow(
        nextGreeting: String = greetingName,
        nextPuppy: String = puppyName,
        nextFocus: Int = focusMinutes,
        nextShort: Int = shortBreakMinutes,
        nextLong: Int = longBreakMinutes,
        nextCycle: Int = sessionsUntilLong,
        nextGoal: Int = dailyGoalMinutes,
        nextSoundOn: Boolean = soundEnabled,
        nextSound: SoundChoice = selectedSound,
        nextBg: BackgroundTheme = backgroundTheme,
    ) {
        onSaveSettings(
            nextGreeting,
            nextPuppy,
            nextFocus,
            nextShort,
            nextLong,
            nextCycle,
            nextGoal,
            nextSoundOn,
            nextSound,
            nextBg,
        )
    }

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
                        text = "Cozy Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Customize your timer, pastel paper, and puppy companion",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Names Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extended.cardIvory,
                    border = BorderStroke(1.8.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text("Names & Greeting", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(
                            value = greetingName,
                            onValueChange = { if (it.length <= 30) greetingName = it },
                            label = { Text("Your name") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("greeting_name_input"),
                        )
                        OutlinedTextField(
                            value = puppyName,
                            onValueChange = { if (it.length <= 30) puppyName = it },
                            label = { Text("Puppy's name") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("puppy_name_input"),
                        )
                        Button(
                            onClick = { persistNow() },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.6.dp, extended.outline),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extended.dustyPink,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("save_names_button"),
                        ) {
                            Text("Save Names")
                        }
                    }
                }
            }

            // Pomodoro Durations
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extended.cardIvory,
                    border = BorderStroke(1.8.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Pomodoro Durations", style = MaterialTheme.typography.titleMedium)
                        DurationStepperRow(
                            label = "Focus Session",
                            valueText = "$focusMinutes min",
                            onDecrease = {
                                if (focusMinutes > 5) {
                                    focusMinutes -= 5
                                    persistNow(nextFocus = focusMinutes)
                                }
                            },
                            onIncrease = {
                                if (focusMinutes < 120) {
                                    focusMinutes += 5
                                    persistNow(nextFocus = focusMinutes)
                                }
                            },
                        )
                        DurationStepperRow(
                            label = "Short Break",
                            valueText = "$shortBreakMinutes min",
                            onDecrease = {
                                if (shortBreakMinutes > 1) {
                                    shortBreakMinutes -= 1
                                    persistNow(nextShort = shortBreakMinutes)
                                }
                            },
                            onIncrease = {
                                if (shortBreakMinutes < 30) {
                                    shortBreakMinutes += 1
                                    persistNow(nextShort = shortBreakMinutes)
                                }
                            },
                        )
                        DurationStepperRow(
                            label = "Long Break",
                            valueText = "$longBreakMinutes min",
                            onDecrease = {
                                if (longBreakMinutes > 5) {
                                    longBreakMinutes -= 5
                                    persistNow(nextLong = longBreakMinutes)
                                }
                            },
                            onIncrease = {
                                if (longBreakMinutes < 60) {
                                    longBreakMinutes += 5
                                    persistNow(nextLong = longBreakMinutes)
                                }
                            },
                        )
                        DurationStepperRow(
                            label = "Long Break After",
                            valueText = "$sessionsUntilLong sessions",
                            onDecrease = {
                                if (sessionsUntilLong > 2) {
                                    sessionsUntilLong -= 1
                                    persistNow(nextCycle = sessionsUntilLong)
                                }
                            },
                            onIncrease = {
                                if (sessionsUntilLong < 8) {
                                    sessionsUntilLong += 1
                                    persistNow(nextCycle = sessionsUntilLong)
                                }
                            },
                        )
                        DurationStepperRow(
                            label = "Daily Focus Goal",
                            valueText = "$dailyGoalMinutes min",
                            onDecrease = {
                                if (dailyGoalMinutes > 25) {
                                    dailyGoalMinutes -= 25
                                    persistNow(nextGoal = dailyGoalMinutes)
                                }
                            },
                            onIncrease = {
                                if (dailyGoalMinutes < 480) {
                                    dailyGoalMinutes += 25
                                    persistNow(nextGoal = dailyGoalMinutes)
                                }
                            },
                        )
                    }
                }
            }

            // Completion Chime & Sounds
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extended.cardIvory,
                    border = BorderStroke(1.8.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Completion Chime", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text("Play Sound on Finish", style = MaterialTheme.typography.bodyLarge)
                            }
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = {
                                    soundEnabled = it
                                    persistNow(nextSoundOn = it)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = extended.cardIvory,
                                    checkedTrackColor = extended.dustyPink,
                                ),
                            )
                        }

                        Text("Sound Style", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SoundChoice.entries) { choice ->
                                FilterChip(
                                    selected = selectedSound == choice,
                                    onClick = {
                                        selectedSound = choice
                                        onPreviewSound(choice)
                                        persistNow(nextSound = choice)
                                    },
                                    label = { Text(choice.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = extended.butterYellowSoft,
                                    ),
                                )
                            }
                        }
                        TextButton(
                            onClick = { onPreviewSound(selectedSound) },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text("Preview ${selectedSound.label}")
                        }
                    }
                }
            }

            // Pastel Paper Backdrop Swatches
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extended.cardIvory,
                    border = BorderStroke(1.8.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Stationery Paper Theme", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = backgroundTheme.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BackgroundTheme.entries.forEach { bg ->
                                val swatchColor = when (bg) {
                                    BackgroundTheme.WARM_CREAM -> Color(0xFFFFF5DF)
                                    BackgroundTheme.STRAWBERRY_MILK -> extended.dustyPinkSoft
                                    BackgroundTheme.PEACH_LATTE -> extended.peachSoft
                                    BackgroundTheme.BUTTER_CLOUD -> extended.butterYellowSoft
                                    BackgroundTheme.SOFT_LAVENDER -> extended.lavenderSoft
                                }
                                val isSelected = backgroundTheme == bg
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (isSelected) 2.6.dp else 1.5.dp,
                                            color = extended.outline,
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            backgroundTheme = bg
                                            persistNow(nextBg = bg)
                                        }
                                        .testTag("theme_swatch_${bg.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "${bg.label} selected",
                                            tint = extended.outline,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun DurationStepperRow(
    label: String,
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val extended = PawFocusTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = extended.outline)
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = extended.outline)
            }
        }
    }
}
