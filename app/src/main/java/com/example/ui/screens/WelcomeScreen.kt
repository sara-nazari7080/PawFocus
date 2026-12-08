package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserPreferences
import com.example.ui.components.KawaiiPuppyStage
import com.example.ui.theme.PawFocusTheme
import com.example.ui.viewmodel.PuppyActivity

@Composable
fun WelcomeScreen(
    prefs: UserPreferences,
    petReactionTick: Int,
    onPetPuppy: () -> Unit,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(extended.canvasTop, extended.canvasBottom)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Decorative stars, hearts & flowers + PawFocus logo pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFlorist,
                        contentDescription = null,
                        tint = extended.peach,
                        modifier = Modifier.size(18.dp),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = extended.butterYellow,
                        modifier = Modifier.size(16.dp),
                    )
                    Surface(
                        color = extended.cardIvory,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.8.dp, extended.outline),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                color = extended.dustyPinkSoft,
                                shape = CircleShape,
                                border = BorderStroke(1.4.dp, extended.outline),
                                modifier = Modifier.size(28.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = stringResource(R.string.app_name),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = extended.dustyPink,
                        modifier = Modifier.size(16.dp),
                    )
                    Icon(
                        imageVector = Icons.Rounded.LocalFlorist,
                        contentDescription = null,
                        tint = extended.sageMint,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(R.string.welcome_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = stringResource(R.string.welcome_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Existing PawFocus puppy (Mochi) sitting happily with a little book
                KawaiiPuppyStage(
                    puppyName = prefs.puppyName,
                    activity = PuppyActivity.READING,
                    accessory = prefs.equippedAccessory,
                    outfit = prefs.equippedOutfit,
                    room = prefs.equippedRoom,
                    activeDecorations = prefs.activeDecorations,
                    petReactionTick = petReactionTick,
                    onPetPuppy = onPetPuppy,
                )

                // Three cozy feature highlights
                Surface(
                    color = extended.cardIvory,
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.8.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WelcomeHighlightRow(
                            icon = Icons.Rounded.Favorite,
                            badgeColor = extended.dustyPinkSoft,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = stringResource(R.string.welcome_highlight_focus),
                        )
                        WelcomeHighlightRow(
                            icon = Icons.Rounded.Star,
                            badgeColor = extended.butterYellowSoft,
                            iconTint = extended.outline,
                            text = stringResource(R.string.welcome_highlight_rewards),
                        )
                        WelcomeHighlightRow(
                            icon = Icons.Rounded.AutoAwesome,
                            badgeColor = extended.sageMintSoft,
                            iconTint = MaterialTheme.colorScheme.tertiary,
                            text = stringResource(R.string.welcome_highlight_habits),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary CTA + Cozy Secondary Text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onGetStarted,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(2.dp, extended.outline),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extended.dustyPink,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("welcome_get_started_button"),
                ) {
                    Text(
                        text = stringResource(R.string.welcome_cta),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = extended.butterYellow,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.welcome_footer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = extended.dustyPink,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeHighlightRow(
    icon: ImageVector,
    badgeColor: Color,
    iconTint: Color,
    text: String,
) {
    val extended = PawFocusTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            color = badgeColor,
            shape = CircleShape,
            border = BorderStroke(1.5.dp, extended.outline),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
