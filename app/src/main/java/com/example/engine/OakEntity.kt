package com.example.engine

import com.example.engine.ecs.*

enum class EntityType {
    PLAYER,
    ENEMY_SENTRY,
    ENEMY_CRAWLER,
    ENEMY_SHIELD_KNIGHT,
    ENEMY_SPORE,
    BOSS_AETHELGARD,
    PROJECTILE_BEAM,
    PROJECTILE_STAR,
    PROJECTILE_ENEMY,
    INTERACTIVE_MONOLITH,
    INTERACTIVE_CHEST,
    INTERACTIVE_PORTAL
}

enum class PlayerAnimState {
    IDLE,
    RUN,
    JUMP,
    FALL,
    WALL_SLIDE,
    DASH,
    MELEE_COMBO_1,
    MELEE_COMBO_2,
    MELEE_COMBO_3,
    HEAVY_THRUST,
    PARRY_ACTIVE,
    PARRY_EXECUTE,
    CAST_BEAM,
    CAST_STAR_BURST,
    CAST_SOL_NOVA,
    STAGGER,
    DEAD
}

class OakEntity(
    var id: String = "",
    var type: EntityType = EntityType.PLAYER,
    var x: Float = 0f,
    var y: Float = 0f,
    var width: Float = 24f,
    var height: Float = 40f,
    var health: Float = 100f,
    var maxHealth: Float = 100f,
    var customLabel: String = ""
) {
    var vx: Float = 0f
    var vy: Float = 0f

    var active: Boolean = true
    var usePhysics: Boolean = true

    var isGrounded: Boolean = false
    var isTouchingWallLeft: Boolean = false
    var isTouchingWallRight: Boolean = false
    var isWallSliding: Boolean = false
    var isClimbingVine: Boolean = false
    var isDashing: Boolean = false
    var facingRight: Boolean = true

    // Stats
    var lux: Float = 100f
    var maxLux: Float = 100f
    var heat: Float = 0f
    var maxHeat: Float = 100f

    var invincibleTimer: Float = 0f
    var dashTimer: Float = 0f
    var attackTimer: Float = 0f
    var parryTimer: Float = 0f
    var staggerTimer: Float = 0f

    // Unlocked Abilities
    var unlockedSolarDash: Boolean = false
    var unlockedWallCling: Boolean = false
    var unlockedBeamPhase: Boolean = false
    var unlockedStarSight: Boolean = false

    // Hitbox offsets
    var hitboxOffsetX: Float = 0f
    var hitboxOffsetY: Float = 0f
    val hitbox = OakRect()

    // ECS Integration
    var ecsEntityId: Int = -1
    var transformComponent: TransformComponent? = null
    var physicsComponent: PhysicsComponent? = null
    var healthComponent: HealthComponent? = null
    var combatComponent: CombatComponent? = null

    fun attachToEcsWorld(world: EcsWorld): Int {
        val id = world.createEntity()
        ecsEntityId = id

        transformComponent = world.addComponent(id, TransformComponent(x, y, vx, vy, width, height, facingRight))
        physicsComponent = world.addComponent(id, PhysicsComponent(isGrounded, isTouchingWallLeft, isTouchingWallRight, isWallSliding, isClimbingVine, isDashing, hitbox))
        healthComponent = world.addComponent(id, HealthComponent(health, maxHealth, invincibleTimer, staggerTimer))
        combatComponent = world.addComponent(id, CombatComponent(dashTimer, attackTimer, parryTimer, animState, animTime))
        world.addComponent(id, LuxComponent(lux, maxLux, heat, maxHeat))
        world.addComponent(id, AIComponent(type, customLabel, bossPhase))

        return id
    }

    fun syncToEcs() {
        transformComponent?.let {
            it.x = x; it.y = y; it.vx = vx; it.vy = vy
            it.width = width; it.height = height; it.facingRight = facingRight
        }
        physicsComponent?.let {
            it.isGrounded = isGrounded
            it.isTouchingWallLeft = isTouchingWallLeft
            it.isTouchingWallRight = isTouchingWallRight
            it.isWallSliding = isWallSliding
            it.isClimbingVine = isClimbingVine
            it.isDashing = isDashing
        }
        healthComponent?.let {
            it.health = health; it.maxHealth = maxHealth
            it.invincibleTimer = invincibleTimer; it.staggerTimer = staggerTimer
        }
        combatComponent?.let {
            it.dashTimer = dashTimer; it.attackTimer = attackTimer
            it.parryTimer = parryTimer; it.animState = animState; it.animTime = animTime
        }
    }

    fun syncFromEcs() {
        transformComponent?.let {
            x = it.x; y = it.y; vx = it.vx; vy = it.vy
            width = it.width; height = it.height; facingRight = it.facingRight
        }
        physicsComponent?.let {
            isGrounded = it.isGrounded
            isTouchingWallLeft = it.isTouchingWallLeft
            isTouchingWallRight = it.isTouchingWallRight
            isWallSliding = it.isWallSliding
            isClimbingVine = it.isClimbingVine
            isDashing = it.isDashing
        }
        healthComponent?.let {
            health = it.health; maxHealth = it.maxHealth
            invincibleTimer = it.invincibleTimer; staggerTimer = it.staggerTimer
        }
        combatComponent?.let {
            dashTimer = it.dashTimer; attackTimer = it.attackTimer
            parryTimer = it.parryTimer; animState = it.animState; animTime = it.animTime
        }
        updateHitbox()
    }

    // Animation & Boss State
    var animState: PlayerAnimState = PlayerAnimState.IDLE
    var animTime: Float = 0f
    var bossPhase: Int = 1

    init {
        updateHitbox()
    }

    fun updateHitbox() {
        hitbox.set(
            x - width / 2f + hitboxOffsetX,
            y - height / 2f + hitboxOffsetY,
            x + width / 2f + hitboxOffsetX,
            y + height / 2f + hitboxOffsetY
        )
    }

    fun takeDamage(amount: Float): Boolean {
        if (invincibleTimer > 0f || isDashing) return false
        health -= amount
        if (health < 0f) health = 0f
        invincibleTimer = 0.8f // 800ms invincibility frames
        staggerTimer = 0.2f
        return true
    }

    fun updateTimers(dt: Float) {
        animTime += dt
        if (invincibleTimer > 0f) invincibleTimer -= dt
        if (dashTimer > 0f) {
            dashTimer -= dt
            if (dashTimer <= 0f) isDashing = false
        }
        if (attackTimer > 0f) attackTimer -= dt
        if (parryTimer > 0f) parryTimer -= dt
        if (staggerTimer > 0f) staggerTimer -= dt

        // Heat decay
        if (heat > 0f) {
            heat -= 12f * dt
            if (heat < 0f) heat = 0f
        }
    }
}
