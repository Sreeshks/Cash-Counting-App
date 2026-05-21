package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwipeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.audio.SoundSynthManager
import com.example.ui.game.RupeeDenomination
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

@Composable
fun SwipeNoteDeck(
    denomination: RupeeDenomination,
    soundSynthManager: SoundSynthManager,
    modifier: Modifier = Modifier,
    onSwipeComplete: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    
    // Physics coordinates for swipe tracking
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    
    // Settling/Entrance pump scale for the replacement note
    val deckEntranceScale = remember { Animatable(1f) }
    
    // State to refresh seed of serial numbers to make notes feel real and individually sequential
    var serialSeed by remember { mutableStateOf(4852) }

    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenWidthPx = with(density) { config.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { config.screenHeightDp.dp.toPx() }

    // Re-trigger entrance spring when denomination changes
    LaunchedEffect(denomination) {
        deckEntranceScale.snapTo(0.9f)
        deckEntranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp),
        contentAlignment = Alignment.Center
    ) {
        // --- PHYSICAL LEFT HAND SUPPORT (Fingers at the Back peeking out above top-left edge of banknotes) ---
        BackFingersOverlay(
            modifier = Modifier
                .size(width = 160.dp, height = 65.dp)
                .align(Alignment.Center)
                .offset(x = (-65).dp, y = (-74).dp)
        )

        // --- BACKGROUND CARD 3 (Bottom) ---
        Box(
            modifier = Modifier
                .padding(bottom = 24.dp)
                .scale(0.93f)
                .offset(y = 20.dp)
                .rotate(-1.5f)
                .alpha(0.6f)
                .width(280.dp)
        ) {
            RupeeNoteCard(
                denomination = denomination,
                serialSuffix = serialSeed + 2,
                serialLetter = "AA"
            )
        }

        // --- BACKGROUND CARD 2 (Middle) ---
        Box(
            modifier = Modifier
                .padding(bottom = 12.dp)
                .scale(0.965f)
                .offset(y = 10.dp)
                .rotate(2.0f)
                .alpha(0.85f)
                .width(280.dp)
        ) {
            RupeeNoteCard(
                denomination = denomination,
                serialSuffix = serialSeed + 1,
                serialLetter = "KL"
            )
        }

        // --- FOREGROUND CARD 1 (Top / Interactive) ---
        Box(
            modifier = Modifier
                .width(280.dp)
                .offset { IntOffset(offsetX.value.toInt(), offsetY.value.toInt()) }
                .rotate(rotation.value)
                .scale(deckEntranceScale.value)
                .pointerInput(denomination) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            coroutineScope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                offsetY.snapTo(offsetY.value + dragAmount.y)
                                // Rotate slightly as card pivots sideways
                                rotation.snapTo(offsetX.value * 0.05f)
                            }
                        },
                        onDragEnd = {
                            val dragDistX = offsetX.value
                            val dragDistY = offsetY.value
                            val totalDragDist = abs(dragDistX) + abs(dragDistY)

                            // Threshold to declare a successful swipe (approx 120dp converted to px)
                            val swipeThreshold = with(density) { 110.dp.toPx() }

                            if (totalDragDist > swipeThreshold) {
                                // Successful Swipe Fling!
                                val signX = if (dragDistX != 0f) sign(dragDistX) else 0f
                                val signY = if (dragDistY != 0f) sign(dragDistY) else -1f // default swipe up

                                // Standard dynamic exit trajectory multipliers
                                val exitTargetX = if (abs(dragDistX) > 20f) signX * screenWidthPx * 1.5f else 0f
                                val exitTargetY = signY * screenHeightPx * 1.5f

                                coroutineScope.launch {
                                    // 1. Play sound and haptics immediately on swipe boundary pass
                                    soundSynthManager.playSwipeSound()
                                    soundSynthManager.triggerHapticFeedback()

                                    // 2. Animate out of bounds rapidly
                                    launch {
                                        offsetX.animateTo(
                                            targetValue = exitTargetX,
                                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                        )
                                    }
                                    launch {
                                        rotation.animateTo(
                                            targetValue = rotation.value * 2.2f,
                                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                        )
                                    }
                                    offsetY.animateTo(
                                        targetValue = exitTargetY,
                                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                    )

                                    // 3. Fire completion callback to increment ledger count
                                    onSwipeComplete()
                                    
                                    // 4. Update index serial to randomize serial numbers of the next bills
                                    serialSeed = (serialSeed + 1) % 9000 + 1000

                                    // 5. Instantly reset position to center under invisible opacity,
                                    // and play a satisfying physical entrance pump of the new bill settling onto the top of the stack!
                                    offsetX.snapTo(0f)
                                    offsetY.snapTo(0f)
                                    rotation.snapTo(0f)
                                    
                                    deckEntranceScale.snapTo(0.93f)
                                    deckEntranceScale.animateTo(
                                        targetValue = 1.0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            } else {
                                // Slide didn't clear threshold -> bounce back to center with spring!
                                coroutineScope.launch {
                                    launch {
                                        offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                    launch {
                                        offsetY.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                    rotation.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                        }
                    )
                }
        ) {
            RupeeNoteCard(
                denomination = denomination,
                serialSuffix = serialSeed,
                serialLetter = "FT"
            )
        }

        // --- PHYSICAL LEFT HAND THUMB HOLDING DECK (In Front overlapping bottom-left corner of top banknote) ---
        HandOverlay(
            modifier = Modifier
                .size(width = 120.dp, height = 150.dp)
                .align(Alignment.Center)
                .offset(x = (-135).dp, y = (78).dp)
        )

        // Overlay swipe hints when static
        if (offsetX.value == 0f && offsetY.value == 0f) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-30).dp)
                    .alpha(0.6f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SwipeUp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Swipe up or side to count",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun BackFingersOverlay(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Warm skin tone color
        val fingerColor = Color(0xFFDF9F83)
        val shadowColor = Color.Black.copy(alpha = 0.16f)
        
        // Four left-hand supporting fingers peeking diagonally from behind the stack
        val fingers = listOf(
            Offset(w * 0.26f, h * 0.85f) to 21f, // Index finger
            Offset(w * 0.44f, h * 0.70f) to 23f, // Middle finger
            Offset(w * 0.62f, h * 0.64f) to 22f, // Ring finger
            Offset(w * 0.78f, h * 0.66f) to 18f  // Pinky finger
        )

        fingers.forEach { (tip, radius) ->
            // Soft shadow under each peeking finger
            drawCircle(
                color = shadowColor,
                radius = radius + 3f,
                center = tip + Offset(1.5f, 1.5f)
            )
            // Finger skin body
            drawCircle(
                color = fingerColor,
                radius = radius,
                center = tip
            )
            // Fingernail highlight details
            drawCircle(
                color = Color.White.copy(alpha = 0.4f),
                radius = radius * 0.48f,
                center = tip - Offset(0f, radius * 0.35f)
            )
        }
    }
}

@Composable
fun HandOverlay(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Skin color gradient for physical volume
        val skinGradient = Brush.radialGradient(
            colors = listOf(Color(0xFFF7D1BA), Color(0xFFDF9F83)),
            center = Offset(w * 0.3f, h * 0.8f),
            radius = w * 0.9f
        )
        
        // 1. Draw palm base on the bottom left corner
        val palmPath = Path().apply {
            moveTo(0f, h)
            quadraticTo(w * 0.22f, h * 0.62f, w * 0.42f, h * 0.72f)
            quadraticTo(w * 0.62f, h * 0.88f, w * 0.72f, h)
            close()
        }
        
        // Shadow underneath the palm/thumb
        val shadowPath = Path().apply {
            moveTo(w * 0.18f, h * 0.82f)
            quadraticTo(w * 0.37f, h * 0.38f, w * 0.52f, h * 0.22f)
            quadraticTo(w * 0.70f, h * 0.12f, w * 0.72f, h * 0.24f)
            quadraticTo(w * 0.77f, h * 0.37f, w * 0.60f, h * 0.67f)
            quadraticTo(w * 0.47f, h * 0.87f, w * 0.37f, h * 0.97f)
            close()
        }
        
        drawPath(
            path = shadowPath,
            color = Color.Black.copy(alpha = 0.15f)
        )
        
        drawPath(
            path = palmPath,
            brush = skinGradient
        )
        
        // 2. Draw Left thumb extending diagonally up-right to hold note corner down
        val thumbPath = Path().apply {
            moveTo(w * 0.2f, h * 0.8f)
            quadraticTo(w * 0.35f, h * 0.4f, w * 0.48f, h * 0.25f) // top-left boundary curve
            quadraticTo(w * 0.58f, h * 0.15f, w * 0.68f, h * 0.22f) // round tip curve
            quadraticTo(w * 0.75f, h * 0.35f, w * 0.58f, h * 0.65f) // bottom-right boundary curve
            quadraticTo(w * 0.45f, h * 0.85f, w * 0.35f, h * 0.95f)
            close()
        }
        
        drawPath(
            path = thumbPath,
            brush = skinGradient
        )
        
        // 3. Draw Thumbnail at the top of thumb pointing up-right
        val nailPath = Path().apply {
            moveTo(w * 0.52f, h * 0.28f)
            quadraticTo(w * 0.58f, h * 0.2f, w * 0.64f, h * 0.23f)
            quadraticTo(w * 0.67f, h * 0.28f, w * 0.59f, h * 0.34f)
            quadraticTo(w * 0.55f, h * 0.34f, w * 0.52f, h * 0.28f)
            close()
        }
        drawPath(
            path = nailPath,
            color = Color.White.copy(alpha = 0.45f)
        )
        
        // 4. Subtle skin wrinkles/lines details on the thumb joints
        val creasePath = Path().apply {
            moveTo(w * 0.35f, h * 0.6f)
            quadraticTo(w * 0.42f, h * 0.58f, w * 0.48f, h * 0.62f)
            
            moveTo(w * 0.42f, h * 0.46f)
            quadraticTo(w * 0.47f, h * 0.44f, w * 0.52f, h * 0.48f)
        }
        drawPath(
            path = creasePath,
            color = Color(0xFFC17154).copy(alpha = 0.35f),
            style = Stroke(width = 2.5f)
        )
    }
}
