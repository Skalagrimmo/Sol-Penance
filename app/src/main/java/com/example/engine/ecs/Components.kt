package com.example.engine.ecs

import com.example.engine.EntityType
import com.example.engine.OakRect
import com.example.engine.PlayerAnimState

sealed interface Component

data class TransformComponent(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var width: Float = 24f,
    var height: Float = 40f,
    var facingRight: Boolean = true
) : Component

data class PhysicsComponent(
    var isGrounded: Boolean = false,
    var isTouchingWallLeft: Boolean = false,
    var isTouchingWallRight: Boolean = false,
    var isWallSliding: Boolean = false,
    var isClimbingVine: Boolean = false,
    var isDashing: Boolean = false,
    val hitbox: OakRect = OakRect()
) : Component

data class HealthComponent(
    var health: Float = 100f,
    var maxHealth: Float = 100f,
    var invincibleTimer: Float = 0f,
    var staggerTimer: Float = 0f
) : Component {
    val isDead: Boolean get() = health <= 0f
}

data class LuxComponent(
    var lux: Float = 100f,
    var maxLux: Float = 100f,
    var heat: Float = 0f,
    var maxHeat: Float = 100f
) : Component

data class CombatComponent(
    var dashTimer: Float = 0f,
    var attackTimer: Float = 0f,
    var parryTimer: Float = 0f,
    var animState: PlayerAnimState = PlayerAnimState.IDLE,
    var animTime: Float = 0f
) : Component

data class AIComponent(
    var type: EntityType = EntityType.ENEMY_SENTRY,
    var customLabel: String = "",
    var bossPhase: Int = 1
) : Component
