package com.example.ui.game

import android.text.format.DateUtils
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.audio.SoundSynthManager
import com.example.ui.components.DenominationSelector
import com.example.ui.components.RupeeNoteCard
import com.example.ui.components.StatsBillboard
import com.example.ui.components.SwipeNoteDeck
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    soundSynthManager: SoundSynthManager,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showClearDataConfirmation by remember { mutableStateOf(false) }

    // Edge-to-edge scaffolding with specialized dark luxury background
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00B894)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "₹",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                modifier = Modifier.offset(y = (-1).dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Rupee Swipe",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    // Sound toggling
                    IconButton(
                        onClick = {
                            val nextMute = !uiState.soundMuted
                            viewModel.toggleMuteState(nextMute)
                            soundSynthManager.toggleMute()
                            soundSynthManager.triggerHapticFeedback()
                        }
                    ) {
                        Icon(
                            imageVector = if (uiState.soundMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = "Toggle Mute",
                            tint = if (uiState.soundMuted) Color(0xFFFF7675) else Color(0xFF00B894)
                        )
                    }

                    // History icon
                    IconButton(
                        onClick = {
                            soundSynthManager.triggerHapticFeedback()
                            showHistoryDialog = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "View Counter History",
                            tint = Color.LightGray
                        )
                    }

                    // Settings reset options
                    IconButton(
                        onClick = {
                            soundSynthManager.triggerHapticFeedback()
                            showClearDataConfirmation = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Reset All Game Data",
                            tint = Color.LightGray.copy(alpha = 0.6f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF141D21), // Slate dark
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF141D21) // Matching sleek theme background
    ) { innerPadding ->
        
        // Main Screen layout container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF141D21), Color(0xFF0D1417))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                
                // 1. STATS BILLBOARD MODULE
                val isRushActive = uiState.speedRushState is SpeedRushState.Active
                val isRushFinished = uiState.speedRushState is SpeedRushState.Finished
                
                val rushSeconds = if (uiState.speedRushState is SpeedRushState.Active) {
                    (uiState.speedRushState as SpeedRushState.Active).secondsLeft
                } else 0
                
                val rushCount = if (uiState.speedRushState is SpeedRushState.Active) {
                    (uiState.speedRushState as SpeedRushState.Active).swipeCount
                } else if (uiState.speedRushState is SpeedRushState.Finished) {
                    (uiState.speedRushState as SpeedRushState.Finished).finalCount
                } else 0

                val puzzleText = if (uiState.currentMode == GameMode.TARGET_MATCH) {
                    "₹${uiState.targetMatch.activeTrayAmount}/₹${uiState.targetMatch.targetAmount}"
                } else ""

                val billValue = when (uiState.currentMode) {
                    GameMode.ENDLESS -> uiState.endlessTotalAmount
                    GameMode.SPEED_RUSH -> {
                        val currS = uiState.speedRushState
                        if (currS is SpeedRushState.Active) currS.totalAmount
                        else if (currS is SpeedRushState.Finished) currS.finalAmount
                        else 0
                    }
                    GameMode.TARGET_MATCH -> uiState.targetMatch.activeTrayAmount
                }

                val billsCount = when (uiState.currentMode) {
                    GameMode.ENDLESS -> uiState.endlessCount
                    GameMode.SPEED_RUSH -> rushCount
                    GameMode.TARGET_MATCH -> uiState.targetMatch.activeTrayCount
                }

                StatsBillboard(
                    mode = uiState.currentMode,
                    mainAmount = billValue,
                    noteCount = billsCount,
                    speedRushTimerSeconds = rushSeconds,
                    speedRushActive = isRushActive,
                    speedRushFinished = isRushFinished,
                    speedHighScore = uiState.speedHighScore,
                    targetMatchText = puzzleText,
                    targetMatchStreak = uiState.targetMatch.currentStreak,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // 2. DENOMINATION SELECTION CARDS ROW
                // Disable denomination selector during active challenges to prevent cheating
                val isSelectionEnabled = uiState.currentMode != GameMode.SPEED_RUSH || uiState.speedRushState is SpeedRushState.Idle
                
                if (isSelectionEnabled) {
                    DenominationSelector(
                        activeDenomination = uiState.activeDenomination,
                        soundSynthManager = soundSynthManager,
                        onDenominationSelected = { den ->
                            viewModel.selectDenomination(den)
                        },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                } else {
                    // Visual placeholder row space to keep the layout locked and stable
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "DENOMINATIONS LOCKED DURING TIMED GAMES",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF7675),
                            letterSpacing = 1.sp
                        )
                    }
                }

                // 3. PHYSICAL SWIPING DECK MODULE
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    // Show counting deck only if not in countdown or finished overlays
                    when (val currentSpeedState = uiState.speedRushState) {
                        is SpeedRushState.Countdown -> {
                            val pulseScale = rememberInfiniteTransition(label = "").animateFloat(
                                initialValue = 0.9f,
                                targetValue = 1.25f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(400, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = ""
                            )
                            
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "GET READY!",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFFEAA7),
                                    letterSpacing = 1.5.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "${currentSpeedState.secondsLeft}",
                                    fontSize = 72.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFF5252),
                                    modifier = Modifier.scale(pulseScale.value)
                                )
                            }
                        }
                        is SpeedRushState.Finished -> {
                            // Finished Card inside Deck Space
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C3E50).copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "TIME'S UP!",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "You counted ${currentSpeedState.finalCount} bills in 30 seconds!\nValue Counter: ₹${currentSpeedState.finalAmount}\n\nSpeed: ${currentSpeedState.notesPerMinute} notes / minute",
                                        color = Color.LightGray,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                    
                                    if (currentSpeedState.isNewHighScore) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            color = Color(0xFF00B894),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.scale(1.05f)
                                        ) {
                                            Text(
                                                text = "🔥 NEW HIGH SCORE!",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = {
                                                soundSynthManager.triggerHapticFeedback()
                                                viewModel.startSpeedRush()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7675))
                                        ) {
                                            Text("Play Again", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                soundSynthManager.triggerHapticFeedback()
                                                viewModel.cancelSpeedState()
                                            }
                                        ) {
                                            Text("Close", color = Color.LightGray)
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            // Target mode instructions or overlay overlays
                            if (uiState.currentMode == GameMode.TARGET_MATCH) {
                                val tm = uiState.targetMatch
                                if (tm.isMatched) {
                                    // Trigger success chime once on matching state change
                                    LaunchedEffect(Unit) {
                                        soundSynthManager.playSuccessChime()
                                        soundSynthManager.triggerHapticFeedback()
                                    }

                                    // Win state instructions
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF00B894),
                                            modifier = Modifier.size(54.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "INVOICE SETTLED!",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF00B894)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Paid exactly ₹${tm.targetAmount} to ${tm.vendorName}.\nStreak increased to ${tm.currentStreak}!",
                                            fontSize = 12.sp,
                                            color = Color.LightGray,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(
                                            onClick = {
                                                soundSynthManager.triggerHapticFeedback()
                                                viewModel.advanceTargetLevel()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B894))
                                        ) {
                                            Text("Next Client (Lvl ${tm.level + 1})", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else if (tm.isOvershot) {
                                    // Overshot State
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = Color(0xFFFF7675),
                                            modifier = Modifier.size(54.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "OVERPAID ALERTL!",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFFF7675)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "You paid ₹${tm.activeTrayAmount} which exceeds the invoice of ₹${tm.targetAmount}!\nYour payout streak was reset to 0.",
                                            fontSize = 11.sp,
                                            color = Color.LightGray,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(
                                            onClick = {
                                                soundSynthManager.triggerHapticFeedback()
                                                viewModel.resetTargetMatch()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7675))
                                        ) {
                                            Text("Clear Payout Tray", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    // Normal active matching swiper
                                    SwipeNoteDeck(
                                        denomination = uiState.activeDenomination,
                                        soundSynthManager = soundSynthManager,
                                        onSwipeComplete = {
                                            viewModel.onNoteSwiped()
                                        }
                                    )
                                }
                            } else {
                                // Default Endless or normal Game Stack Note Builder
                                SwipeNoteDeck(
                                    denomination = uiState.activeDenomination,
                                    soundSynthManager = soundSynthManager,
                                    onSwipeComplete = {
                                        viewModel.onNoteSwiped()
                                    }
                                )
                            }
                        }
                    }
                }

                // 4. LOWER INFORMATION DRAWER PANEL (Scenario briefs and triggers)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (uiState.currentMode == GameMode.TARGET_MATCH) {
                        val tm = uiState.targetMatch
                        if (!tm.isMatched && !tm.isOvershot) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2027).copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${tm.vendorName.uppercase()} (LEVEL ${tm.level})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.5.sp,
                                        color = Color(0xFF74B9FF)
                                    )
                                    Text(
                                        text = tm.purpose,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Count exactly ₹${tm.targetAmount} onto the counter table.",
                                        fontSize = 9.5.sp,
                                        color = Color.LightGray.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    } else if (uiState.currentMode == GameMode.SPEED_RUSH && uiState.speedRushState is SpeedRushState.Idle) {
                        Button(
                            onClick = {
                                soundSynthManager.triggerHapticFeedback()
                                viewModel.startSpeedRush()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7675)),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("START 30s COUNT SPEED CHALLENGE", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else if (uiState.currentMode == GameMode.ENDLESS && uiState.endlessCount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    soundSynthManager.triggerHapticFeedback()
                                    viewModel.resetEndless()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B894)),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("LOG & ARCHIVE TILL", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 11.sp)
                            }
                            
                            OutlinedButton(
                                onClick = {
                                    soundSynthManager.triggerHapticFeedback()
                                    // Just clear without archiving
                                    viewModel.resetEndless()
                                },
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("CLEAR TILL", color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    } else {
                        // Helpful instructions
                        Text(
                            text = "Flick cards upwards. Tap denominations to switch decks.",
                            color = Color.LightGray.copy(alpha = 0.5f),
                            fontSize = 9.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 5. GAME MODE SEGMENTED CONTROL TAB BAR AT BOTTOM
                val currentMode = uiState.currentMode
                Surface(
                    color = Color(0xFF0F161A),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val modes = listOf(
                            Triple(GameMode.ENDLESS, Icons.Default.AllInclusive, "Free Play"),
                            Triple(GameMode.SPEED_RUSH, Icons.Default.Alarm, "Speed Trial"),
                            Triple(GameMode.TARGET_MATCH, Icons.Default.OfflinePin, "Cash Puzzle")
                        )

                        modes.forEach { (mode, icon, title) ->
                            val isChosen = currentMode == mode
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (isChosen) {
                                            when (mode) {
                                                GameMode.ENDLESS -> Color(0xFF00B894).copy(alpha = 0.15f)
                                                GameMode.SPEED_RUSH -> Color(0xFFFF7675).copy(alpha = 0.15f)
                                                GameMode.TARGET_MATCH -> Color(0xFF74B9FF).copy(alpha = 0.15f)
                                            }
                                        } else Color.Transparent
                                    )
                                    .clickable {
                                        if (!isChosen) {
                                            soundSynthManager.triggerHapticFeedback()
                                            viewModel.setGameMode(mode)
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = title,
                                        tint = if (isChosen) {
                                            when (mode) {
                                                GameMode.ENDLESS -> Color(0xFF00B894)
                                                GameMode.SPEED_RUSH -> Color(0xFFFF7675)
                                                GameMode.TARGET_MATCH -> Color(0xFF74B9FF)
                                            }
                                        } else Color.LightGray.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = title,
                                        fontSize = 10.sp,
                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isChosen) {
                                            when (mode) {
                                                GameMode.ENDLESS -> Color(0xFF00B894)
                                                GameMode.SPEED_RUSH -> Color(0xFFFF7675)
                                                GameMode.TARGET_MATCH -> Color(0xFF74B9FF)
                                            }
                                        } else Color.LightGray.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- DIALOGS & OVERLAYS ---

            // A. Dialog 1: Ledger Counting History List Log
            if (showHistoryDialog) {
                Dialog(onDismissRequest = { showHistoryDialog = false }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.72f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E272C)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Count records log".uppercase(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            if (uiState.historyLog.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.AllInclusive,
                                            contentDescription = null,
                                            tint = Color.LightGray.copy(alpha = 0.15f),
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "LEDGER EMPTY",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.LightGray.copy(alpha = 0.4f)
                                        )
                                        Text(
                                            text = "Archived counting runs will list here.",
                                            fontSize = 9.sp,
                                            color = Color.LightGray.copy(alpha = 0.3f),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(uiState.historyLog) { session ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.Black.copy(alpha = 0.25f))
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Circular Denomination Color Chip
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (session.denominationValue > 0) {
                                                            val den = RupeeDenomination.values().firstOrNull { it.value == session.denominationValue }
                                                            if (den != null) Color(android.graphics.Color.parseColor(den.colorHex)) else Color(0xFF2D3436)
                                                        } else Color(0xFF74B9FF).copy(alpha = 0.2f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (session.denominationValue > 0) "₹${session.denominationValue}" else "Mix",
                                                    fontSize = if (session.denominationValue > 99) 8.sp else 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (session.denominationValue > 0) {
                                                        val den = RupeeDenomination.values().firstOrNull { it.value == session.denominationValue }
                                                        if (den != null) Color(android.graphics.Color.parseColor(den.darkColorHex)) else Color.White
                                                    } else Color(0xFF74B9FF)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            // Text description details
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    // Mode Badge
                                                    Text(
                                                        text = session.gameMode.uppercase(),
                                                        fontSize = 7.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = when (session.gameMode) {
                                                            "Endless" -> Color(0xFF00B894)
                                                            "Speed Rush" -> Color(0xFFFF7675)
                                                            else -> Color(0xFF74B9FF)
                                                        }
                                                    )
                                                    // Date diff
                                                    val timeText = DateUtils.getRelativeTimeSpanString(
                                                        session.timestamp,
                                                        System.currentTimeMillis(),
                                                        DateUtils.MINUTE_IN_MILLIS
                                                    ).toString()
                                                    
                                                    Text(
                                                        text = timeText,
                                                        fontSize = 7.5.sp,
                                                        color = Color.LightGray.copy(alpha = 0.4f)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(2.dp))

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "₹" + NumberFormat.getNumberInstance(Locale("en", "IN")).format(session.totalAmount),
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                    
                                                    Text(
                                                        text = "${session.noteCount} notes" + (if (session.notesPerMinute > 0) " (${session.notesPerMinute} N/m)" else ""),
                                                        fontSize = 9.5.sp,
                                                        color = Color.LightGray.copy(alpha = 0.7f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    soundSynthManager.triggerHapticFeedback()
                                    showHistoryDialog = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D3436))
                            ) {
                                Text("Dismiss", color = Color.White)
                            }
                        }
                    }
                }
            }

            // B. Dialog 2: Reset database confirmation
            if (showClearDataConfirmation) {
                AlertDialog(
                    onDismissRequest = { showClearDataConfirmation = false },
                    title = { Text("Wipe High Scores & Stats?", fontWeight = FontWeight.Bold) },
                    text = { Text("This will permanently clear all counting statistics, record boards, streaks, and transaction logs. This action cannot be undone.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                soundSynthManager.triggerHapticFeedback()
                                viewModel.clearAllData()
                                showClearDataConfirmation = false
                            }
                        ) {
                            Text("Wipe Everything", color = Color(0xFFFF7675), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearDataConfirmation = false }) {
                            Text("Cancel", color = Color.White)
                        }
                    },
                    containerColor = Color(0xFF1E272C),
                    titleContentColor = Color.White,
                    textContentColor = Color.LightGray
                )
            }
        }
    }
}
