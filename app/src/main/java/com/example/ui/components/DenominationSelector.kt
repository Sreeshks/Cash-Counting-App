package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.audio.SoundSynthManager
import com.example.ui.game.RupeeDenomination

@Composable
fun DenominationSelector(
    activeDenomination: RupeeDenomination,
    soundSynthManager: SoundSynthManager,
    onDenominationSelected: (RupeeDenomination) -> Unit,
    modifier: Modifier = Modifier
) {
    val denominations = RupeeDenomination.values()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SELECT NOTE BUNDLE",
                color = Color.LightGray.copy(alpha = 0.6f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(denominations) { den ->
                val isSelected = den == activeDenomination
                
                // Animatable configurations for selection feels
                val scaleFactor by animateFloatAsState(if (isSelected) 1.06f else 0.94f, label = "scale")
                val opacityFactor by animateFloatAsState(if (isSelected) 1.0f else 0.55f, label = "alpha")

                val baseColor = remember(den) { Color(android.graphics.Color.parseColor(den.colorHex)) }
                val accentColor = remember(den) { Color(android.graphics.Color.parseColor(den.darkColorHex)) }

                Box(
                    modifier = Modifier
                        .scale(scaleFactor)
                        .alpha(opacityFactor)
                        .width(82.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(baseColor)
                        .border(
                            width = if (isSelected) 2.2.dp else 1.dp,
                            color = if (isSelected) accentColor else accentColor.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            if (!isSelected) {
                                soundSynthManager.triggerHapticFeedback()
                                onDenominationSelected(den)
                            }
                        }
                        .padding(5.dp)
                ) {
                    // Micro note schematic representation
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "₹${den.value}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                fontFamily = FontFamily.SansSerif
                            )
                            
                            // Tiny serial-line bar
                            Box(
                                modifier = Modifier
                                    .width(1.2.dp)
                                    .height(20.dp)
                                    .background(Color(0xFF00B894).copy(alpha = 0.6f))
                            )
                        }

                        // Bottom description tag
                        Text(
                            text = den.prominentColorName.split(" ").last().uppercase(),
                            fontSize = 6.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor.copy(alpha = 0.5f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
