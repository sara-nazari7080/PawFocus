package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PuppyAccessory
import com.example.data.model.PuppyAchievement
import com.example.data.model.PuppyOutfit
import com.example.data.model.RoomDecoration
import com.example.data.model.StudyRoom
import com.example.data.model.UserPreferences
import com.example.ui.components.KawaiiPuppyStage
import com.example.ui.theme.PawFocusTheme
import com.example.ui.viewmodel.PuppyActivity

@Composable
fun GardenScreen(
    prefs: UserPreferences,
    petReactionTick: Int,
    onPetPuppy: () -> Unit,
    onUnlockOrEquipAccessory: (PuppyAccessory) -> Unit,
    onUnlockOrEquipOutfit: (PuppyOutfit) -> Unit,
    onUnlockOrToggleDecoration: (RoomDecoration) -> Unit,
    onUnlockOrEquipRoom: (StudyRoom) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Accessories", "Outfits", "Decor", "Rooms", "Badges")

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${prefs.puppyName}'s Cozy Garden",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Lv.${prefs.puppyLevel} · ${prefs.puppyStageLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        color = extended.butterYellowSoft,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.6.dp, extended.outline),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Treats",
                                tint = extended.outline,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "${prefs.points} Treats",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            item {
                KawaiiPuppyStage(
                    puppyName = prefs.puppyName,
                    activity = PuppyActivity.IDLE,
                    accessory = prefs.equippedAccessory,
                    outfit = prefs.equippedOutfit,
                    room = prefs.equippedRoom,
                    activeDecorations = prefs.activeDecorations,
                    petReactionTick = petReactionTick,
                    onPetPuppy = onPetPuppy,
                )
            }

            item {
                val minsIntoLevel = (prefs.totalFocusMinutes % 60).toFloat()
                Surface(
                    color = extended.cardIvory,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.6.dp, extended.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Growth to Level ${prefs.puppyLevel + 1}",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${minsIntoLevel.toInt()} / 60 focus min",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (minsIntoLevel / 60f).coerceIn(0f, 1f) },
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
            }

            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(tabs.size) { index ->
                        val title = tabs[index]
                        val isSelected = selectedTab == index
                        Surface(
                            color = if (isSelected) extended.dustyPinkSoft else extended.cardIvory,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(if (isSelected) 2.dp else 1.4.dp, extended.outline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedTab = index }
                                .testTag("garden_tab_${title.lowercase()}"),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 16.dp),
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    items(PuppyAccessory.entries) { acc ->
                        val unlocked = acc in prefs.unlockedAccessories
                        val equipped = prefs.equippedAccessory == acc
                        RewardItemCard(
                            title = acc.title,
                            description = acc.description,
                            cost = acc.costPoints,
                            unlocked = unlocked,
                            active = equipped,
                            activeLabel = "Equipped",
                            unlockedLabel = "Wear",
                            canAfford = prefs.points >= acc.costPoints,
                            accentColor = extended.dustyPinkSoft,
                            testTag = "accessory_${acc.name.lowercase()}",
                            onAction = { onUnlockOrEquipAccessory(acc) },
                        )
                    }
                }
                1 -> {
                    items(PuppyOutfit.entries) { outfit ->
                        val unlocked = outfit in prefs.unlockedOutfits
                        val equipped = prefs.equippedOutfit == outfit
                        RewardItemCard(
                            title = outfit.title,
                            description = outfit.description,
                            cost = outfit.costPoints,
                            unlocked = unlocked,
                            active = equipped,
                            activeLabel = "Wearing",
                            unlockedLabel = "Wear",
                            canAfford = prefs.points >= outfit.costPoints,
                            accentColor = extended.peachSoft,
                            testTag = "outfit_${outfit.name.lowercase()}",
                            onAction = { onUnlockOrEquipOutfit(outfit) },
                        )
                    }
                }
                2 -> {
                    items(RoomDecoration.entries) { decor ->
                        val unlocked = decor in prefs.unlockedDecorations
                        val placed = decor in prefs.activeDecorations
                        RewardItemCard(
                            title = decor.title,
                            description = decor.description,
                            cost = decor.costPoints,
                            unlocked = unlocked,
                            active = placed,
                            activeLabel = "Placed",
                            unlockedLabel = "Place",
                            canAfford = prefs.points >= decor.costPoints,
                            accentColor = extended.butterYellowSoft,
                            testTag = "decor_${decor.name.lowercase()}",
                            onAction = { onUnlockOrToggleDecoration(decor) },
                        )
                    }
                }
                3 -> {
                    items(StudyRoom.entries) { room ->
                        val unlocked = room in prefs.unlockedRooms
                        val equipped = prefs.equippedRoom == room
                        StudyRoomCard(
                            room = room,
                            unlocked = unlocked,
                            equipped = equipped,
                            canAfford = prefs.points >= room.costPoints,
                            onAction = { onUnlockOrEquipRoom(room) },
                        )
                    }
                }
                else -> {
                    items(PuppyAchievement.entries) { ach ->
                        val unlocked = ach in prefs.unlockedAchievements
                        Surface(
                            color = extended.cardIvory,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.6.dp, extended.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Surface(
                                    color = if (unlocked) extended.sageMintSoft else extended.creamWarm,
                                    shape = CircleShape,
                                    border = BorderStroke(1.5.dp, extended.outline),
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (unlocked) MaterialTheme.colorScheme.tertiary else extended.outline,
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ach.title,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = ach.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Surface(
                                    color = if (unlocked) extended.sageMintSoft else extended.butterYellowSoft,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.3.dp, extended.outline),
                                ) {
                                    Text(
                                        text = if (unlocked) "Earned" else "+${ach.badgePoints}",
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
}

@Composable
private fun RewardItemCard(
    title: String,
    description: String,
    cost: Int,
    unlocked: Boolean,
    active: Boolean,
    activeLabel: String,
    unlockedLabel: String,
    canAfford: Boolean,
    accentColor: Color,
    testTag: String,
    onAction: () -> Unit,
) {
    val extended = PawFocusTheme.colors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = extended.cardIvory,
        border = BorderStroke(if (active) 2.2.dp else 1.6.dp, extended.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = accentColor,
                shape = CircleShape,
                border = BorderStroke(1.5.dp, extended.outline),
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = extended.outline,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onAction,
                enabled = active || unlocked || canAfford,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, extended.outline),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        active -> extended.sageMintSoft
                        unlocked -> extended.butterYellowSoft
                        else -> extended.dustyPink
                    },
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContainerColor = extended.creamWarm,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag(testTag),
            ) {
                Text(
                    text = when {
                        active -> activeLabel
                        unlocked -> unlockedLabel
                        else -> "$cost"
                    },
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun StudyRoomCard(
    room: StudyRoom,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit,
) {
    val extended = PawFocusTheme.colors
    val drawableRes = when (room) {
        StudyRoom.BEDROOM -> R.drawable.img_room_bedroom
        StudyRoom.CAFE -> R.drawable.img_room_cafe
        StudyRoom.GARDEN -> R.drawable.img_room_garden
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = extended.cardIvory,
        border = BorderStroke(if (equipped) 2.4.dp else 1.6.dp, extended.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = room.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = room.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = room.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = onAction,
                    enabled = equipped || unlocked || canAfford,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, extended.outline),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            equipped -> extended.sageMintSoft
                            unlocked -> extended.butterYellowSoft
                            else -> extended.dustyPink
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        disabledContainerColor = extended.creamWarm,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.testTag("room_${room.name.lowercase()}"),
                ) {
                    Text(
                        text = when {
                            equipped -> "Active"
                            unlocked -> "Visit"
                            else -> "${room.costPoints}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}
