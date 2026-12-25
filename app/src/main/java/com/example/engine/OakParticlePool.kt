package com.example.engine

import androidx.compose.ui.graphics.Color

enum class ParticleType {
    SOLAR_SPARK,
    ENERGY_BLADE_SWOOSH,
    STAR_SHARD_GLOW,
    CHLOROPHYLL_LEAF,
    BRASS_DUST,
    BEAM_PLASMA
}

class OakParticle {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var size: Float = 4f
    var alpha: Float = 1f
    var maxLife: Float = 1f
    var life: Float = 0f
    var color: Long = 0xFFFFD700
    var active: Boolean = false
    var type: ParticleType = ParticleType.SOLAR_SPARK

    fun spawn(
        px: Float,
        py: Float,
        velX: Float,
        velY: Float,
        pSize: Float,
        pLife: Float,
        pColor: Long,
        pType: ParticleType = ParticleType.SOLAR_SPARK
    ) {
        x = px
        y = py
        vx = velX
        vy = velY
        size = pSize
        maxLife = pLife
        life = pLife
        alpha = 1f
        color = pColor
        type = pType
        active = true
    }

    fun update(dt: Float) {
        if (!active) return
        life -= dt
        if (life <= 0f) {
            active = false
            return
        }
        x += vx * dt
        y += vy * dt
        alpha = (life / maxLife).coerceIn(0f, 1f)

        // Subtle gravity / drag depending on type
        when (type) {
            ParticleType.SOLAR_SPARK -> {
                vy += 80f * dt // float downward slightly
                vx *= 0.96f
            }
            ParticleType.BRASS_DUST -> {
                vy += 120f * dt
            }
            ParticleType.CHLOROPHYLL_LEAF -> {
                vx += (Math.sin(life.toDouble() * 10.0) * 20.0).toFloat() * dt
                vy += 15f * dt
            }
            else -> {}
        }
    }
}

/**
 * Pre-allocated pool of particles to achieve ZERO Garbage Collection allocations at runtime.
 * Crucial for smooth 30/60 FPS performance on old 2012 ARM HF devices with 1GB RAM.
 */
class OakParticlePool(capacity: Int = 150) {
    val pool = Array(capacity) { OakParticle() }
    var activeLimit = capacity
        set(value) {
            field = value.coerceIn(0, pool.size)
            for (i in field until pool.size) pool[i].active = false
        }

    fun emit(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        size: Float = 4f,
        life: Float = 0.5f,
        color: Long = 0xFFFFD700,
        type: ParticleType = ParticleType.SOLAR_SPARK
    ) {
        // Find first inactive slot up to activeLimit
        for (i in 0 until activeLimit) {
            if (!pool[i].active) {
                pool[i].spawn(x, y, vx, vy, size, life, color, type)
                return
            }
        }
    }

    fun emitBurst(
        x: Float,
        y: Float,
        count: Int,
        speed: Float,
        color: Long = 0xFFFFD700,
        type: ParticleType = ParticleType.SOLAR_SPARK
    ) {
        val actualCount = count.coerceAtMost(20)
        for (i in 0 until actualCount) {
            val angle = Math.random() * Math.PI * 2.0
            val spd = (speed * 0.4f) + (Math.random() * speed * 0.8f).toFloat()
            val vx = (Math.cos(angle) * spd).toFloat()
            val vy = (Math.sin(angle) * spd).toFloat()
            emit(x, y, vx, vy, size = 3f + (Math.random() * 4f).toFloat(), life = 0.3f + (Math.random() * 0.4f).toFloat(), color = color, type = type)
        }
    }

    fun update(dt: Float) {
        for (i in 0 until activeLimit) {
            if (pool[i].active) {
                pool[i].update(dt)
            }
        }
    }

    fun clear() {
        for (p in pool) p.active = false
    }
}
