package com.example.engine

import kotlin.math.floor
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

class OakPhysics {
    companion object {
        const val GRAVITY = 850f
        const val MAX_FALL_SPEED = 600f
        const val WALL_SLIDE_SPEED = 80f
    }

    fun updateEntityPhysics(entity: OakEntity, tilemap: OakTilemap, dt: Float) {
        if (!entity.usePhysics || dt <= 0f || !dt.isFinite()) return
        val ts = tilemap.tileSize
        val eps = 0.01f
        fun grid(value: Float) = floor(value / ts).toInt()
        fun solid(c: Int, r: Int) = tilemap.isSolidTile(c, r)
        entity.updateHitbox()
        if (!entity.isDashing) {
            val gravScale = if (entity.isWallSliding) 0.2f else 1f
            entity.vy = (entity.vy + GRAVITY * gravScale * dt).coerceAtMost(MAX_FALL_SPEED)
        }
        entity.isTouchingWallLeft = false
        entity.isTouchingWallRight = false
        entity.isGrounded = false
        val steps = ceil(max(abs(entity.vx), abs(entity.vy)) * dt / (ts * 0.25f)).toInt().coerceAtLeast(1)
        val subDt = dt / steps
        repeat(steps) {
            val dx = entity.vx * subDt
            if (dx != 0f) {
                entity.x += dx
                entity.updateHitbox()
                val edge = if (dx > 0f) grid(entity.hitbox.right - eps) else grid(entity.hitbox.left + eps)
                for (r in grid(entity.hitbox.top + eps)..grid(entity.hitbox.bottom - eps)) {
                    if (solid(edge, r)) {
                        entity.x = if (dx > 0f) edge * ts - entity.width / 2f - entity.hitboxOffsetX
                            else (edge + 1) * ts + entity.width / 2f - entity.hitboxOffsetX
                        entity.vx = 0f
                        entity.isTouchingWallRight = dx > 0f
                        entity.isTouchingWallLeft = dx < 0f
                        entity.updateHitbox()
                        break
                    }
                }
            }
            val dy = entity.vy * subDt
            if (dy != 0f) {
                val prevBottom = entity.hitbox.bottom
                entity.y += dy
                entity.updateHitbox()
                val edge = if (dy > 0f) grid(entity.hitbox.bottom) else grid(entity.hitbox.top + eps)
                for (c in grid(entity.hitbox.left + eps)..grid(entity.hitbox.right - eps)) {
                    if (solid(c, edge) || (dy > 0f && tilemap.isOneWay(c, edge) && prevBottom <= edge * ts + eps)) {
                        entity.y = if (dy > 0f) edge * ts - entity.height / 2f - entity.hitboxOffsetY
                            else (edge + 1) * ts + entity.height / 2f - entity.hitboxOffsetY
                        entity.vy = 0f
                        entity.isGrounded = dy > 0f
                        entity.updateHitbox()
                        break
                    }
                }
            }
        }
        if (entity.vy >= 0f && !entity.isGrounded) {
            val row = grid(entity.hitbox.bottom + eps)
            if (abs(entity.hitbox.bottom - row * ts) <= eps) {
                for (c in grid(entity.hitbox.left + eps)..grid(entity.hitbox.right - eps)) {
                    if (solid(c, row) || tilemap.isOneWay(c, row)) { entity.isGrounded = true; break }
                }
            }
        }
        for (r in grid(entity.hitbox.top + eps)..grid(entity.hitbox.bottom - eps)) {
            if (solid(grid(entity.hitbox.left - eps), r)) entity.isTouchingWallLeft = true
            if (solid(grid(entity.hitbox.right + eps), r)) entity.isTouchingWallRight = true
        }
        entity.isClimbingVine = tilemap.isClimbable(grid(entity.x), grid(entity.y))
        entity.isWallSliding = (entity.isTouchingWallLeft || entity.isTouchingWallRight || entity.isClimbingVine) &&
            !entity.isGrounded && entity.vy > 0f && (entity.unlockedWallCling || entity.isClimbingVine)
        if (entity.isWallSliding) entity.vy = entity.vy.coerceAtMost(WALL_SLIDE_SPEED)
    }
}
