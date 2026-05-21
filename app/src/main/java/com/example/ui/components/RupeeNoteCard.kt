package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.game.RupeeDenomination
import kotlin.random.Random

@Composable
fun RupeeNoteCard(
    denomination: RupeeDenomination,
    modifier: Modifier = Modifier,
    serialSuffix: Int = 412,
    serialLetter: String = "BT"
) {
    val baseColor = remember(denomination) { Color(android.graphics.Color.parseColor(denomination.colorHex)) }
    val accentColor = remember(denomination) { Color(android.graphics.Color.parseColor(denomination.darkColorHex)) }
    val securityThreadBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF00B894),
                Color(0xFF0984E3),
                Color(0xFF00B894),
                Color(0xFFE1B12C)
            )
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(denomination.noteRatio)
            .clip(RoundedCornerShape(10.dp))
            .border(1.5.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = baseColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Draw subtle currency security micro-patterns & floral guilloche
                    val size = size
                    val step = 15f
                    for (x in 0..size.width.toInt() step step.toInt()) {
                        drawLine(
                            color = accentColor.copy(alpha = 0.04f),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat() + 40f, size.height),
                            strokeWidth = 1f
                        )
                    }
                    // Corner circular patterns
                    drawCircle(
                        color = accentColor.copy(alpha = 0.03f),
                        radius = 120f,
                        center = Offset(0f, size.height)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.03f),
                        radius = 160f,
                        center = Offset(size.width, 0f)
                    )

                    // Draw authentic Bleed Lines on left/right borders for raised intaglio tactile feel
                    val linesCount = when (denomination) {
                        RupeeDenomination.R2000 -> 7
                        RupeeDenomination.R500 -> 5
                        RupeeDenomination.R200 -> 4
                        RupeeDenomination.R100 -> 4
                        RupeeDenomination.R50 -> 4
                        else -> 0
                    }
                    if (linesCount > 0) {
                        val margin = 14f
                        val length = 22f
                        val gap = 12f
                        val yStart = size.height * 0.28f
                        
                        for (i in 0 until linesCount) {
                            val yOffset = yStart + (i * gap)
                            // Left edge angular lines: tilting upwards
                            drawLine(
                                color = accentColor.copy(alpha = 0.42f),
                                start = Offset(margin, yOffset + 6f),
                                end = Offset(margin + length, yOffset - 6f),
                                strokeWidth = 3f
                            )
                            // Right edge angular lines: tilting upwards
                            drawLine(
                                color = accentColor.copy(alpha = 0.42f),
                                start = Offset(size.width - margin - length, yOffset + 6f),
                                end = Offset(size.width - margin, yOffset - 6f),
                                strokeWidth = 3f
                            )
                        }
                        
                        // For R200, draw two tiny central circles between lines
                        if (denomination == RupeeDenomination.R200) {
                            drawCircle(
                                color = accentColor.copy(alpha = 0.45f),
                                radius = 4f,
                                center = Offset(margin + length / 2f, yStart - 10f)
                            )
                            drawCircle(
                                color = accentColor.copy(alpha = 0.45f),
                                radius = 4f,
                                center = Offset(size.width - margin - length / 2f, yStart - 10f)
                            )
                        }
                    }
                }
                .padding(8.dp)
        ) {
            // Left Watermark Profile Circle (Gandhi Watermark & Ashok Emblem)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(76.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.35f))
                    .border(0.8.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                    .align(Alignment.CenterStart),
                contentAlignment = Alignment.Center
            ) {
                // Subtle vector profile sketch representation
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Light circle background
                    drawCircle(
                        color = accentColor.copy(alpha = 0.06f),
                        radius = w * 0.45f,
                        center = Offset(w * 0.5f, h * 0.48f)
                    )
                    
                    // Gandhi Watermark spectacles vector
                    val eyeRadius = w * 0.09f
                    drawCircle(
                        color = accentColor.copy(alpha = 0.30f),
                        radius = eyeRadius,
                        center = Offset(w * 0.37f, h * 0.48f),
                        style = Stroke(width = 2f)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.30f),
                        radius = eyeRadius,
                        center = Offset(w * 0.63f, h * 0.48f),
                        style = Stroke(width = 2f)
                    )
                    // Bridge
                    drawLine(
                        color = accentColor.copy(alpha = 0.30f),
                        start = Offset(w * 0.46f, h * 0.48f),
                        end = Offset(w * 0.54f, h * 0.48f),
                        strokeWidth = 2f
                    )
                    // Head shape outline
                    val path = Path().apply {
                        moveTo(w * 0.22f, h * 0.45f)
                        quadraticTo(w * 0.5f, h * 0.15f, w * 0.78f, h * 0.45f)
                        quadraticTo(w * 0.85f, h * 0.6f, w * 0.7f, h * 0.75f)
                        quadraticTo(w * 0.5f, h * 0.88f, w * 0.3f, h * 0.75f)
                        close()
                    }
                    drawPath(
                        path = path,
                        color = accentColor.copy(alpha = 0.05f)
                    )
                }

                // Small Swachh Bharat Specs at bottom
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(100))
                        )
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(1.dp)
                                .background(accentColor.copy(alpha = 0.6f))
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(100))
                        )
                    }
                    Text(
                        text = "स्वच्छ भारत",
                        fontSize = 5.sp,
                        color = accentColor.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 6.sp
                    )
                }
            }

            // High-shine Reflective Security Thread (Iridescent vertical band)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.8.dp)
                    .offset(x = 88.dp)
                    .background(securityThreadBrush)
                    .align(Alignment.CenterStart)
            )

            // Center: Regulatory Information & Large Devnagari / Standard Denomination Stamp
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.Center)
                    .offset(x = 10.dp)
                    .padding(vertical = 1.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Regulatory Headers
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "भारतीय रिज़र्व बैंक",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "RESERVE BANK OF INDIA",
                        fontSize = 6.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor.copy(alpha = 0.8f),
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "GUARANTEED BY THE CENTRAL GOVERNMENT",
                        fontSize = 4.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = accentColor.copy(alpha = 0.6f),
                        letterSpacing = 0.2.sp
                    )
                }

                // Middle: Iconic Landmark Watermark Title
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    Text(
                        text = denomination.artworkTheme.uppercase(),
                        fontSize = 5.sp,
                        fontWeight = FontWeight.Medium,
                        color = accentColor.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                    
                    // Simple schematic outline of the monument of denomination
                    Row(
                        modifier = Modifier.padding(top = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Eco,
                            contentDescription = null,
                            tint = accentColor.copy(alpha = 0.2f),
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "₹" + denomination.label,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.Eco,
                            contentDescription = null,
                            tint = accentColor.copy(alpha = 0.2f),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                // Bottom: Mahatma Gandhi Signature and Year
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "राज्यपाल",
                        fontSize = 5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "YEAR " + denomination.releaseYear,
                        fontSize = 5.sp,
                        fontWeight = FontWeight.Medium,
                        color = accentColor.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "GOVERNOR",
                        fontSize = 5.sp,
                        color = accentColor.copy(alpha = 0.7f)
                    )
                }
            }

            // Right side: Panel containing Devnagari denomination stamp and official Serial Number
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(76.dp)
                    .align(Alignment.CenterEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Right: Devnagari Stamp
                val devnagariLabel = when (denomination) {
                    RupeeDenomination.R10 -> "१०"
                    RupeeDenomination.R20 -> "२०"
                    RupeeDenomination.R50 -> "५०"
                    RupeeDenomination.R100 -> "१००"
                    RupeeDenomination.R200 -> "२००"
                    RupeeDenomination.R500 -> "५००"
                    RupeeDenomination.R2000 -> "२०००"
                }
                
                Surface(
                    color = accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(3.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = devnagariLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }

                // Middle Right: Ashok Pillar Emblem Vector Drawing Placeholder
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(100))
                        .background(accentColor.copy(alpha = 0.08f))
                        .border(0.5.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(100)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = accentColor.copy(alpha = 0.45f)
                    )
                }

                // Bottom Right: Serial Number Stamp in authentic looking font and red ink!
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 2.dp)) {
                    Text(
                        text = "9$serialLetter  $serialSuffix",
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFC0392B), // Authentic Red/Rust colored printer ink
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Main Printed Portrait of Mahatma Gandhi (Center-Right front face)
            GandhiPortrait(
                accentColor = accentColor,
                modifier = Modifier
                    .size(width = 88.dp, height = 105.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = (-55).dp)
            )
        }
    }
}

