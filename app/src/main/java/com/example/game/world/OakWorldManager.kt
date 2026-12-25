package com.example.game.world

import com.example.engine.*

data class RoomPortal(
    val tileX: Int,
    val tileY: Int,
    val targetRoomId: String,
    val spawnX: Float,
    val spawnY: Float,
    val label: String
)

data class RoomData(
    val roomId: String,
    val name: String,
    val biome: BiomeType,
    val widthCols: Int,
    val heightRows: Int,
    val portals: List<RoomPortal>,
    val initialMonolithX: Float? = null,
    val initialMonolithY: Float? = null,
    val relicChestId: String? = null,
    val chestX: Float? = null,
    val chestY: Float? = null,
    val abilityUnlock: String? = null // SOLAR_DASH, WALL_CLING, BEAM_PHASE, STAR_SIGHT
)

class OakWorldManager {

    val rooms = HashMap<String, RoomData>()

    init {
        initWorldData()
    }

    private fun initWorldData() {
        rooms["ROOM_VERDANT_CANOPY_1"] = RoomData(
            roomId = "ROOM_VERDANT_CANOPY_1",
            name = "Verdant Canopy - Spire Threshold",
            biome = BiomeType.VERDANT_CANOPY,
            widthCols = 32,
            heightRows = 20,
            portals = listOf(
                RoomPortal(30, 16, "ROOM_VERDANT_CANOPY_2", 144f, 500f, "To Vine Shaft")
            ),
            initialMonolithX = 200f,
            initialMonolithY = 480f,
            relicChestId = "RELIC_ROSARY",
            chestX = 400f,
            chestY = 480f,
            abilityUnlock = "SOLAR_DASH"
        )

        rooms["ROOM_VERDANT_CANOPY_2"] = RoomData(
            roomId = "ROOM_VERDANT_CANOPY_2",
            name = "Verdant Canopy - Vine Shaft",
            biome = BiomeType.VERDANT_CANOPY,
            widthCols = 25,
            heightRows = 30,
            portals = listOf(
                RoomPortal(2, 16, "ROOM_VERDANT_CANOPY_1", 900f, 480f, "To Spire Threshold"),
                RoomPortal(22, 5, "ROOM_PRISM_SANCTUM_1", 144f, 500f, "To Prism Sanctum")
            ),
            relicChestId = "RELIC_VINE_SIGIL",
            chestX = 245f,
            chestY = 500f,
            abilityUnlock = "WALL_CLING"
        )

        rooms["ROOM_PRISM_SANCTUM_1"] = RoomData(
            roomId = "ROOM_PRISM_SANCTUM_1",
            name = "The Prism Sanctum - Optical Gallery",
            biome = BiomeType.PRISM_SANCTUM,
            widthCols = 35,
            heightRows = 20,
            portals = listOf(
                RoomPortal(2, 16, "ROOM_VERDANT_CANOPY_2", 650f, 160f, "To Vine Shaft"),
                RoomPortal(33, 16, "ROOM_BRASS_CATACOMBS_1", 144f, 500f, "To Catacombs")
            ),
            initialMonolithX = 250f,
            initialMonolithY = 480f,
            relicChestId = "RELIC_PRISM_CORE",
            chestX = 600f,
            chestY = 480f,
            abilityUnlock = "STAR_SIGHT"
        )

        rooms["ROOM_BRASS_CATACOMBS_1"] = RoomData(
            roomId = "ROOM_BRASS_CATACOMBS_1",
            name = "Brass Catacombs - Sol Battery Vault",
            biome = BiomeType.BRASS_CATACOMBS,
            widthCols = 40,
            heightRows = 22,
            portals = listOf(
                RoomPortal(2, 16, "ROOM_PRISM_SANCTUM_1", 950f, 480f, "To Prism Gallery"),
                RoomPortal(38, 16, "ROOM_SOLAR_CORE_BOSS", 120f, 500f, "To Solar Core")
            ),
            initialMonolithX = 220f,
            initialMonolithY = 480f,
            relicChestId = "SCRIPTURE_I",
            chestX = 700f,
            chestY = 480f,
            abilityUnlock = "BEAM_PHASE"
        )

        rooms["ROOM_SOLAR_CORE_BOSS"] = RoomData(
            roomId = "ROOM_SOLAR_CORE_BOSS",
            name = "The Solar Core - Altar of Inquisitor Aethelgard",
            biome = BiomeType.SOLAR_CORE,
            widthCols = 36,
            heightRows = 22,
            portals = listOf(
                RoomPortal(2, 16, "ROOM_BRASS_CATACOMBS_1", 1144f, 500f, "To Battery Vault")
            ),
            initialMonolithX = 150f,
            initialMonolithY = 500f
        )
    }

