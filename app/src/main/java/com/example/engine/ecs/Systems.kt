package com.example.engine.ecs

import com.example.engine.OakPhysics
import com.example.engine.OakTilemap

class PhysicsSystem(
    private val world: EcsWorld,
    private val physicsEngine: OakPhysics
) {
    fun update(tilemap: OakTilemap, dt: Float) {
        val entities = world.queryTwo<TransformComponent, PhysicsComponent>()
        for (entityId in entities) {
            val transform = world.getComponent<TransformComponent>(entityId) ?: continue
            val phys = world.getComponent<PhysicsComponent>(entityId) ?: continue

            // Sync Hitbox
            phys.hitbox.set(
                transform.x - transform.width / 2f,
                transform.y - transform.height / 2f,
                transform.width,
                transform.height
            )

            // Update Gravity & Collisions
            if (!phys.isGrounded && !phys.isDashing) {
                transform.vy += 980f * dt
                if (transform.vy > 650f) transform.vy = 650f
            }

            val nextX = transform.x + transform.vx * dt
            val nextY = transform.y + transform.vy * dt

            // Tilemap collision
            val halfW = transform.width / 2f
            val halfH = transform.height / 2f

            val leftCol = ((nextX - halfW) / tilemap.tileSize).toInt()
            val rightCol = ((nextX + halfW) / tilemap.tileSize).toInt()
            val topRow = ((nextY - halfH) / tilemap.tileSize).toInt()
            val bottomRow = ((nextY + halfH) / tilemap.tileSize).toInt()

            phys.isGrounded = tilemap.isSolidTile(leftCol, bottomRow + 1) || tilemap.isSolidTile(rightCol, bottomRow + 1)
            
            transform.x = nextX
            transform.y = nextY
        }
    }
}

class CombatSystem(private val world: EcsWorld) {
    fun update(dt: Float) {
        val combatEntities = world.query<CombatComponent>()
        for (entityId in combatEntities) {
            val combat = world.getComponent<CombatComponent>(entityId) ?: continue
            if (combat.dashTimer > 0f) combat.dashTimer -= dt
            if (combat.attackTimer > 0f) combat.attackTimer -= dt
            if (combat.parryTimer > 0f) combat.parryTimer -= dt
            combat.animTime += dt
        }

        val healthEntities = world.query<HealthComponent>()
        for (entityId in healthEntities) {
            val health = world.getComponent<HealthComponent>(entityId) ?: continue
            if (health.invincibleTimer > 0f) health.invincibleTimer -= dt
            if (health.staggerTimer > 0f) health.staggerTimer -= dt
        }
    }
}
