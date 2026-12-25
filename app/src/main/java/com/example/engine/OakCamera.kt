package com.example.engine

class OakCamera(
    var viewportWidth: Float = 960f,
    var viewportHeight: Float = 540f
) {
    var x: Float = 0f
    var y: Float = 0f
    var targetX: Float = 0f
    var targetY: Float = 0f

    var shakeIntensity: Float = 0f
    var shakeTimer: Float = 0f

    var minX: Float = 0f
    var minY: Float = 0f
    var maxX: Float = 2000f
    var maxY: Float = 1200f

    fun addShake(intensity: Float, duration: Float) {
        shakeIntensity = intensity
        shakeTimer = duration
    }

    fun update(dt: Float, focusX: Float, focusY: Float) {
        targetX = focusX - viewportWidth / 2f
        targetY = focusY - viewportHeight / 2f

        // Smooth follow (lerp)
        val lerpFactor = (10f * dt).coerceIn(0f, 1f)
        x += (targetX - x) * lerpFactor
        y += (targetY - y) * lerpFactor

        // Clamp camera to map bounds
        x = x.coerceIn(minX, (maxX - viewportWidth).coerceAtLeast(minX))
        y = y.coerceIn(minY, (maxY - viewportHeight).coerceAtLeast(minY))

        // Screen shake decay
        if (shakeTimer > 0f) {
            shakeTimer -= dt
            if (shakeTimer <= 0f) {
                shakeIntensity = 0f
            }
        }
    }

    fun getShakeOffsetX(): Float {
        if (shakeTimer <= 0f) return 0f
        return ((Math.random() * 2.0 - 1.0) * shakeIntensity).toFloat()
    }

    fun getShakeOffsetY(): Float {
        if (shakeTimer <= 0f) return 0f
        return ((Math.random() * 2.0 - 1.0) * shakeIntensity).toFloat()
    }
}
