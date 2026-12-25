package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.game.OakGameEngine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenState {
    TITLE_MENU,
    PLAYING_GAME,
    LEVEL_BUILDER
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = GameRepository(db.gameDao())

    val engine = OakGameEngine()
    val builderState = com.example.engine.builder.TiledLevelBuilderState()

    val saveSlots: StateFlow<List<SaveSlotEntity>> = repository.getAllSaveSlots()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val settings: StateFlow<SettingsEntity?> = repository.getSettingsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsEntity()
        )

    val relics: StateFlow<List<LoreRelicEntity>> = repository.getAllRelics()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val customLevels: StateFlow<List<CustomLevelEntity>> = repository.getAllCustomLevels()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun startNewGame(slotId: Int) {
        val newSlot = SaveSlotEntity(
            slotId = slotId,
            currentHealth = 100f,
            maxHealth = 100f,
            currentLux = 100f,
            maxLux = 100f,
            currentRoomId = "ROOM_VERDANT_CANOPY_1",
            playerY = 500f, equippedRelics = "", activatedMonoliths = ""
        )
        engine.loadSaveSlot(newSlot)
        saveGameProgress()
    }

    fun loadSaveSlot(slot: SaveSlotEntity) {
        engine.loadSaveSlot(slot)
    }

    fun saveGameProgress() {
        if (engine.currentRoomId == "CUSTOM_LEVEL") return
        val snapshot = engine.toSaveSlotEntity()
        viewModelScope.launch {
            repository.saveGame(snapshot)
        }
    }

    fun updateSettings(newSettings: SettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
        }
    }

    fun saveCustomLevel(name: String, csvData: String) {
        viewModelScope.launch {
            val level = CustomLevelEntity(
                levelId = "LEVEL_${System.currentTimeMillis()}",
                name = name,
                cols = builderState.cols,
                rows = builderState.rows,
                tileDataCsv = csvData,
                lastModified = System.currentTimeMillis()
            )
            repository.saveCustomLevel(level)
        }
    }
}
