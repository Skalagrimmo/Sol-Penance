package com.example.engine

import kotlin.math.abs

class OakPhysics {
    companion object {
        const val GRAVITY = 850f
        const val MAX_FALL_SPEED = 600f
        const val WALL_SLIDE_SPEED = 80f
    }

    /**
     * Resolves entity collision against tilemap.
     * Updates position and flags (isGrounded, isTouchingWall, isClimbingVine).
     */
    fun updateEntityPhysics(
        entity: OakEntity,
        tilemap: OakTilemap,
        dt: Float
    ) {
        if (!entity.usePhysics) return

        // Apply Gravity
        if (!entity.isGrounded && !entity.isDashing) {
            val gravScale = if (entity.isWallSliding) 0.2f else 1.0f
            entity.vy += GRAVITY * gravScale * dt
            if (entity.vy > MAX_FALL_SPEED) entity.vy = MAX_FALL_SPEED
        }

        // Horizontal Movement & Collision
        val moveX = entity.vx * dt
        entity.x += moveX
        entity.updateHitbox()

        entity.isTouchingWallLeft = false
        entity.isTouchingWallRight = false

        // Check horizontal tiles
        val startCol = ((entity.hitbox.left) / tilemap.tileSize).toInt()
        val endCol = ((entity.hitbox.right) / tilemap.tileSize).toInt()
        val startRow = ((entity.hitbox.top) / tilemap.tileSize).toInt()
        val endRow = ((entity.hitbox.bottom) / tilemap.tileSize).toInt()

        for (r in startRow..endRow) {
            for (c in startCol..endCol) {
                if (tilemap.isSolidTile(c, r)) {
                    val tileBox = OakRect(
                        c * tilemap.tileSize,
                        r * tilemap.tileSize,
                        (c + 1) * tilemap.tileSize,
                        (r + 1) * tilemap.tileSize
                    )
                    if (entity.hitbox.intersects(tileBox)) {
                        if (moveX > 0) {
                            entity.x = tileBox.left - entity.width / 2f - entity.hitboxOffsetX
                            entity.vx = 0f
                            entity.isTouchingWallRight = true
                        } else if (moveX < 0) {
                            entity.x = tileBox.right + entity.width / 2f - entity.hitboxOffsetX
                            entity.vx = 0f
                            entity.isTouchingWallLeft = true
                        }
                        entity.updateHitbox()
                    }
                }
            }
        }

        // Vertical Movement & Collision
        val moveY = entity.vy * dt
        entity.y += moveY
        entity.updateHitbox()

        val prevGrounded = entity.isGrounded
        entity.isGrounded = false

        val vStartCol = ((entity.hitbox.left) / tilemap.tileSize).toInt()
        val vEndCol = ((entity.hitbox.right) / tilemap.tileSize).toInt()
        val vStartRow = ((entity.hitbox.top) / tilemap.tileSize).toInt()
        val vEndRow = ((entity.hitbox.bottom) / tilemap.tileSize).toInt()

        for (r in vStartRow..vEndRow) {
            for (c in vStartCol..vEndCol) {
                val tileBox = OakRect(
                    c * tilemap.tileSize,
                    r * tilemap.tileSize,
                    (c + 1) * tilemap.tileSize,
                    (r + 1) * tilemap.tileSize
                )

                if (tilemap.isSolidTile(c, r)) {
                    if (entity.hitbox.intersects(tileBox)) {
                        if (moveY > 0) {
                            entity.y = tileBox.top - entity.height / 2f - entity.hitboxOffsetY
                            entity.vy = 0f
                            entity.isGrounded = true
                        } else if (moveY < 0) {
                            entity.y = tileBox.bottom + entity.height / 2f - entity.hitboxOffsetY
                            entity.vy = 0f
                        }
                        entity.updateHitbox()
                    }
                } else if (tilemap.isOneWay(c, r) && moveY > 0) {
                    // Check top edge collision for one-way platform
                    val prevBottom = entity.y - moveY + entity.height / 2f
                    val platformTop = tileBox.top
                    if (prevBottom <= platformTop + 4f && entity.hitbox.bottom >= platformTop) {
                        entity.y = platformTop - entity.height / 2f - entity.hitboxOffsetY
                        entity.vy = 0f
                        entity.isGrounded = true
                        entity.updateHitbox()
                    }
                }
            }
        }

        // Check Vine Climbable
        val centerCol = (entity.x / tilemap.tileSize).toInt()
        val centerRow = (entity.y / tilemap.tileSize).toInt()
        entity.isClimbingVine = tilemap.isClimbable(centerCol, centerRow)

        // Wall Slide
        entity.isWallSliding = (entity.isTouchingWallLeft || entity.isTouchingWallRight) &&
                !entity.isGrounded && entity.vy > 0 && (entity.unlockedWallCling || entity.isClimbingVine)

        if (entity.isWallSliding && entity.vy > WALL_SLIDE_SPEED) {
            entity.vy = WALL_SLIDE_SPEED
        }
    }
}
