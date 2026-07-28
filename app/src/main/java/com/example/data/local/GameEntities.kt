package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: Int,
    val playerName: String = "Sun-Weaver",
    val currentHealth: Float = 100f,
    val maxHealth: Float = 100f,
    val currentLux: Float = 50f,
    val maxLux: Float = 50f,
    val currentRoomId: String = "ROOM_VERDANT_CANOPY_1",
    val playerX: Float = 120f,
    val playerY: Float = 300f,
    val unlockedSolarDash: Boolean = false,
    val unlockedWallCling: Boolean = false,
    val unlockedBeamPhase: Boolean = false,
    val unlockedStarSight: Boolean = false,
    val equippedRelics: String = "RELIC_ROSARY",
    val activatedMonoliths: String = "MONOLITH_CANOPY_1",
    val defeatedBosses: String = "",
    val solDust: Int = 0,
    val playTimeSeconds: Long = 0L,
    val lastSavedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val performanceProfile: String = "ULTRA_LOW_2012", // ULTRA_LOW_2012, BALANCED, SOLARPUNK_HD
    val targetFps: Int = 30, // 30, 60
    val maxParticleCount: Int = 40,
    val enableCrtShaderEffect: Boolean = false,
    val enableBloomEffect: Boolean = false,
    val touchControlsOpacity: Float = 0.8f,
    val displayScalingMode: String = "FIT_ASPECT_RATIO", // FIT_ASPECT_RATIO, FULL_SCREEN_STRETCH, INTEGER_PIXEL_PERFECT,
    val controlMode: String = "HYBRID", // BUTTONS, GESTURES, HYBRID
    val dpadOffsetX: Float = 0f,
    val dpadOffsetY: Float = 0f,
    val actionsOffsetX: Float = 0f,
    val actionsOffsetY: Float = 0f,
    val buttonScale: Float = 1.0f,
    val enableGestures: Boolean = true,
    val soundVolume: Float = 0.8f,
    val hapticFeedback: Boolean = true
)

@Entity(tableName = "custom_levels")
data class CustomLevelEntity(
    @PrimaryKey val levelId: String,
    val name: String,
    val cols: Int = 32,
    val rows: Int = 20,
    val tileDataCsv: String = "",
    val entityDataJson: String = "",
    val lastModified: Long = System.currentTimeMillis()
)

@Entity(tableName = "lore_relics")
data class LoreRelicEntity(
    @PrimaryKey val relicId: String,
    val title: String,
    val category: String, // RELIC, SCRIPTURE, SUN_ARTIFACT
    val description: String,
    val loreText: String,
    val iconName: String,
    val isDiscovered: Boolean = false,
    val statBonusDescription: String = ""
)
