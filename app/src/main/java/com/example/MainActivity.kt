package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.game.GameViewModel
import com.example.model.GameMode
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

enum class ScreenState {
    MAIN_MENU,
    CHARACTER_SELECT,
    GAME_ARENA,
    ARMORY
}

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf(ScreenState.MAIN_MENU) }
                    var selectedGameMode by remember { mutableStateOf(GameMode.AI_VERSUS) }
                    val uiState by gameViewModel.uiState.collectAsState()

                    Crossfade(
                        targetState = currentScreen,
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            ScreenState.MAIN_MENU -> {
                                MainMenuScreen(
                                    userCoins = uiState.userCoins,
                                    totalWins = uiState.totalWins,
                                    totalMatches = uiState.totalMatches,
                                    onStartPassAndPlay = {
                                        selectedGameMode = GameMode.PASS_AND_PLAY
                                        currentScreen = ScreenState.CHARACTER_SELECT
                                    },
                                    onStartAiMatch = {
                                        selectedGameMode = GameMode.AI_VERSUS
                                        currentScreen = ScreenState.CHARACTER_SELECT
                                    },
                                    onStartTrials = {
                                        selectedGameMode = GameMode.ARTILLERY_RANGE
                                        currentScreen = ScreenState.CHARACTER_SELECT
                                    },
                                    onOpenArmory = {
                                        currentScreen = ScreenState.ARMORY
                                    }
                                )
                            }
                            ScreenState.CHARACTER_SELECT -> {
                                CharacterSelectScreen(
                                    gameMode = selectedGameMode,
                                    onBack = { currentScreen = ScreenState.MAIN_MENU },
                                    onStartMatch = { p1Char, p2Char, p1Name, p2Name, botDiff, theme ->
                                        gameViewModel.initMatch(
                                            mode = selectedGameMode,
                                            p1Char = p1Char,
                                            p2Char = p2Char,
                                            p1Name = p1Name,
                                            p2Name = p2Name,
                                            botDiff = botDiff,
                                            theme = theme
                                        )
                                        currentScreen = ScreenState.GAME_ARENA
                                    }
                                )
                            }
                            ScreenState.GAME_ARENA -> {
                                GameScreen(
                                    viewModel = gameViewModel,
                                    onReturnToMenu = {
                                        currentScreen = ScreenState.MAIN_MENU
                                    }
                                )
                            }
                            ScreenState.ARMORY -> {
                                ArmoryScreen(
                                    userCoins = uiState.userCoins,
                                    onBack = { currentScreen = ScreenState.MAIN_MENU }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