    fun buildTilemapForRoom(roomId: String): OakTilemap {
        val data = rooms[roomId] ?: rooms["ROOM_VERDANT_CANOPY_1"]!!
        val map = OakTilemap(data.widthCols, data.heightRows, tileSize = 32f, biome = data.biome)

        // Fill border with solid brass walls
        for (c in 0 until map.cols) {
            map.setTile(c, 0, OakTilemap.TILE_BRASS_WALL)
            map.setTile(c, map.rows - 1, OakTilemap.TILE_BRASS_WALL)
        }
        for (r in 0 until map.rows) {
            map.setTile(0, r, OakTilemap.TILE_BRASS_WALL)
            map.setTile(map.cols - 1, r, OakTilemap.TILE_BRASS_WALL)
        }

        // Floor ground level at row 17
        val floorRow = 17
        for (c in 1 until map.cols - 1) {
            map.setTile(c, floorRow, OakTilemap.TILE_BRASS_WALL)
            map.setTile(c, floorRow + 1, OakTilemap.TILE_BRASS_WALL)
            map.setTile(c, floorRow + 2, OakTilemap.TILE_BRASS_WALL)
        }

        // Add biome-specific platforms, hazards, and vine climb walls
        when (data.biome) {
            BiomeType.VERDANT_CANOPY -> {
                // Platforms
                for (c in 8..14) map.setTile(c, 13, OakTilemap.TILE_ONE_WAY_LEDGE)
                for (c in 18..24) map.setTile(c, 9, OakTilemap.TILE_ONE_WAY_LEDGE)
                // Overgrown Vines on vertical walls
                for (r in 5..14) {
                    map.setTile(16, r, OakTilemap.TILE_OVERGROWN_VINE)
                    map.setTile(26, r, OakTilemap.TILE_OVERGROWN_VINE)
                }
                // Spikes hazard pit in middle
                if (roomId == "ROOM_VERDANT_CANOPY_2") {
                    for (c in 6..11) map.setTile(c, 15, OakTilemap.TILE_ONE_WAY_LEDGE)
                    for (c in 9..14) map.setTile(c, 13, OakTilemap.TILE_ONE_WAY_LEDGE)
                    for (c in 12..17) map.setTile(c, 11, OakTilemap.TILE_ONE_WAY_LEDGE)
                    for (c in 15..20) map.setTile(c, 9, OakTilemap.TILE_ONE_WAY_LEDGE)
                    for (c in 18..23) map.setTile(c, 7, OakTilemap.TILE_ONE_WAY_LEDGE)
                    for (c in 20..23) map.setTile(c, 6, OakTilemap.TILE_ONE_WAY_LEDGE)
                    for (c in 10..15) map.setTile(c, floorRow, OakTilemap.TILE_SPIKE_HAZARD)
                }
            }
            BiomeType.PRISM_SANCTUM -> {
                // Crystal platforms & Laser barriers
                for (c in 6..12) map.setTile(c, 12, OakTilemap.TILE_BRASS_WALL)
                for (c in 18..26) map.setTile(c, 12, OakTilemap.TILE_BRASS_WALL)
                map.setTile(15, 12, OakTilemap.TILE_SUN_MIRROR)
                map.setTile(15, 13, OakTilemap.TILE_ENERGY_BARRIER)
                map.setTile(15, 14, OakTilemap.TILE_ENERGY_BARRIER)
                map.setTile(15, 15, OakTilemap.TILE_ENERGY_BARRIER)
                map.setTile(15, 16, OakTilemap.TILE_ENERGY_BARRIER)
            }
            BiomeType.BRASS_CATACOMBS -> {
                // Broken platforms & spike pits
                for (c in 6..10) map.setTile(c, 13, OakTilemap.TILE_BRASS_WALL)
                for (c in 14..18) map.setTile(c, 11, OakTilemap.TILE_BRASS_WALL)
                for (c in 22..28) map.setTile(c, 14, OakTilemap.TILE_BRASS_WALL)
                for (c in 11..13) map.setTile(c, floorRow, OakTilemap.TILE_SPIKE_HAZARD)
                for (c in 19..21) map.setTile(c, floorRow, OakTilemap.TILE_SPIKE_HAZARD)
                map.setTile(30, 15, OakTilemap.TILE_PRISM_DOOR)
                map.setTile(30, 16, OakTilemap.TILE_PRISM_DOOR)
            }
            BiomeType.SOLAR_CORE -> {
                // Grand Cathedral Arena
                for (c in 6..12) map.setTile(c, 13, OakTilemap.TILE_ONE_WAY_LEDGE)
                for (c in 24..30) map.setTile(c, 13, OakTilemap.TILE_ONE_WAY_LEDGE)
                map.setTile(18, 10, OakTilemap.TILE_SUN_MIRROR)
            }
        }

        // Add Portals
        for (portal in data.portals) {
            map.setTile(portal.tileX, portal.tileY, OakTilemap.TILE_ROOM_PORTAL, interactId = portal.targetRoomId)
        }

        // Add Monolith Save Altar if defined
        data.initialMonolithX?.let { mx ->
            val col = (mx / map.tileSize).toInt()
            map.setTile(col, floorRow - 1, OakTilemap.TILE_MONOLITH_ALTAR, interactId = "MONOLITH_${roomId}")
        }

        // Add Relic Chest if defined
        data.chestX?.let { cx ->
            val col = (cx / map.tileSize).toInt()
            map.setTile(col, floorRow - 1, OakTilemap.TILE_LORE_CHEST, interactId = data.relicChestId ?: "RELIC")
        }

        return map
    }

