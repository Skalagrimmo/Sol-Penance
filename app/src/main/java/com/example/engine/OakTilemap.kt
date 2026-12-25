package com.example.engine

data class TileInfo(
    val type: Int,
    val isSolid: Boolean = false,
    val isClimbable: Boolean = false,
    val isOneWay: Boolean = false,
    val isHazard: Boolean = false,
    val interactId: String = ""
)

enum class BiomeType {
    VERDANT_CANOPY,
    PRISM_SANCTUM,
    BRASS_CATACOMBS,
    SOLAR_CORE
}

class OakTilemap(
    val cols: Int,
    val rows: Int,
    val tileSize: Float = 32f,
    val biome: BiomeType = BiomeType.VERDANT_CANOPY
) {
    val tiles = IntArray(cols * rows)
    val interactables = HashMap<Int, String>() // index -> interactable ID (e.g., room connection, monolith ID)

    companion object {
        const val TILE_EMPTY = 0
        const val TILE_BRASS_WALL = 1
        const val TILE_OVERGROWN_VINE = 2
        const val TILE_ONE_WAY_LEDGE = 3
        const val TILE_SPIKE_HAZARD = 4
        const val TILE_MONOLITH_ALTAR = 5
        const val TILE_PRISM_DOOR = 6
        const val TILE_ENERGY_BARRIER = 7
        const val TILE_SUN_MIRROR = 8
        const val TILE_LORE_CHEST = 9
        const val TILE_ROOM_PORTAL = 10
    }

    fun getTile(c: Int, r: Int): Int {
        if (c < 0 || c >= cols || r < 0 || r >= rows) return TILE_BRASS_WALL
        return tiles[r * cols + c]
    }

    fun setTile(c: Int, r: Int, type: Int, interactId: String = "") {
        if (c in 0 until cols && r in 0 until rows) {
            val idx = r * cols + c
            tiles[idx] = type
            if (interactId.isNotEmpty()) {
                interactables[idx] = interactId
            } else interactables.remove(idx)
        }
    }

    fun isSolidTile(c: Int, r: Int): Boolean {
        val t = getTile(c, r)
        return t == TILE_BRASS_WALL || t == TILE_PRISM_DOOR || t == TILE_SPIKE_HAZARD
    }

    fun isClimbable(c: Int, r: Int): Boolean {
        return getTile(c, r) == TILE_OVERGROWN_VINE
    }

    fun isHazard(c: Int, r: Int): Boolean {
        return getTile(c, r) == TILE_SPIKE_HAZARD
    }

    fun isOneWay(c: Int, r: Int): Boolean {
        return getTile(c, r) == TILE_ONE_WAY_LEDGE
    }

    fun getInteractId(c: Int, r: Int): String {
        if (c !in 0 until cols || r !in 0 until rows) return ""
        return interactables[r * cols + c] ?: ""
    }

    /**
     * Raycast against solid tiles in the grid.
     * Returns distance or maxDistance if clear.
     */
    fun raycastSolid(startX: Float, startY: Float, dirX: Float, dirY: Float, maxDistance: Float): Float {
        var step = 4f
        var dist = 0f
        var curX = startX
        var curY = startY

        while (dist < maxDistance) {
            val advance = step.coerceAtMost(maxDistance - dist)
            curX += dirX * advance
            curY += dirY * advance
            dist += advance

            val col = (curX / tileSize).toInt()
            val row = (curY / tileSize).toInt()

            if (isSolidTile(col, row)) {
                return dist
            }
        }
        return maxDistance
    }
}
