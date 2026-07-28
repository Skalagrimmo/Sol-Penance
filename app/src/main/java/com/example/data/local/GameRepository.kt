package com.example.data.local

import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameDao) {

    fun getSaveSlotFlow(slotId: Int): Flow<SaveSlotEntity?> = dao.getSaveSlotFlow(slotId)

    suspend fun getSaveSlot(slotId: Int): SaveSlotEntity? = dao.getSaveSlot(slotId)

    fun getAllSaveSlots(): Flow<List<SaveSlotEntity>> = dao.getAllSaveSlots()

    suspend fun saveGame(slot: SaveSlotEntity) {
        dao.insertOrUpdateSaveSlot(slot.copy(lastSavedTimestamp = System.currentTimeMillis()))
    }

    suspend fun deleteSaveSlot(slotId: Int) = dao.deleteSaveSlot(slotId)

    fun getSettingsFlow(): Flow<SettingsEntity?> = dao.getSettingsFlow()

    suspend fun getSettings(): SettingsEntity = dao.getSettings() ?: SettingsEntity()

    suspend fun updateSettings(settings: SettingsEntity) = dao.saveSettings(settings)

    fun getAllRelics(): Flow<List<LoreRelicEntity>> = dao.getAllRelics()

    suspend fun unlockRelic(relicId: String) = dao.discoverRelic(relicId)

    fun getAllCustomLevels(): Flow<List<CustomLevelEntity>> = dao.getAllCustomLevels()

    suspend fun saveCustomLevel(level: CustomLevelEntity) = dao.saveCustomLevel(level)

    suspend fun deleteCustomLevel(levelId: String) = dao.deleteCustomLevel(levelId)
}