@Composable
fun GandhiPortrait(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Stylized background aura behind Gandhi
        drawCircle(
            color = accentColor.copy(alpha = 0.04f),
            radius = w * 0.45f,
            center = Offset(w * 0.5f, h * 0.45f)
        )

        // 2. Draw head & body silhouette
        val headPath = Path().apply {
            // Start at neck back
            moveTo(w * 0.35f, h * 0.85f)
            // Curving up the back of the head
            quadraticTo(w * 0.20f, h * 0.60f, w * 0.30f, h * 0.35f)
            // Bald top of head
            quadraticTo(w * 0.42f, h * 0.18f, w * 0.58f, h * 0.25f)
            // Forehead
            quadraticTo(w * 0.70f, h * 0.32f, w * 0.72f, h * 0.42f)
            // Nose bridge down
            lineTo(w * 0.74f, h * 0.48f)
            // Nose tip curving out
            quadraticTo(w * 0.84f, h * 0.54f, w * 0.76f, h * 0.58f)
            // Lip profile
            quadraticTo(w * 0.71f, h * 0.62f, w * 0.74f, h * 0.65f) // top lip
            quadraticTo(w * 0.70f, h * 0.69f, w * 0.74f, h * 0.72f) // bottom lip
            // Chin
            quadraticTo(w * 0.76f, h * 0.78f, w * 0.68f, h * 0.80f)
            // Jawline back to ear
            lineTo(w * 0.52f, h * 0.75f)
            // Front neck line down
            quadraticTo(w * 0.50f, h * 0.83f, w * 0.48f, h * 0.90f)
            lineTo(w * 0.35f, h * 0.85f)
            close()
        }
        drawPath(
            path = headPath,
            color = accentColor.copy(alpha = 0.05f)
        )

        // 3. Shawl drape (khadi wrap) curves
        val drapePath = Path().apply {
            moveTo(w * 0.20f, h * 0.95f)
            quadraticTo(w * 0.40f, h * 0.78f, w * 0.60f, h * 0.82f)
            quadraticTo(w * 0.75f, h * 0.85f, w * 0.85f, h * 0.98f)
            
            moveTo(w * 0.30f, h * 0.90f)
            quadraticTo(w * 0.45f, h * 0.83f, w * 0.55f, h * 0.86f)
            
            moveTo(w * 0.25f, h * 0.98f)
            quadraticTo(w * 0.48f, h * 0.88f, w * 0.68f, h * 0.92f)
        }
        drawPath(
            path = drapePath,
            color = accentColor.copy(alpha = 0.22f),
            style = Stroke(width = 2.2f)
        )

        // 4. Glasses (Symmetrical round spectacles joined by bridge)
        val glassRadius = w * 0.12f
        val leftCenterY = h * 0.44f
        val leftCenterX = w * 0.60f
        
        // Glasses lens
        drawCircle(
            color = accentColor.copy(alpha = 0.6f),
            radius = glassRadius,
            center = Offset(leftCenterX, leftCenterY),
            style = Stroke(width = 2.5f)
        )
        // Ear temple piece/stem of glasses going back
        drawLine(
            color = accentColor.copy(alpha = 0.4f),
            start = Offset(leftCenterX - glassRadius, leftCenterY),
            end = Offset(w * 0.45f, h * 0.42f),
            strokeWidth = 2f
        )
        // Nose bridge connecting lenses/face
        val bridgePath = Path().apply {
            moveTo(leftCenterX + glassRadius, leftCenterY - 2f)
            quadraticTo(w * 0.73f, h * 0.45f, w * 0.74f, h * 0.50f)
        }
        drawPath(
            path = bridgePath,
            color = accentColor.copy(alpha = 0.5f),
            style = Stroke(width = 2f)
        )

        // 5. Smiling expression lines (eye crease, smile crease, mustache, ear)
        // Ear lobe
        val earPath = Path().apply {
            moveTo(w * 0.45f, h * 0.48f)
            quadraticTo(w * 0.38f, h * 0.52f, w * 0.41f, h * 0.62f)
            quadraticTo(w * 0.45f, h * 0.68f, w * 0.48f, h * 0.58f)
        }
        drawPath(
            path = earPath,
            color = accentColor.copy(alpha = 0.25f),
            style = Stroke(width = 2f)
        )
        
        // Eye closed smile wrinkle
        val eyeLine = Path().apply {
            moveTo(leftCenterX - 5f, leftCenterY - 4f)
            quadraticTo(leftCenterX + 10f, leftCenterY - 1f, leftCenterX + 18f, leftCenterY + 4f)
            moveTo(leftCenterX + 5f, leftCenterY - 10f)
            quadraticTo(leftCenterX + 12f, leftCenterY - 6f, leftCenterX + 14f, leftCenterY - 1f)
        }
        drawPath(
            path = eyeLine,
            color = accentColor.copy(alpha = 0.5f),
            style = Stroke(width = 1.8f)
        )

        // Smile crease
        val smileLine = Path().apply {
            moveTo(w * 0.68f, h * 0.59f)
            quadraticTo(w * 0.69f, h * 0.65f, w * 0.65f, h * 0.70f)
        }
        drawPath(
            path = smileLine,
            color = accentColor.copy(alpha = 0.4f),
            style = Stroke(width = 1.8f)
        )

        // Stylized eyebrow
        val eyebrow = Path().apply {
            moveTo(w * 0.54f, h * 0.35f)
            quadraticTo(w * 0.63f, h * 0.33f, w * 0.68f, h * 0.37f)
        }
        drawPath(
            path = eyebrow,
            color = accentColor.copy(alpha = 0.35f),
            style = Stroke(width = 1.5f)
        )
    }
}
