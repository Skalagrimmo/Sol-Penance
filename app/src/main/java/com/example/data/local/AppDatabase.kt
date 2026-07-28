package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [SaveSlotEntity::class, SettingsEntity::class, LoreRelicEntity::class, CustomLevelEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sol_penance_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val dao = getInstance(context).gameDao()
                            // Seed default settings
                            dao.saveSettings(SettingsEntity())
                            // Seed default initial save slot
                            dao.insertOrUpdateSaveSlot(
                                SaveSlotEntity(
                                    slotId = 1,
                                    playerName = "Sun-Weaver Mage",
                                    currentHealth = 100f,
                                    maxHealth = 100f,
                                    currentLux = 100f,
                                    maxLux = 100f
                                )
                            )
                            // Seed Lore Relics
                            dao.insertRelics(getInitialLoreRelics())
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        private fun getInitialLoreRelics(): List<LoreRelicEntity> {
            return listOf(
                LoreRelicEntity(
                    relicId = "RELIC_ROSARY",
                    title = "Rosary of Chlorophyll",
                    category = "SUN_ARTIFACT",
                    description = "A consecrated string of brass solar cells coiled around sacred ivy.",
                    loreText = "When the Great Sun Spire overgrew, the Sol-Weavers crafted beads from compressed photo-cells to store divine Lux.",
                    iconName = "ic_rosary",
                    isDiscovered = true,
                    statBonusDescription = "+10% Solar Energy Regeneration rate"
                ),
                LoreRelicEntity(
                    relicId = "RELIC_PRISM_CORE",
                    title = "Fractured Prism Key",
                    category = "RELIC",
                    description = "An ancient crystalline optical core pulsating with star-beam energy.",
                    loreText = "The Sol-Inquisitors sealed the Sanctum gates with refracted star frequencies. Only a Weaver with overcharged Lux can align the light.",
                    iconName = "ic_prism",
                    isDiscovered = false,
                    statBonusDescription = "Unlocks Prism Barrier Gates & Star Beam Spell"
                ),
                LoreRelicEntity(
                    relicId = "RELIC_SOLAR_EDGE",
                    title = "Blade of Sol-Verdure",
                    category = "SUN_ARTIFACT",
                    description = "A ceremonial brass hilt emitting a concentrated arc of hard-light golden plasma.",
                    loreText = "Neither steel nor iron could pierce the corrupted chlorophyll vines. Only the burning light of Sol-Penance cuts clean.",
                    iconName = "ic_blade",
                    isDiscovered = true,
                    statBonusDescription = "Increases Energy Blade combo damage & enables Parry Execution"
                ),
                LoreRelicEntity(
                    relicId = "SCRIPTURE_I",
                    title = "Canon of the Overgrowth",
                    category = "SCRIPTURE",
                    description = "Fragment 01 of the Sun-Weaver Epistles.",
                    loreText = "Let no shade touch the brass generators, for in darkness the spores feast upon our batteries. We pray for Sol's eternal zenith.",
                    iconName = "ic_scripture",
                    isDiscovered = false,
                    statBonusDescription = "+15 Max Health"
                )
            )
        }
    }
}
