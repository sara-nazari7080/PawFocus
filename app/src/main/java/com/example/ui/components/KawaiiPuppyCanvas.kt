package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PuppyAccessory
import com.example.data.model.PuppyOutfit
import com.example.data.model.RoomDecoration
import com.example.data.model.StudyRoom
import com.example.ui.theme.BrownOutline
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DustyPink
import com.example.ui.theme.DustyPinkDeep
import com.example.ui.theme.DustyPinkSoft
import com.example.ui.theme.LavenderPastel
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.PawFocusTheme
import com.example.ui.theme.PeachPastel
import com.example.ui.theme.PuppyCheekPeach
import com.example.ui.theme.PuppyCreamFur
import com.example.ui.theme.PuppyCreamHighlight
import com.example.ui.theme.PuppyEarTan
import com.example.ui.theme.PuppyNoseBrown
import com.example.ui.theme.SageMint
import com.example.ui.theme.SageMintDeep
import com.example.ui.viewmodel.PuppyActivity
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KawaiiPuppyStage(
    puppyName: String,
    activity: PuppyActivity,
    accessory: PuppyAccessory,
    outfit: PuppyOutfit,
    room: StudyRoom,
    activeDecorations: Set<RoomDecoration>,
    petReactionTick: Int,
    onPetPuppy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "kawaii_puppy_anim")

    val breathe by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathe",
    )

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )

    val tailWag by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tail",
    )

    val blink by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "blink",
    )

    val petHop by animateFloatAsState(
        targetValue = if (activity == PuppyActivity.CELEBRATING) -18f else if (petReactionTick % 2 == 1) -8f else 0f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 250f),
        label = "hop",
    )

    val roomImage = when (room) {
        StudyRoom.BEDROOM -> R.drawable.img_room_bedroom
        StudyRoom.CAFE -> R.drawable.img_room_cafe
        StudyRoom.GARDEN -> R.drawable.img_room_garden
    }

    val statusText = when (activity) {
        PuppyActivity.IDLE -> "$puppyName is waiting cozily"
        PuppyActivity.WALKING -> "$puppyName is taking tiny steps"
        PuppyActivity.READING -> "$puppyName is reading beside you"
        PuppyActivity.STUDY_DESK -> "$puppyName is studying at its desk"
        PuppyActivity.SLEEPING -> "$puppyName is napping on a cloud"
        PuppyActivity.PLAYING -> "$puppyName is playing with a toy"
        PuppyActivity.STRETCHING -> "$puppyName is having a cozy stretch"
        PuppyActivity.CELEBRATING -> "$puppyName is jumping with joy!"
    }

    val statusIcon = when (activity) {
        PuppyActivity.READING, PuppyActivity.STUDY_DESK -> Icons.AutoMirrored.Rounded.MenuBook
        PuppyActivity.SLEEPING -> Icons.Rounded.Bedtime
        PuppyActivity.CELEBRATING -> Icons.Rounded.Celebration
        else -> Icons.Rounded.AutoAwesome
    }

    Surface(
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(2.dp, extended.outline),
        color = extended.cardIvory,
        modifier = modifier
            .fillMaxWidth()
            .height(236.dp)
            .clip(RoundedCornerShape(30.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onPetPuppy,
            )
            .testTag("puppy_companion_stage"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = roomImage),
                contentDescription = room.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.55f),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                CreamBg.copy(alpha = 0.25f),
                                CreamBg.copy(alpha = 0.55f),
                            )
                        )
                    )
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val s = 1.dp.toPx() * (size.height / 236.dp.toPx()).coerceIn(0.85f, 1.25f)
                val outlineStroke = Stroke(width = 2.3f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val cx = size.width / 2f
                val groundY = size.height * 0.72f

                // Optional Room Decorations
                if (RoomDecoration.FAIRY_LIGHTS in activeDecorations) {
                    drawFairyLights(size.width, s, phase)
                }
                if (RoomDecoration.COZY_RUG in activeDecorations) {
                    drawOval(
                        color = DustyPinkSoft,
                        topLeft = Offset(cx - 88f * s, groundY + 14f * s),
                        size = Size(176f * s, 44f * s),
                    )
                    drawOval(
                        color = BrownOutline,
                        topLeft = Offset(cx - 88f * s, groundY + 14f * s),
                        size = Size(176f * s, 44f * s),
                        style = Stroke(width = 1.8f * s),
                    )
                }
                if (RoomDecoration.DESK_PLANT in activeDecorations) {
                    drawCuteSproutPot(cx - 112f * s, groundY + 10f * s, s, outlineStroke)
                }
                if (RoomDecoration.STAR_PILLOW in activeDecorations || activity == PuppyActivity.SLEEPING) {
                    drawSoftPillow(cx, groundY + 18f * s, s, outlineStroke)
                }

                // Decorative floating stars, hearts, flowers
                drawKawaiiDoodles(activity = activity, phase = phase, cx = cx, groundY = groundY, s = s)

                val walkX = if (activity == PuppyActivity.WALKING) sin(phase) * (size.width * 0.14f) else 0f
                val bounceY = when (activity) {
                    PuppyActivity.WALKING -> -abs(sin(phase * 2f)) * 9f * s
                    PuppyActivity.PLAYING -> -abs(sin(phase * 1.7f)) * 12f * s
                    PuppyActivity.CELEBRATING -> -abs(sin(phase * 2.6f)) * 20f * s
                    else -> 0f
                }

                val pupX = cx + walkX
                val pupY = groundY - 22f * s + petHop + bounceY + breathe * 2.5f * s

                // Ground shadow
                drawOval(
                    color = BrownOutline.copy(alpha = 0.14f),
                    topLeft = Offset(pupX - 44f * s, groundY + 26f * s),
                    size = Size(88f * s, 16f * s),
                )

                if (activity == PuppyActivity.STUDY_DESK) {
                    drawKawaiiDesk(pupX, groundY + 6f * s, s, outlineStroke)
                }

                drawHandDrawnPuppy(
                    center = Offset(pupX, pupY),
                    s = s,
                    outlineStroke = outlineStroke,
                    activity = activity,
                    accessory = accessory,
                    outfit = outfit,
                    tailAngle = if (activity == PuppyActivity.SLEEPING) 4f else tailWag,
                    isSleepingOrBlinking = blink > 0.94f || activity == PuppyActivity.SLEEPING,
                    breathe = breathe,
                    phase = phase,
                )

                if (activity == PuppyActivity.READING) {
                    drawKawaiiBook(pupX, pupY + 28f * s, s, outlineStroke)
                } else if (activity == PuppyActivity.PLAYING) {
                    val toyY = groundY + 22f * s - abs(cos(phase * 2f)) * 14f * s
                    drawKawaiiYarnToy(pupX + 64f * s, toyY, s, outlineStroke)
                }
            }

            // Cute top pill badge
            Surface(
                color = extended.cardIvory.copy(alpha = 0.94f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, extended.outline),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp),
            ) {
                AnimatedContent(
                    targetState = statusText,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "puppy_status",
                ) { text ->
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawFairyLights(width: Float, s: Float, phase: Float) {
    val count = 7
    val step = width / (count + 1)
    val wirePath = Path().apply {
        moveTo(0f, 12f * s)
        for (i in 1..count + 1) {
            val x = i * step
            val midX = x - step / 2f
            quadraticTo(midX, 24f * s, x, 12f * s)
        }
    }
    drawPath(wirePath, color = BrownOutline, style = Stroke(width = 1.6f * s))
    for (i in 1..count) {
        val x = i * step
        val glow = 0.65f + 0.35f * sin(phase + i)
        drawCircle(color = ButterYellow.copy(alpha = glow), radius = 6f * s, center = Offset(x, 16f * s))
        drawCircle(color = BrownOutline, radius = 6f * s, center = Offset(x, 16f * s), style = Stroke(width = 1.5f * s))
    }
}

private fun DrawScope.drawCuteSproutPot(x: Float, y: Float, s: Float, outline: Stroke) {
    drawRoundRect(
        color = PeachPastel,
        topLeft = Offset(x - 12f * s, y),
        size = Size(24f * s, 20f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )
    drawRoundRect(
        color = BrownOutline,
        topLeft = Offset(x - 12f * s, y),
        size = Size(24f * s, 20f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
        style = outline,
    )
    drawOval(color = SageMint, topLeft = Offset(x - 11f * s, y - 14f * s), size = Size(12f * s, 14f * s))
    drawOval(color = BrownOutline, topLeft = Offset(x - 11f * s, y - 14f * s), size = Size(12f * s, 14f * s), style = outline)
    drawOval(color = SageMint, topLeft = Offset(x - 1f * s, y - 16f * s), size = Size(12f * s, 16f * s))
    drawOval(color = BrownOutline, topLeft = Offset(x - 1f * s, y - 16f * s), size = Size(12f * s, 16f * s), style = outline)
}

private fun DrawScope.drawSoftPillow(cx: Float, y: Float, s: Float, outline: Stroke) {
    drawOval(
        color = LavenderSoft,
        topLeft = Offset(cx - 56f * s, y),
        size = Size(112f * s, 30f * s),
    )
    drawOval(
        color = BrownOutline,
        topLeft = Offset(cx - 56f * s, y),
        size = Size(112f * s, 30f * s),
        style = outline,
    )
}

private fun DrawScope.drawKawaiiDesk(cx: Float, y: Float, s: Float, outline: Stroke) {
    drawRoundRect(
        color = PeachPastel,
        topLeft = Offset(cx - 64f * s, y),
        size = Size(128f * s, 14f * s),
        cornerRadius = CornerRadius(7f * s, 7f * s),
    )
    drawRoundRect(
        color = BrownOutline,
        topLeft = Offset(cx - 64f * s, y),
        size = Size(128f * s, 14f * s),
        cornerRadius = CornerRadius(7f * s, 7f * s),
        style = outline,
    )
    // Little mug + lamp
    drawRoundRect(
        color = ButterYellow,
        topLeft = Offset(cx + 28f * s, y - 13f * s),
        size = Size(14f * s, 13f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawRoundRect(
        color = BrownOutline,
        topLeft = Offset(cx + 28f * s, y - 13f * s),
        size = Size(14f * s, 13f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
        style = outline,
    )
}

private fun DrawScope.drawKawaiiBook(cx: Float, y: Float, s: Float, outline: Stroke) {
    drawRoundRect(
        color = ButterYellow,
        topLeft = Offset(cx - 32f * s, y - 8f * s),
        size = Size(64f * s, 20f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )
    drawRoundRect(
        color = BrownOutline,
        topLeft = Offset(cx - 32f * s, y - 8f * s),
        size = Size(64f * s, 20f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
        style = outline,
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - 28f * s, y - 5f * s),
        size = Size(25f * s, 14f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx + 3f * s, y - 5f * s),
        size = Size(25f * s, 14f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
}

private fun DrawScope.drawKawaiiYarnToy(x: Float, y: Float, s: Float, outline: Stroke) {
    drawCircle(color = DustyPink, radius = 14f * s, center = Offset(x, y))
    drawCircle(color = BrownOutline, radius = 14f * s, center = Offset(x, y), style = outline)
}

private fun DrawScope.drawKawaiiDoodles(
    activity: PuppyActivity,
    phase: Float,
    cx: Float,
    groundY: Float,
    s: Float,
) {
    val stars = listOf(
        Offset(cx - 98f * s, groundY - 70f * s + sin(phase) * 4f * s),
        Offset(cx + 96f * s, groundY - 62f * s + cos(phase) * 4f * s),
        Offset(cx - 122f * s, groundY - 12f * s + cos(phase * 1.3f) * 3f * s),
    )
    stars.forEach { pos ->
        drawCircle(color = ButterYellow, radius = 4.5f * s, center = pos)
        drawCircle(color = BrownOutline, radius = 4.5f * s, center = pos, style = Stroke(width = 1.4f * s))
    }

    if (activity == PuppyActivity.CELEBRATING) {
        val colors = listOf(DustyPink, ButterYellow, LavenderPastel, SageMint)
        for (i in 0 until 8) {
            val angle = phase + i * (2f * PI.toFloat() / 8f)
            val px = cx + cos(angle) * 76f * s
            val py = groundY - 46f * s + sin(angle * 1.4f) * 40f * s
            drawCircle(color = colors[i % colors.size], radius = 5f * s, center = Offset(px, py))
            drawCircle(color = BrownOutline, radius = 5f * s, center = Offset(px, py), style = Stroke(width = 1.3f * s))
        }
    } else if (activity == PuppyActivity.SLEEPING) {
        for (i in 0 until 3) {
            val lift = ((phase / (2f * PI.toFloat()) + i * 0.33f) % 1f)
            val px = cx + 44f * s + i * 14f * s
            val py = groundY - 40f * s - lift * 45f * s
            drawCircle(
                color = LavenderPastel.copy(alpha = 1f - lift),
                radius = (5f + i * 1.8f) * s,
                center = Offset(px, py),
            )
        }
    }
}

private fun DrawScope.drawHandDrawnPuppy(
    center: Offset,
    s: Float,
    outlineStroke: Stroke,
    activity: PuppyActivity,
    accessory: PuppyAccessory,
    outfit: PuppyOutfit,
    tailAngle: Float,
    isSleepingOrBlinking: Boolean,
    breathe: Float,
    phase: Float,
) {
    val cx = center.x
    val cy = center.y
    val stretchX = if (activity == PuppyActivity.STRETCHING) 6f * s else 0f

    // Wagging chubby tail with soft brown outline
    rotate(degrees = tailAngle, pivot = Offset(cx + 28f * s, cy + 20f * s)) {
        drawOval(
            color = PuppyCreamFur,
            topLeft = Offset(cx + 24f * s, cy + 2f * s),
            size = Size(18f * s, 26f * s),
        )
        drawOval(
            color = BrownOutline,
            topLeft = Offset(cx + 24f * s, cy + 2f * s),
            size = Size(18f * s, 26f * s),
            style = outlineStroke,
        )
    }

    // Chubby 2D body
    drawOval(
        color = PuppyCreamFur,
        topLeft = Offset(cx - 34f * s - stretchX, cy + 2f * s),
        size = Size(68f * s + stretchX * 2f, 52f * s),
    )
    drawOval(
        color = BrownOutline,
        topLeft = Offset(cx - 34f * s - stretchX, cy + 2f * s),
        size = Size(68f * s + stretchX * 2f, 52f * s),
        style = outlineStroke,
    )

    // Outfit layer
    when (outfit) {
        PuppyOutfit.STRAWBERRY_KNIT -> {
            drawRoundRect(
                color = DustyPink,
                topLeft = Offset(cx - 31f * s, cy + 12f * s),
                size = Size(62f * s, 32f * s),
                cornerRadius = CornerRadius(16f * s, 16f * s),
            )
            drawRoundRect(
                color = BrownOutline,
                topLeft = Offset(cx - 31f * s, cy + 12f * s),
                size = Size(62f * s, 32f * s),
                cornerRadius = CornerRadius(16f * s, 16f * s),
                style = outlineStroke,
            )
            drawCircle(color = ButterYellow, radius = 4f * s, center = Offset(cx, cy + 27f * s))
        }
        PuppyOutfit.PEACH_CARDIGAN -> {
            drawRoundRect(
                color = PeachPastel,
                topLeft = Offset(cx - 31f * s, cy + 12f * s),
                size = Size(62f * s, 32f * s),
                cornerRadius = CornerRadius(16f * s, 16f * s),
            )
            drawRoundRect(
                color = BrownOutline,
                topLeft = Offset(cx - 31f * s, cy + 12f * s),
                size = Size(62f * s, 32f * s),
                cornerRadius = CornerRadius(16f * s, 16f * s),
                style = outlineStroke,
            )
            drawCircle(color = BrownOutline, radius = 2.2f * s, center = Offset(cx, cy + 23f * s))
            drawCircle(color = BrownOutline, radius = 2.2f * s, center = Offset(cx, cy + 33f * s))
        }
        PuppyOutfit.LAVENDER_CAPE -> {
            drawRoundRect(
                color = LavenderPastel,
                topLeft = Offset(cx - 34f * s, cy + 11f * s),
                size = Size(68f * s, 30f * s),
                cornerRadius = CornerRadius(16f * s, 16f * s),
            )
            drawRoundRect(
                color = BrownOutline,
                topLeft = Offset(cx - 34f * s, cy + 11f * s),
                size = Size(68f * s, 30f * s),
                cornerRadius = CornerRadius(16f * s, 16f * s),
                style = outlineStroke,
            )
            drawCircle(color = ButterYellow, radius = 4f * s, center = Offset(cx - 12f * s, cy + 26f * s))
            drawCircle(color = ButterYellow, radius = 3f * s, center = Offset(cx + 14f * s, cy + 24f * s))
        }
        PuppyOutfit.NONE -> {
            drawOval(
                color = PuppyCreamHighlight,
                topLeft = Offset(cx - 18f * s, cy + 16f * s),
                size = Size(36f * s, 26f * s),
            )
        }
    }

    // Little stubby paws
    val leftStep = if (activity == PuppyActivity.WALKING) sin(phase * 2f).coerceAtLeast(0f) * 5f * s else 0f
    val rightStep = if (activity == PuppyActivity.WALKING) (-sin(phase * 2f)).coerceAtLeast(0f) * 5f * s else 0f
    drawOval(color = PuppyCreamHighlight, topLeft = Offset(cx - 25f * s, cy + 40f * s - leftStep), size = Size(18f * s, 13f * s))
    drawOval(color = BrownOutline, topLeft = Offset(cx - 25f * s, cy + 40f * s - leftStep), size = Size(18f * s, 13f * s), style = outlineStroke)
    drawOval(color = PuppyCreamHighlight, topLeft = Offset(cx + 7f * s, cy + 40f * s - rightStep), size = Size(18f * s, 13f * s))
    drawOval(color = BrownOutline, topLeft = Offset(cx + 7f * s, cy + 40f * s - rightStep), size = Size(18f * s, 13f * s), style = outlineStroke)

    val headCy = cy - 26f * s + breathe * 1.6f * s + (if (activity == PuppyActivity.SLEEPING) 6f * s else 0f)

    // Floppy ears with brown outlines
    val earBob = if (activity == PuppyActivity.CELEBRATING) 8f else breathe * 3f
    rotate(degrees = -14f - earBob, pivot = Offset(cx - 34f * s, headCy - 14f * s)) {
        drawOval(color = PuppyEarTan, topLeft = Offset(cx - 52f * s, headCy - 16f * s), size = Size(26f * s, 44f * s))
        drawOval(color = BrownOutline, topLeft = Offset(cx - 52f * s, headCy - 16f * s), size = Size(26f * s, 44f * s), style = outlineStroke)
    }
    rotate(degrees = 14f + earBob, pivot = Offset(cx + 34f * s, headCy - 14f * s)) {
        drawOval(color = PuppyEarTan, topLeft = Offset(cx + 26f * s, headCy - 16f * s), size = Size(26f * s, 44f * s))
        drawOval(color = BrownOutline, topLeft = Offset(cx + 26f * s, headCy - 16f * s), size = Size(26f * s, 44f * s), style = outlineStroke)
    }

    // Chubby round head with soft brown outline
    drawOval(color = PuppyCreamFur, topLeft = Offset(cx - 44f * s, headCy - 36f * s), size = Size(88f * s, 72f * s))
    drawOval(color = BrownOutline, topLeft = Offset(cx - 44f * s, headCy - 36f * s), size = Size(88f * s, 72f * s), style = outlineStroke)

    // Rosy peach cheeks
    drawOval(color = PuppyCheekPeach.copy(alpha = 0.7f), topLeft = Offset(cx - 33f * s, headCy + 4f * s), size = Size(15f * s, 9f * s))
    drawOval(color = PuppyCheekPeach.copy(alpha = 0.7f), topLeft = Offset(cx + 18f * s, headCy + 4f * s), size = Size(15f * s, 9f * s))

    // Kawaii eyes
    if (isSleepingOrBlinking) {
        drawArc(
            color = BrownOutline,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - 24f * s, headCy - 8f * s),
            size = Size(14f * s, 9f * s),
            style = Stroke(width = 2.4f * s, cap = StrokeCap.Round),
        )
        drawArc(
            color = BrownOutline,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx + 10f * s, headCy - 8f * s),
            size = Size(14f * s, 9f * s),
            style = Stroke(width = 2.4f * s, cap = StrokeCap.Round),
        )
    } else {
        drawCircle(color = PuppyNoseBrown, radius = 6.5f * s, center = Offset(cx - 17f * s, headCy - 3f * s))
        drawCircle(color = PuppyNoseBrown, radius = 6.5f * s, center = Offset(cx + 17f * s, headCy - 3f * s))
        drawCircle(color = Color.White, radius = 2.4f * s, center = Offset(cx - 19f * s, headCy - 5.2f * s))
        drawCircle(color = Color.White, radius = 2.4f * s, center = Offset(cx + 15f * s, headCy - 5.2f * s))
    }

    // Little brown nose & cute 'w' smile
    drawOval(color = PuppyNoseBrown, topLeft = Offset(cx - 5.5f * s, headCy + 2f * s), size = Size(11f * s, 7.5f * s))
    val smile = Path().apply {
        moveTo(cx - 7f * s, headCy + 12f * s)
        quadraticTo(cx - 3.5f * s, headCy + 16.5f * s, cx, headCy + 11.5f * s)
        quadraticTo(cx + 3.5f * s, headCy + 16.5f * s, cx + 7f * s, headCy + 12f * s)
    }
    drawPath(smile, color = BrownOutline, style = Stroke(width = 2.1f * s, cap = StrokeCap.Round))

    // Kawaii accessories with brown outlines
    when (accessory) {
        PuppyAccessory.PINK_BOW -> {
            drawCircle(color = DustyPink, radius = 8f * s, center = Offset(cx - 25f * s, headCy - 29f * s))
            drawCircle(color = BrownOutline, radius = 8f * s, center = Offset(cx - 25f * s, headCy - 29f * s), style = outlineStroke)
            drawCircle(color = DustyPink, radius = 8f * s, center = Offset(cx - 12f * s, headCy - 32f * s))
            drawCircle(color = BrownOutline, radius = 8f * s, center = Offset(cx - 12f * s, headCy - 32f * s), style = outlineStroke)
            drawCircle(color = DustyPinkDeep, radius = 4f * s, center = Offset(cx - 18.5f * s, headCy - 30.5f * s))
        }
        PuppyAccessory.TINY_HEADPHONES -> {
            drawArc(
                color = BrownOutline,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - 46f * s, headCy - 43f * s),
                size = Size(92f * s, 68f * s),
                style = Stroke(width = 4.2f * s, cap = StrokeCap.Round),
            )
            drawRoundRect(color = DustyPink, topLeft = Offset(cx - 50f * s, headCy - 15f * s), size = Size(12f * s, 22f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
            drawRoundRect(color = BrownOutline, topLeft = Offset(cx - 50f * s, headCy - 15f * s), size = Size(12f * s, 22f * s), cornerRadius = CornerRadius(6f * s, 6f * s), style = outlineStroke)
            drawRoundRect(color = DustyPink, topLeft = Offset(cx + 38f * s, headCy - 15f * s), size = Size(12f * s, 22f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
            drawRoundRect(color = BrownOutline, topLeft = Offset(cx + 38f * s, headCy - 15f * s), size = Size(12f * s, 22f * s), cornerRadius = CornerRadius(6f * s, 6f * s), style = outlineStroke)
        }
        PuppyAccessory.PEACH_SCARF -> {
            drawRoundRect(color = PeachPastel, topLeft = Offset(cx - 28f * s, headCy + 26f * s), size = Size(56f * s, 11f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
            drawRoundRect(color = BrownOutline, topLeft = Offset(cx - 28f * s, headCy + 26f * s), size = Size(56f * s, 11f * s), cornerRadius = CornerRadius(6f * s, 6f * s), style = outlineStroke)
            drawRoundRect(color = PeachPastel, topLeft = Offset(cx + 10f * s, headCy + 34f * s), size = Size(11f * s, 18f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
            drawRoundRect(color = BrownOutline, topLeft = Offset(cx + 10f * s, headCy + 34f * s), size = Size(11f * s, 18f * s), cornerRadius = CornerRadius(5f * s, 5f * s), style = outlineStroke)
        }
        PuppyAccessory.DAISY_CROWN -> {
            val petalColors = listOf(DustyPink, ButterYellow, LavenderPastel, SageMint)
            for (i in -2..2) {
                val fx = cx + i * 13f * s
                val fy = headCy - 34f * s + abs(i) * 2f * s
                drawCircle(color = petalColors[(i + 2) % petalColors.size], radius = 6f * s, center = Offset(fx, fy))
                drawCircle(color = BrownOutline, radius = 6f * s, center = Offset(fx, fy), style = Stroke(width = 1.4f * s))
                drawCircle(color = ButterYellow, radius = 2.4f * s, center = Offset(fx, fy))
            }
        }
        PuppyAccessory.SCHOLAR_GLASSES -> {
            val gStroke = Stroke(width = 2.2f * s)
            drawCircle(color = BrownOutline, radius = 11f * s, center = Offset(cx - 17f * s, headCy - 3f * s), style = gStroke)
            drawCircle(color = BrownOutline, radius = 11f * s, center = Offset(cx + 17f * s, headCy - 3f * s), style = gStroke)
            drawLine(color = BrownOutline, start = Offset(cx - 6f * s, headCy - 3f * s), end = Offset(cx + 6f * s, headCy - 3f * s), strokeWidth = 2.2f * s)
        }
        PuppyAccessory.STAR_BERET -> {
            drawOval(color = LavenderPastel, topLeft = Offset(cx - 24f * s, headCy - 47f * s), size = Size(48f * s, 20f * s))
            drawOval(color = BrownOutline, topLeft = Offset(cx - 24f * s, headCy - 47f * s), size = Size(48f * s, 20f * s), style = outlineStroke)
            drawCircle(color = ButterYellow, radius = 4.5f * s, center = Offset(cx + 11f * s, headCy - 37f * s))
            drawCircle(color = BrownOutline, radius = 4.5f * s, center = Offset(cx + 11f * s, headCy - 37f * s), style = Stroke(width = 1.4f * s))
        }
        PuppyAccessory.NONE -> Unit
    }
}
