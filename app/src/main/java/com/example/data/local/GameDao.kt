package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM save_slots WHERE slotId = :slotId")
    fun getSaveSlotFlow(slotId: Int): Flow<SaveSlotEntity?>

    @Query("SELECT * FROM save_slots WHERE slotId = :slotId")
    suspend fun getSaveSlot(slotId: Int): SaveSlotEntity?

    @Query("SELECT * FROM save_slots ORDER BY slotId ASC")
    fun getAllSaveSlots(): Flow<List<SaveSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSaveSlot(slot: SaveSlotEntity)

    @Query("DELETE FROM save_slots WHERE slotId = :slotId")
    suspend fun deleteSaveSlot(slotId: Int)

    // Settings
    @Query("SELECT * FROM game_settings WHERE id = 1")
    fun getSettingsFlow(): Flow<SettingsEntity?>

    @Query("SELECT * FROM game_settings WHERE id = 1")
    suspend fun getSettings(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: SettingsEntity)

    // Relics
    @Query("SELECT * FROM lore_relics")
    fun getAllRelics(): Flow<List<LoreRelicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelics(relics: List<LoreRelicEntity>)

    @Query("UPDATE lore_relics SET isDiscovered = 1 WHERE relicId = :relicId")
    suspend fun discoverRelic(relicId: String)

    // Custom Levels
    @Query("SELECT * FROM custom_levels ORDER BY lastModified DESC")
    fun getAllCustomLevels(): Flow<List<CustomLevelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCustomLevel(level: CustomLevelEntity)

    @Query("DELETE FROM custom_levels WHERE levelId = :levelId")
    suspend fun deleteCustomLevel(levelId: String)
}
