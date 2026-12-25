package com.example

import com.example.engine.*
import com.example.game.OakGameEngine
import com.example.data.local.SaveSlotEntity
import org.junit.Assert.*
import org.junit.Test

class OakAuditTest {
    private val dt = 1f / 60f
    @Test fun groundedStableAndJumpReturns() {
        val map = OakTilemap(12, 8)
        for (c in 0 until map.cols) map.setTile(c, 6, OakTilemap.TILE_BRASS_WALL)
        val p = OakEntity(x = 100f, y = 172f)
        val physics = OakPhysics()
        repeat(120) { physics.updateEntityPhysics(p, map, dt); assertTrue(p.isGrounded) }
        assertEquals(172f, p.y, 0.01f)
        p.vy = -380f; p.isGrounded = false
        repeat(65) { physics.updateEntityPhysics(p, map, dt) }
        assertTrue(p.isGrounded)
        assertEquals(172f, p.y, 0.01f)
    }
    @Test fun wallStopsMovement() {
        val map = OakTilemap(12, 8)
        for (r in 0 until map.rows) map.setTile(5, r, OakTilemap.TILE_BRASS_WALL)
        val p = OakEntity(x = 130f, y = 100f)
        p.vx = 480f
        OakPhysics().updateEntityPhysics(p, map, 0.1f)
        assertTrue(p.hitbox.right <= 160.01f)
        assertTrue(p.isTouchingWallRight)
    }
    @Test fun removedInteractorCannotRepeat() {
        val map = OakTilemap(12, 8)
        map.setTile(2, 3, OakTilemap.TILE_LORE_CHEST, "SCRIPTURE_I")
        map.setTile(2, 3, OakTilemap.TILE_EMPTY)
        assertEquals("", map.getInteractId(2, 3))
        assertEquals("", map.getInteractId(-1, 3))
    }
    @Test fun movementStopsAndPortalAtWalkingHeight() {
        val game = OakGameEngine()
        game.loadRoom("ROOM_VERDANT_CANOPY_1", 940f, 524f)
        game.enemies.clear()
        game.update(dt)
        game.inputMove(1f)
        repeat(12) { game.update(dt) }
        assertEquals("ROOM_VERDANT_CANOPY_2", game.currentRoomId)
        game.inputMove(0f)
        repeat(30) { game.update(dt) }
        assertEquals(0f, game.player.vx, 0.01f)
    }
    @Test fun checkpointAndRelicsPersistAcrossRooms() {
        val game = OakGameEngine()
        game.loadRoom("ROOM_BRASS_CATACOMBS_1", 688f, 524f)
        game.enemies.clear()
        game.update(dt)
        assertTrue(game.player.unlockedBeamPhase)
        assertEquals(120f, game.player.maxHealth, 0.01f)
        val save = game.toSaveSlotEntity()
        game.loadSaveSlot(save)
        assertEquals("", game.tilemap.getInteractId(21, 16))
        assertEquals(120f, game.player.maxHealth, 0.01f)
        game.loadRoom("ROOM_PRISM_SANCTUM_1", 240f, 524f)
        game.enemies.clear()
        game.update(dt)
        game.loadRoom("ROOM_SOLAR_CORE_BOSS", 350f, 524f)
        game.isGameOver = true
        game.respawnAtLastMonolith()
        assertEquals("ROOM_PRISM_SANCTUM_1", game.currentRoomId)
        assertFalse(game.isGameOver)
        assertEquals(game.player.maxHealth, game.player.health, 0.01f)
    }
    @Test fun newSlotClearsPreviousDeathAndUnlocks() {
        val game = OakGameEngine()
        game.isGameOver = true
        game.player.unlockedSolarDash = true
        game.loadSaveSlot(SaveSlotEntity(slotId = 2))
        assertFalse(game.isGameOver)
        assertFalse(game.player.unlockedSolarDash)
        assertEquals(2, game.currentSlotId)
    }
}
