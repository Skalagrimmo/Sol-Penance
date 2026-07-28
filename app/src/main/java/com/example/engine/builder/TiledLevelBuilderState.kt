package com.example.engine.builder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.engine.EntityType
import com.example.engine.OakEntity
import com.example.engine.OakTilemap

enum class BuilderTool {
    PENCIL,     // Draw individual tiles
    ERASER,     // Clear tile to empty
    RECT_FILL,  // Fill rectangle region
    INSPECT     // Inspect tile properties
}

sealed class PaletteItem {
    data class Tile(val tileType: Int, val name: String, val colorHex: Long) : PaletteItem()
    data class EntitySpawner(val entityType: EntityType, val name: String, val colorHex: Long) : PaletteItem()
    data object PlayerSpawn : PaletteItem()
}

data class PlacedEntityData(
    val entityType: EntityType,
    val tileX: Int,
    val tileY: Int
)

class TiledLevelBuilderState(
    var cols: Int = 36,
    var rows: Int = 22,
    val tileSize: Float = 32f
) {
    var levelName by mutableStateOf("Custom Spire Sector")
    val tilemap = OakTilemap(cols, rows, tileSize)
    
    var selectedTool by mutableStateOf(BuilderTool.PENCIL)
    var selectedPaletteItem by mutableStateOf<PaletteItem>(PaletteItem.Tile(OakTilemap.TILE_BRASS_WALL, "Brass Wall", 0xFFB8860B))
    var showGridLines by mutableStateOf(true)

    var playerSpawnTileX by mutableStateOf(3)
    var playerSpawnTileY by mutableStateOf(16)

    val placedEntities = mutableStateListOf<PlacedEntityData>()

    // Canvas pan
    var panX by mutableStateOf(0f)
    var panY by mutableStateOf(0f)
    var zoomScale by mutableStateOf(1f)

    // Rect Fill Selection State
    var fillStartCol by mutableStateOf<Int?>(null)
    var fillStartRow by mutableStateOf<Int?>(null)

    val paletteList = listOf(
        PaletteItem.Tile(OakTilemap.TILE_BRASS_WALL, "Brass Wall", 0xFFB8860B),
        PaletteItem.Tile(OakTilemap.TILE_OVERGROWN_VINE, "Flora Vine", 0xFF10B981),
        PaletteItem.Tile(OakTilemap.TILE_ONE_WAY_LEDGE, "Jump Ledge", 0xFFD97706),
        PaletteItem.Tile(OakTilemap.TILE_SPIKE_HAZARD, "Spike Trap", 0xFFFF5722),
        PaletteItem.Tile(OakTilemap.TILE_ENERGY_BARRIER, "Laser Gate", 0xFF00E5FF),
        PaletteItem.Tile(OakTilemap.TILE_PRISM_DOOR, "Prism Door", 0xFF8B5CF6),
        PaletteItem.Tile(OakTilemap.TILE_SUN_MIRROR, "Sun Mirror", 0xFFFFD700),
        PaletteItem.Tile(OakTilemap.TILE_MONOLITH_ALTAR, "Save Altar", 0xFF34D399),
        PaletteItem.Tile(OakTilemap.TILE_LORE_CHEST, "Relic Chest", 0xFFF59E0B),
        PaletteItem.Tile(OakTilemap.TILE_ROOM_PORTAL, "Portal Gate", 0xFF06B6D4),
        PaletteItem.Tile(OakTilemap.TILE_EMPTY, "Eraser", 0xFF374151),
        PaletteItem.PlayerSpawn,
        PaletteItem.EntitySpawner(EntityType.ENEMY_SENTRY, "Sun Sentry", 0xFFEF4444),
        PaletteItem.EntitySpawner(EntityType.ENEMY_CRAWLER, "Flora Crawler", 0xFF059669),
        PaletteItem.EntitySpawner(EntityType.ENEMY_SHIELD_KNIGHT, "Shield Knight", 0xFF78350F),
        PaletteItem.EntitySpawner(EntityType.ENEMY_SPORE, "Spore Cloud", 0xFF10B981),
        PaletteItem.EntitySpawner(EntityType.BOSS_AETHELGARD, "Boss Aethelgard", 0xFF991B1B)
    )

    init {
        // Initialize basic room floor and border defaults
        buildDefaultBorder()
    }

    fun buildDefaultBorder() {
        for (c in 0 until cols) {
            tilemap.setTile(c, 0, OakTilemap.TILE_BRASS_WALL)
            tilemap.setTile(c, rows - 1, OakTilemap.TILE_BRASS_WALL)
        }
        for (r in 0 until rows) {
            tilemap.setTile(0, r, OakTilemap.TILE_BRASS_WALL)
            tilemap.setTile(cols - 1, r, OakTilemap.TILE_BRASS_WALL)
        }
        for (c in 1 until cols - 1) {
            tilemap.setTile(c, rows - 2, OakTilemap.TILE_BRASS_WALL)
            tilemap.setTile(c, rows - 3, OakTilemap.TILE_BRASS_WALL)
        }
    }

    fun handleTileTap(col: Int, row: Int) {
        if (col !in 0 until cols || row !in 0 until rows) return

        when (selectedTool) {
            BuilderTool.ERASER -> {
                tilemap.setTile(col, row, OakTilemap.TILE_EMPTY)
                placedEntities.removeAll { it.tileX == col && it.tileY == row }
            }
            BuilderTool.PENCIL -> {
                when (val item = selectedPaletteItem) {
                    is PaletteItem.Tile -> {
                        tilemap.setTile(col, row, item.tileType)
                    }
                    is PaletteItem.PlayerSpawn -> {
                        playerSpawnTileX = col
                        playerSpawnTileY = row
                    }
                    is PaletteItem.EntitySpawner -> {
                        placedEntities.removeAll { it.tileX == col && it.tileY == row }
                        placedEntities.add(PlacedEntityData(item.entityType, col, row))
                    }
                }
            }
            BuilderTool.RECT_FILL -> {
                if (fillStartCol == null || fillStartRow == null) {
                    fillStartCol = col
                    fillStartRow = row
                } else {
                    val startC = minOf(fillStartCol!!, col)
                    val endC = maxOf(fillStartCol!!, col)
                    val startR = minOf(fillStartRow!!, row)
                    val endR = maxOf(fillStartRow!!, row)

                    val tileToFill = (selectedPaletteItem as? PaletteItem.Tile)?.tileType ?: OakTilemap.TILE_BRASS_WALL

                    for (r in startR..endR) {
                        for (c in startC..endC) {
                            tilemap.setTile(c, r, tileToFill)
                        }
                    }
                    fillStartCol = null
                    fillStartRow = null
                }
            }
            BuilderTool.INSPECT -> {
                // Inspection mode
            }
        }
    }

    fun clearAll() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                tilemap.setTile(c, r, OakTilemap.TILE_EMPTY)
            }
        }
        placedEntities.clear()
        buildDefaultBorder()
    }

    fun exportToCsvString(): String {
        val sb = StringBuilder()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                sb.append(tilemap.getTile(c, r))
                if (c < cols - 1) sb.append(",")
            }
            if (r < rows - 1) sb.append("\n")
        }
        return sb.toString()
    }

    fun importFromCsvString(csv: String) {
        val lines = csv.trim().split("\n")
        val rCount = lines.size
        if (rCount == 0) return
        val cCount = lines[0].split(",").size

        for (r in 0 until minOf(rows, rCount)) {
            val tokens = lines[r].split(",")
            for (c in 0 until minOf(cols, tokens.size)) {
                val t = tokens[c].trim().toIntOrNull() ?: 0
                tilemap.setTile(c, r, t)
            }
        }
    }

    fun buildEntitiesList(): List<OakEntity> {
        val list = mutableListOf<OakEntity>()
        var idx = 1
        for (pe in placedEntities) {
            val worldX = pe.tileX * tileSize + tileSize / 2f
            val worldY = pe.tileY * tileSize + tileSize / 2f

            when (pe.entityType) {
                EntityType.ENEMY_SENTRY -> list.add(OakEntity(id = "custom_sentry_${idx++}", type = EntityType.ENEMY_SENTRY, x = worldX, y = worldY, health = 50f))
                EntityType.ENEMY_CRAWLER -> list.add(OakEntity(id = "custom_crawler_${idx++}", type = EntityType.ENEMY_CRAWLER, x = worldX, y = worldY, health = 40f))
                EntityType.ENEMY_SHIELD_KNIGHT -> list.add(OakEntity(id = "custom_knight_${idx++}", type = EntityType.ENEMY_SHIELD_KNIGHT, x = worldX, y = worldY, health = 120f))
                EntityType.ENEMY_SPORE -> list.add(OakEntity(id = "custom_spore_${idx++}", type = EntityType.ENEMY_SPORE, x = worldX, y = worldY, health = 30f))
                EntityType.BOSS_AETHELGARD -> list.add(
                    OakEntity(
                        id = "custom_boss_${idx++}",
                        type = EntityType.BOSS_AETHELGARD,
                        x = worldX,
                        y = worldY,
                        width = 48f,
                        height = 72f,
                        health = 400f,
                        maxHealth = 400f,
                        customLabel = "AETHELGARD (CUSTOM)"
                    )
                )
                else -> {}
            }
        }
        return list
    }
}
