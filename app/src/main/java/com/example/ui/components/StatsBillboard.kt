package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.game.GameMode
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun StatsBillboard(
    mode: GameMode,
    mainAmount: Int,
    noteCount: Int,
    speedRushTimerSeconds: Int = 0,
    speedRushActive: Boolean = false,
    speedRushFinished: Boolean = false,
    speedHighScore: Int = 0,
    targetMatchText: String = "",
    targetMatchStreak: Int = 0,
    modifier: Modifier = Modifier
) {
    // Format amount into Indian Number format (e.g., Lakhs and Crores grouping)
    val indianCurrencyFormat = remember(mainAmount) {
        try {
            // "en-IN" locale handles the correct Indian comma placement (e.g. 12,34,567 instead of 1,234,567)
            val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            formatter.maximumFractionDigits = 0
            val formatted = formatter.format(mainAmount)
            // Clean up double symbols or standard space
            formatted.replace("INR", "₹").replace("Rs.", "₹").trim()
        } catch (e: Exception) {
            "₹$mainAmount"
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2D3436).copy(alpha = 0.8f),
                        Color(0xFF636E72).copy(alpha = 0.2f),
                        Color(0xFF2D3436).copy(alpha = 0.8f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E272C) // Sleek luxury graphite black
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode Banner Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left badge - Mode Label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when (mode) {
                                GameMode.ENDLESS -> Color(0xFF00B894).copy(alpha = 0.15f)
                                GameMode.SPEED_RUSH -> Color(0xFFD63031).copy(alpha = 0.15f)
                                GameMode.TARGET_MATCH -> Color(0xFF0984E3).copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = when (mode) {
                            GameMode.ENDLESS -> Icons.Default.AllInclusive
                            GameMode.SPEED_RUSH -> Icons.Default.Alarm
                            GameMode.TARGET_MATCH -> Icons.Default.OfflinePin
                        },
                        contentDescription = null,
                        tint = when (mode) {
                            GameMode.ENDLESS -> Color(0xFF00B894)
                            GameMode.SPEED_RUSH -> Color(0xFFFF7675)
                            GameMode.TARGET_MATCH -> Color(0xFF74B9FF)
                        },
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when (mode) {
                            GameMode.ENDLESS -> "Free Count"
                            GameMode.SPEED_RUSH -> "30s Speed Rush"
                            GameMode.TARGET_MATCH -> "Invoice Puzzle"
                        }.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = when (mode) {
                            GameMode.ENDLESS -> Color(0xFF00B894)
                            GameMode.SPEED_RUSH -> Color(0xFFFF7675)
                            GameMode.TARGET_MATCH -> Color(0xFF74B9FF)
                        }
                    )
                }

                // Right Badge - Stat Summary
                if (mode == GameMode.SPEED_RUSH) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = Color(0xFFFFEAA7),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Best: $speedHighScore bills",
                            color = Color(0xFFFFEAA7),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else if (mode == GameMode.TARGET_MATCH) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Streak: 🔥 $targetMatchStreak",
                            color = Color(0xFFFDCB6E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalAtm,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "TILL LEDGER",
                            color = Color.LightGray,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Cash Counter
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = indianCurrencyFormat,
                    transitionSpec = {
                        val enter = slideInVertically { height -> -height }
                        val exit = slideOutVertically { height -> height }
                        enter with exit
                    }
                ) { text ->
                    Text(
                        text = text,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "TOTAL VALUE COUNTED",
                        color = Color.LightGray.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub stats panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(vertical = 10.dp, horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stat 1: Bill Count
                Column {
                    Text(
                        text = "NOTES SWIPED",
                        color = Color.LightGray.copy(alpha = 0.5f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$noteCount bills",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                // Divider line
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .width(1.dp)
                        .background(Color.LightGray.copy(alpha = 0.15f))
                )

                // Stat 2: Mode Specific Detail (Timer or Goal Level)
                Column(horizontalAlignment = Alignment.End) {
                    if (mode == GameMode.SPEED_RUSH) {
                        Text(
                            text = "TIME REMAINING",
                            color = Color(0xFFFF7675),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${speedRushTimerSeconds}s",
                                color = if (speedRushTimerSeconds < 8) Color(0xFFFF7675) else Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    } else if (mode == GameMode.TARGET_MATCH) {
                        Text(
                            text = "PUZZLE TARGET",
                            color = Color(0xFF74B9FF),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = targetMatchText,
                            color = Color(0xFF74B9FF),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                    } else {
                        // Endless: Avg value speed placeholder or simple tip
                        Text(
                            text = "SESSION ACTIVE",
                            color = Color(0xFF00B894),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "FREE SWIPE",
                            color = Color(0xFF00B894),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
