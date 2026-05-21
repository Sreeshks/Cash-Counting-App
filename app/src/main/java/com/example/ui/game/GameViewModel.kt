package com.example.ui.game

import android.app.Application
import android.content.Context
import android.os.CountDownTimer
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import kotlin.random.Random

enum class GameMode {
    ENDLESS,
    SPEED_RUSH,
    TARGET_MATCH
}

sealed interface SpeedRushState {
    object Idle : SpeedRushState
    data class Countdown(val secondsLeft: Int) : SpeedRushState
    data class Active(val secondsLeft: Int, val swipeCount: Int, val totalAmount: Int) : SpeedRushState
    data class Finished(val finalCount: Int, val finalAmount: Int, val notesPerMinute: Int, val isNewHighScore: Boolean) : SpeedRushState
}

data class TargetMatchDetail(
    val invoiceId: String,
    val vendorName: String,
    val purpose: String,
    val targetAmount: Int,
    val activeTrayAmount: Int,
    val activeTrayCount: Int,
    val noteComposition: Map<RupeeDenomination, Int>,
    val level: Int,
    val currentStreak: Int,
    val isMatched: Boolean,
    val isOvershot: Boolean
)

data class GameUiState(
    val currentMode: GameMode = GameMode.ENDLESS,
    val activeDenomination: RupeeDenomination = RupeeDenomination.R500,
    
    // Endless mode states
    val endlessCount: Int = 0,
    val endlessTotalAmount: Int = 0,
    
    // Speed Rush state
    val speedRushState: SpeedRushState = SpeedRushState.Idle,
    val speedHighScore: Int = 0,
    
    // Target Match state
    val targetMatch: TargetMatchDetail = TargetMatchDetail(
        invoiceId = "#INV-1001",
        vendorName = "Pandey Ji Chai Tapri",
        purpose = "Ginger Cutting Chai & Bun Maska",
        targetAmount = 140,
        activeTrayAmount = 0,
        activeTrayCount = 0,
        noteComposition = emptyMap(),
        level = 1,
        currentStreak = 0,
        isMatched = false,
        isOvershot = false
    ),
    val targetHighScoreStreak: Int = 0,
    
    // Audio Control
    val soundMuted: Boolean = false,
    
    // History
    val historyLog: List<CountingSession> = emptyList()
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("rupee_counting_prefs", Context.MODE_PRIVATE)
    
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var speedRushTimer: CountDownTimer? = null
    
    // Invoice mock templates to generate rich scenarios
    private val retailScenarios = listOf(
        Pair("Pandey Ji Chai Tapri", "Cutting Chai & Hot Samosas"),
        Pair("Mumbai Local Autowala", "Rickshaw Fare to Bandra"),
        Pair("Sarojini Garments", "Premium Kurti & Jhumkas"),
        Pair("Haldiram Sweets", "Kaju Katli Boxes & Mango Lassi"),
        Pair("Raju's Coconut Water", "In-tender Coconuts for the group"),
        Pair("Nalli Silks", "Pure Banarasi Kanjeevaram Saree"),
        Pair("Delhi Chaat Corner", "Gol Gappas with Spicy Tangy Water"),
        Pair("Khadi Gramodyog", "Handspun Linen Nehru Jackets"),
        Pair("Goa Beach Shack", "Sea-breeze mocktails & Grilled Paneer"),
        Pair("Darjeeling Tea Estate", "Organic First-Flush Tea Bags")
    )

    init {
        loadDataFromPrefs()
        generateNewTarget(resetStreak = true, initialLevel = 1)
    }

    private fun loadDataFromPrefs() {
        val endlessCount = prefs.getInt("endless_count", 0)
        val endlessTotal = prefs.getInt("endless_total", 0)
        val speedHigh = prefs.getInt("speed_high_score", 0)
        val streakHigh = prefs.getInt("target_max_streak", 0)
        val isMuted = prefs.getBoolean("is_muted", false)
        
        // Load simple CSV serialized history to maintain compile guarantee with 0 extra dependencies
        val rawHistory = prefs.getString("session_history_csv", "") ?: ""
        val parsedHistory = parseHistoryCsv(rawHistory)

        _uiState.update { 
            it.copy(
                endlessCount = endlessCount,
                endlessTotalAmount = endlessTotal,
                speedHighScore = speedHigh,
                targetHighScoreStreak = streakHigh,
                soundMuted = isMuted,
                historyLog = parsedHistory
            )
        }
    }

    private fun saveDataToPrefs() {
        prefs.edit().apply {
            putInt("endless_count", _uiState.value.endlessCount)
            putInt("endless_total", _uiState.value.endlessTotalAmount)
            putInt("speed_high_score", _uiState.value.speedHighScore)
            putInt("target_max_streak", _uiState.value.targetHighScoreStreak)
            putBoolean("is_muted", _uiState.value.soundMuted)
            putString("session_history_csv", serializeHistoryToCsv(_uiState.value.historyLog))
            apply()
        }
    }

    fun setGameMode(mode: GameMode) {
        cancelSpeedState()
        _uiState.update { 
            it.copy(currentMode = mode)
        }
        if (mode == GameMode.TARGET_MATCH) {
            // Ensure target is prepared
            if (_uiState.value.targetMatch.activeTrayAmount == 0 && _uiState.value.targetMatch.isMatched) {
                generateNewTarget(resetStreak = false, initialLevel = _uiState.value.targetMatch.level)
            }
        }
    }

    fun selectDenomination(den: RupeeDenomination) {
        _uiState.update { 
            it.copy(activeDenomination = den)
        }
    }

    fun toggleMuteState(muted: Boolean) {
        _uiState.update {
            it.copy(soundMuted = muted)
        }
        saveDataToPrefs()
    }

    /**
     * Called whenever a user successfully flings/swipes a banknote on the screen.
     */
    fun onNoteSwiped() {
        val activeDen = _uiState.value.activeDenomination
        
        when (_uiState.value.currentMode) {
            GameMode.ENDLESS -> {
                _uiState.update { state ->
                    state.copy(
                        endlessCount = state.endlessCount + 1,
                        endlessTotalAmount = state.endlessTotalAmount + activeDen.value
                    )
                }
                saveDataToPrefs()
            }
            GameMode.SPEED_RUSH -> {
                val currentRushState = _uiState.value.speedRushState
                if (currentRushState is SpeedRushState.Active) {
                    val updatedCount = currentRushState.swipeCount + 1
                    val updatedAmount = currentRushState.totalAmount + activeDen.value
                    _uiState.update { state ->
                        state.copy(
                            speedRushState = SpeedRushState.Active(
                                secondsLeft = currentRushState.secondsLeft,
                                swipeCount = updatedCount,
                                totalAmount = updatedAmount
                            )
                        )
                    }
                }
            }
            GameMode.TARGET_MATCH -> {
                val currentTarget = _uiState.value.targetMatch
                if (currentTarget.isMatched || currentTarget.isOvershot) return

                val newTrayAmount = currentTarget.activeTrayAmount + activeDen.value
                val newComposition = currentTarget.noteComposition.toMutableMap().apply {
                    this[activeDen] = (this[activeDen] ?: 0) + 1
                }
                
                val isMatched = newTrayAmount == currentTarget.targetAmount
                val isOvershot = newTrayAmount > currentTarget.targetAmount
                
                var newStreak = currentTarget.currentStreak
                var newHighScoreStreak = _uiState.value.targetHighScoreStreak
                
                if (isMatched) {
                    newStreak += 1
                    if (newStreak > newHighScoreStreak) {
                        newHighScoreStreak = newStreak
                    }
                    // Capture historic log
                    logSession(
                        denominationValue = 0, // dynamic mix
                        noteCount = currentTarget.activeTrayCount + 1,
                        totalAmount = newTrayAmount,
                        gameMode = "Target Match",
                        accuracy = 1.0f,
                        duration = 0,
                        npm = 0
                    )
                } else if (isOvershot) {
                    newStreak = 0 // broke streak
                }

                _uiState.update { state ->
                    state.copy(
                        targetHighScoreStreak = newHighScoreStreak,
                        targetMatch = currentTarget.copy(
                            activeTrayAmount = newTrayAmount,
                            activeTrayCount = currentTarget.activeTrayCount + 1,
                            noteComposition = newComposition,
                            isMatched = isMatched,
                            isOvershot = isOvershot,
                            currentStreak = newStreak
                        )
                    )
                }
                saveDataToPrefs()
            }
        }
    }

    /**
     * Reset endless counting values to ₹0.
     */
    fun resetEndless() {
        if (_uiState.value.endlessCount > 0) {
            logSession(
                denominationValue = _uiState.value.activeDenomination.value,
                noteCount = _uiState.value.endlessCount,
                totalAmount = _uiState.value.endlessTotalAmount,
                gameMode = "Endless",
                accuracy = 1.0f,
                duration = 0,
                npm = 0
            )
        }
        _uiState.update { 
            it.copy(
                endlessCount = 0,
                endlessTotalAmount = 0
            )
        }
        saveDataToPrefs()
    }

    /**
     * Back to Game state
     */
    fun cancelSpeedState() {
        speedRushTimer?.cancel()
        speedRushTimer = null
        _uiState.update {
            it.copy(speedRushState = SpeedRushState.Idle)
        }
    }

    /**
     * Start the 30-Second Speed Rush game mode.
     */
    fun startSpeedRush() {
        cancelSpeedState()
        
        // Step 1: Start index countdown (3s -> 2s -> 1s)
        _uiState.update { state ->
            state.copy(speedRushState = SpeedRushState.Countdown(3))
        }

        object : CountDownTimer(3100, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val progress = (millisUntilFinished / 1000).toInt() + 1
                if (progress in 1..3) {
                    _uiState.update { state ->
                        state.copy(speedRushState = SpeedRushState.Countdown(progress))
                    }
                }
            }

            override fun onFinish() {
                // Step 2: Start 30 seconds active rush timer
                startActiveSpeedRushTimer()
            }
        }.start()
    }

    private fun startActiveSpeedRushTimer() {
        _uiState.update { state ->
            state.copy(speedRushState = SpeedRushState.Active(secondsLeft = 30, swipeCount = 0, totalAmount = 0))
        }

        speedRushTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secRemaining = (millisUntilFinished / 1000).toInt()
                _uiState.update { state ->
                    val currentState = state.speedRushState
                    if (currentState is SpeedRushState.Active) {
                        state.copy(
                            speedRushState = currentState.copy(secondsLeft = secRemaining)
                        )
                    } else {
                        state
                    }
                }
            }

            override fun onFinish() {
                val stateSnapshot = _uiState.value
                val currentState = stateSnapshot.speedRushState
                if (currentState is SpeedRushState.Active) {
                    val count = currentState.swipeCount
                    val amt = currentState.totalAmount
                    val notesPerValue = count * 2 // 30s test -> multiply by 2 for PM
                    
                    val isNewHigh = count > stateSnapshot.speedHighScore
                    val newHigh = if (isNewHigh) count else stateSnapshot.speedHighScore

                    _uiState.update { state ->
                        state.copy(
                            speedHighScore = newHigh,
                            speedRushState = SpeedRushState.Finished(
                                finalCount = count,
                                finalAmount = amt,
                                notesPerMinute = notesPerValue,
                                isNewHighScore = isNewHigh
                            )
                        )
                    }

                    logSession(
                        denominationValue = stateSnapshot.activeDenomination.value,
                        noteCount = count,
                        totalAmount = amt,
                        gameMode = "Speed Rush",
                        accuracy = 1.0f,
                        duration = 30,
                        npm = notesPerValue
                    )
                    saveDataToPrefs()
                }
            }
        }.start()
    }

    /**
     * Target Match Gameplay actions
     */
    fun resetTargetMatch() {
        val currentTarget = _uiState.value.targetMatch
        _uiState.update { state ->
            state.copy(
                targetMatch = currentTarget.copy(
                    activeTrayAmount = 0,
                    activeTrayCount = 0,
                    noteComposition = emptyMap(),
                    isMatched = false,
                    isOvershot = false
                )
            )
        }
    }

    fun generateNewTarget(resetStreak: Boolean, initialLevel: Int) {
        val streak = if (resetStreak) 0 else _uiState.value.targetMatch.currentStreak
        val level = if (resetStreak) 1 else kotlin.math.max(1, initialLevel)
        
        // Core invoice algorithms:
        // Generate a random customer and purpose from templates
        val scenarioIndex = Random.nextInt(retailScenarios.size)
        val scenario = retailScenarios[scenarioIndex]
        
        // Calculate a target sum based on level difficulty
        // Level 1: Under ₹200 (chump change)
        // Level 2: Under ₹1000 (standard cafeteria)
        // Level 3: Under ₹5000 (retail market)
        // Level 4: Under ₹15000 (electronics / boutique)
        val targetAmount: Int = when {
            level == 1 -> {
                // Multiples of 10 or 20 or 50 up to 200
                val possible = listOf(30, 40, 50, 70, 80, 110, 120, 130, 140, 160, 180, 200)
                possible[Random.nextInt(possible.size)]
            }
            level == 2 -> {
                // Multiples of 50 or 100 up to 1000
                (Random.nextInt(5, 20) * 50)
            }
            level == 3 -> {
                // Multiples of 100 or 200 or 500 up to 5000
                val options = listOf(1200, 1500, 1800, 2200, 2500, 2800, 3100, 3500, 4200, 4500)
                options[Random.nextInt(options.size)]
            }
            else -> {
                // Multiples of 500 or 2000 up to 20000
                val base = Random.nextInt(10, 40) * 500
                base
            }
        }

        val invoiceNumber = "#INV-${Random.nextInt(1000, 9999)}"

        _uiState.update { state ->
            state.copy(
                targetMatch = TargetMatchDetail(
                    invoiceId = invoiceNumber,
                    vendorName = scenario.first,
                    purpose = scenario.second,
                    targetAmount = targetAmount,
                    activeTrayAmount = 0,
                    activeTrayCount = 0,
                    noteComposition = emptyMap(),
                    level = level,
                    currentStreak = streak,
                    isMatched = false,
                    isOvershot = false
                )
            )
        }
    }

    fun advanceTargetLevel() {
        val currentTarget = _uiState.value.targetMatch
        val nextLevel = currentTarget.level + 1
        generateNewTarget(resetStreak = false, initialLevel = nextLevel)
    }

    /**
     * Clear all high scores and list logs
     */
    fun clearAllData() {
        _uiState.update {
            GameUiState().copy(soundMuted = it.soundMuted)
        }
        prefs.edit().clear().apply {
            putBoolean("is_muted", _uiState.value.soundMuted)
            apply()
        }
        generateNewTarget(resetStreak = true, initialLevel = 1)
    }

    /**
     * Static history utilities
     */
    private fun logSession(
        denominationValue: Int,
        noteCount: Int,
        totalAmount: Int,
        gameMode: String,
        accuracy: Float,
        duration: Int,
        npm: Int
    ) {
        val newSession = CountingSession(
            id = UUID.randomUUID().toString(),
            timestamp = System.currentTimeMillis(),
            denominationValue = denominationValue,
            noteCount = noteCount,
            totalAmount = totalAmount,
            gameMode = gameMode,
            accuracy = accuracy,
            durationSeconds = duration,
            notesPerMinute = npm
        )
        
        _uiState.update { state ->
            // Keep maximum 30 elements in listhistory to prevent visual fatigue and resource bloat
            val currentHistory = state.historyLog.toMutableList()
            currentHistory.add(0, newSession)
            if (currentHistory.size > 30) {
                currentHistory.removeAt(currentHistory.lastIndex)
            }
            state.copy(historyLog = currentHistory)
        }
        saveDataToPrefs()
    }

    // Direct CSV serializing methods to prevent potential issues with custom JSON plugins in compile system
    private fun serializeHistoryToCsv(history: List<CountingSession>): String {
        val sb = StringBuilder()
        for (item in history) {
            sb.append("${item.id},${item.timestamp},${item.denominationValue},${item.noteCount},${item.totalAmount},${item.gameMode},${item.accuracy},${item.durationSeconds},${item.notesPerMinute}|")
        }
        return sb.toString()
    }

    private fun parseHistoryCsv(csv: String): List<CountingSession> {
        if (csv.isEmpty()) return emptyList()
        val list = mutableListOf<CountingSession>()
        try {
            val sessionsLine = csv.split("|")
            for (line in sessionsLine) {
                if (line.trim().isEmpty()) continue
                val p = line.split(",")
                if (p.size >= 9) {
                    list.add(
                        CountingSession(
                            id = p[0],
                            timestamp = p[1].toLongOrNull() ?: System.currentTimeMillis(),
                            denominationValue = p[2].toIntOrNull() ?: 500,
                            noteCount = p[3].toIntOrNull() ?: 1,
                            totalAmount = p[4].toIntOrNull() ?: 500,
                            gameMode = p[5],
                            accuracy = p[6].toFloatOrNull() ?: 1.0f,
                            durationSeconds = p[7].toIntOrNull() ?: 0,
                            notesPerMinute = p[8].toIntOrNull() ?: 0
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    override fun onCleared() {
        super.onCleared()
        speedRushTimer?.cancel()
    }
}