    fun spawnEntitiesForRoom(roomId: String): List<OakEntity> {
        val list = mutableListOf<OakEntity>()

        when (roomId) {
            "ROOM_VERDANT_CANOPY_1" -> {
                list.add(OakEntity(id = "sentry_1", type = EntityType.ENEMY_SENTRY, x = 450f, y = 480f, health = 40f))
                list.add(OakEntity(id = "crawler_1", type = EntityType.ENEMY_CRAWLER, x = 650f, y = 480f, health = 30f))
            }
            "ROOM_VERDANT_CANOPY_2" -> {
                list.add(OakEntity(id = "sentry_2", type = EntityType.ENEMY_SENTRY, x = 300f, y = 480f, health = 50f))
                list.add(OakEntity(id = "spore_1", type = EntityType.ENEMY_SPORE, x = 400f, y = 300f, health = 20f))
                list.add(OakEntity(id = "knight_1", type = EntityType.ENEMY_SHIELD_KNIGHT, x = 550f, y = 480f, health = 90f))
            }
            "ROOM_PRISM_SANCTUM_1" -> {
                list.add(OakEntity(id = "sentry_prism1", type = EntityType.ENEMY_SENTRY, x = 280f, y = 350f, health = 60f))
                list.add(OakEntity(id = "sentry_prism2", type = EntityType.ENEMY_SENTRY, x = 700f, y = 350f, health = 60f))
                list.add(OakEntity(id = "knight_prism", type = EntityType.ENEMY_SHIELD_KNIGHT, x = 850f, y = 480f, health = 120f))
            }
            "ROOM_BRASS_CATACOMBS_1" -> {
                list.add(OakEntity(id = "spore_cat1", type = EntityType.ENEMY_SPORE, x = 300f, y = 300f, health = 30f))
                list.add(OakEntity(id = "spore_cat2", type = EntityType.ENEMY_SPORE, x = 500f, y = 250f, health = 30f))
                list.add(OakEntity(id = "knight_cat1", type = EntityType.ENEMY_SHIELD_KNIGHT, x = 650f, y = 480f, health = 140f))
                list.add(OakEntity(id = "sentry_cat1", type = EntityType.ENEMY_SENTRY, x = 900f, y = 400f, health = 70f))
            }
            "ROOM_SOLAR_CORE_BOSS" -> {
                // Main Boss: Inquisitor Aethelgard!
                list.add(
                    OakEntity(
                        id = "BOSS_AETHELGARD",
                        type = EntityType.BOSS_AETHELGARD,
                        x = 750f,
                        y = 480f,
                        width = 48f,
                        height = 72f,
                        health = 450f,
                        maxHealth = 450f,
                        customLabel = "AETHELGARD, THE CORRUPTED SOL-INQUISITOR"
                    )
                )
            }
        }
        return list
    }
}
