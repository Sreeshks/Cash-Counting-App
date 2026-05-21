package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.audio.SoundSynthManager
import com.example.ui.game.GameScreen
import com.example.ui.game.GameViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var soundSynthManager: SoundSynthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Instantiate the sound and haptic synthesizer
        soundSynthManager = SoundSynthManager(applicationContext)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val gameViewModel: GameViewModel = viewModel()
                    GameScreen(
                        viewModel = gameViewModel,
                        soundSynthManager = soundSynthManager
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Safely dispose native audio track resources
        soundSynthManager.release()
    }
}
