package com.example.engine

enum class ProjectileType {
    ENERGY_BLADE_SWOOSH,
    ENERGY_BLADE_SWIPE,
    HEAVY_THRUST_BLADE,
    SOLAR_BEAM_RAY,
    STAR_SHARD_HOMING,
    SOL_NOVA_RING,
    PRISM_SHIELD_DEFLECT,
    ENEMY_PLASMA_BALL,
    ENEMY_BEAM
}

class OakProjectile {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var targetX: Float = 0f
    var targetY: Float = 0f
    var width: Float = 16f
    var height: Float = 16f
    var damage: Float = 15f
    var life: Float = 1f
    var maxLife: Float = 1f
    var isFriendly: Boolean = true
    var type: ProjectileType = ProjectileType.STAR_SHARD_HOMING
    var active: Boolean = false
    val hitbox = OakRect()
    val hitEnemyIds = mutableSetOf<String>()

    fun spawn(
        px: Float,
        py: Float,
        velX: Float,
        velY: Float,
        pWidth: Float,
        pHeight: Float,
        pDamage: Float,
        pLife: Float,
        friendly: Boolean,
        pType: ProjectileType
    ) {
        x = px
        y = py
        vx = velX
        vy = velY
        width = pWidth
        height = pHeight
        damage = pDamage
        life = pLife
        maxLife = pLife
        isFriendly = friendly
        type = pType
        active = true
        hitEnemyIds.clear()
        updateHitbox()
    }

    fun updateHitbox() {
        hitbox.set(x - width / 2f, y - height / 2f, x + width / 2f, y + height / 2f)
    }

    fun update(dt: Float, particles: OakParticlePool, targetEntity: OakEntity? = null) {
        if (!active) return
        life -= dt
        if (life <= 0f) {
            active = false
            return
        }

        when (type) {
            ProjectileType.STAR_SHARD_HOMING -> {
                // Homing towards target if nearby
                if (targetEntity != null && targetEntity.active) {
                    val dx = targetEntity.x - x
                    val dy = targetEntity.y - y
                    val dist = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                    if (dist > 1f) {
                        val speed = 320f
                        vx += (dx / dist * speed - vx) * 8f * dt
                        vy += (dy / dist * speed - vy) * 8f * dt
                    }
                }
                x += vx * dt
                y += vy * dt
                // Star particle trail
                if (Math.random() < 0.6) {
                    particles.emit(x, y, -vx * 0.2f, -vy * 0.2f, size = 3f, life = 0.2f, color = 0xFF00E5FF, type = ParticleType.STAR_SHARD_GLOW)
                }
            }
            ProjectileType.SOLAR_BEAM_RAY -> {
                // Beam projectile advances along velocity vector
                x += vx * dt
                y += vy * dt
                particles.emit(x, y, (Math.random().toFloat() - 0.5f) * 40f, (Math.random().toFloat() - 0.5f) * 40f, size = 4f, life = 0.25f, color = 0xFFFFD700, type = ParticleType.BEAM_PLASMA)
            }
            ProjectileType.SOL_NOVA_RING -> {
                // Expands radius
                width += 250f * dt
                height += 250f * dt
                particles.emitBurst(x, y, count = 2, speed = 80f, color = 0xFFFF9800, type = ParticleType.SOLAR_SPARK)
            }
            ProjectileType.ENERGY_BLADE_SWOOSH, ProjectileType.ENERGY_BLADE_SWIPE -> {
                // Fast melee swipe attached to player
                x += vx * dt
                y += vy * dt
                particles.emit(x, y, vx * 0.1f, vy * 0.1f, size = 5f, life = 0.15f, color = 0xFFFFD700, type = ParticleType.ENERGY_BLADE_SWOOSH)
            }
            else -> {
                x += vx * dt
                y += vy * dt
            }
        }
        updateHitbox()
    }
}

class OakProjectilePool(capacity: Int = 80) {
    val pool = Array(capacity) { OakProjectile() }

    fun spawn(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        width: Float = 16f,
        height: Float = 16f,
        damage: Float = 15f,
        life: Float = 1f,
        isFriendly: Boolean = true,
        type: ProjectileType
    ) {
        for (p in pool) {
            if (!p.active) {
                p.spawn(x, y, vx, vy, width, height, damage, life, isFriendly, type)
                return
            }
        }
    }

    fun update(dt: Float, particles: OakParticlePool, nearestEnemy: OakEntity? = null, tilemap: OakTilemap? = null) {
        for (p in pool) {
            if (p.active) {
                val oldX = p.x; val oldY = p.y
                p.update(dt, particles, nearestEnemy)
                if (tilemap != null && p.active) {
                    val dx = p.x - oldX; val dy = p.y - oldY
                    val distance = kotlin.math.sqrt(dx * dx + dy * dy)
                    if (tilemap.isSolidTile((p.x / tilemap.tileSize).toInt(), (p.y / tilemap.tileSize).toInt()) ||
                        (distance > 0f && tilemap.raycastSolid(oldX, oldY, dx / distance, dy / distance, distance) < distance)) p.active = false
                }
            }
        }
    }

    fun clear() {
        for (p in pool) p.active = false
    }
}
