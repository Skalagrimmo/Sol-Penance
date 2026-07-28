package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SettingsEntity
import com.example.ui.screens.LevelBuilderScreen
import com.example.ui.screens.MainGameScreen
import com.example.ui.screens.TitleMenuScreen
import com.example.ui.theme.SolPenanceTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.ScreenState

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SolPenanceTheme {
                val saveSlots by viewModel.saveSlots.collectAsStateWithLifecycle()
                val settingsState by viewModel.settings.collectAsStateWithLifecycle()
                val relics by viewModel.relics.collectAsStateWithLifecycle()

                val currentSettings = settingsState ?: SettingsEntity()
                var currentScreen by remember { mutableStateOf(ScreenState.TITLE_MENU) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        ScreenState.TITLE_MENU -> {
                            TitleMenuScreen(
                                saveSlots = saveSlots,
                                onStartNewGame = { slotId ->
                                    viewModel.startNewGame(slotId)
                                    currentScreen = ScreenState.PLAYING_GAME
                                },
                                onLoadSaveSlot = { slot ->
                                    viewModel.loadSaveSlot(slot)
                                    currentScreen = ScreenState.PLAYING_GAME
                                },
                                onOpenLevelBuilder = {
                                    currentScreen = ScreenState.LEVEL_BUILDER
                                },
                                onOpenSettings = {
                                    viewModel.startNewGame(1)
                                    currentScreen = ScreenState.PLAYING_GAME
                                }
                            )
                        }
                        ScreenState.LEVEL_BUILDER -> {
                            LevelBuilderScreen(
                                builderState = viewModel.builderState,
                                gameEngine = viewModel.engine,
                                onTestLevel = {
                                    currentScreen = ScreenState.PLAYING_GAME
                                },
                                onSaveLevelToDb = { name, csvData ->
                                    viewModel.saveCustomLevel(name, csvData)
                                },
                                onExitBuilder = {
                                    currentScreen = ScreenState.TITLE_MENU
                                }
                            )
                        }
                        ScreenState.PLAYING_GAME -> {
                            MainGameScreen(
                                engine = viewModel.engine,
                                settings = currentSettings,
                                relics = relics,
                                onSaveGame = { viewModel.saveGameProgress() },
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onQuitToTitle = { currentScreen = ScreenState.TITLE_MENU }
                            )
                        }
                    }
                }
            }
        }
    }
}
