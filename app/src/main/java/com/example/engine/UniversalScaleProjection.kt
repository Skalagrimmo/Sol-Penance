package com.example.engine

import androidx.compose.ui.geometry.Offset

enum class DisplayScalingMode {
    FIT_ASPECT_RATIO,       // Centers design canvas with letterboxing/borders
    FULL_SCREEN_STRETCH,    // Fills entire screen canvas
    INTEGER_PIXEL_PERFECT   // Snaps scale to whole integer ratios (1x, 2x, 3x)
}

data class UniversalScaleProjection(
    val screenWidth: Float = 1920f,
    val screenHeight: Float = 1080f,
    val virtualWidth: Float = 960f,
    val virtualHeight: Float = 540f,
    val mode: DisplayScalingMode = DisplayScalingMode.FIT_ASPECT_RATIO
) {
    val scaleX: Float
    val scaleY: Float
    val uniformScale: Float
    val offsetX: Float
    val offsetY: Float
    val viewportWidth: Float
    val viewportHeight: Float

    init {
        when (mode) {
            DisplayScalingMode.FIT_ASPECT_RATIO -> {
                val s = minOf(screenWidth / virtualWidth, screenHeight / virtualHeight)
                uniformScale = if (s <= 0f) 1f else s
                scaleX = uniformScale
                scaleY = uniformScale
                viewportWidth = virtualWidth * uniformScale
                viewportHeight = virtualHeight * uniformScale
                offsetX = (screenWidth - viewportWidth) / 2f
                offsetY = (screenHeight - viewportHeight) / 2f
            }
            DisplayScalingMode.FULL_SCREEN_STRETCH -> {
                scaleX = if (screenWidth > 0) screenWidth / virtualWidth else 1f
                scaleY = if (screenHeight > 0) screenHeight / virtualHeight else 1f
                uniformScale = minOf(scaleX, scaleY)
                viewportWidth = screenWidth
                viewportHeight = screenHeight
                offsetX = 0f
                offsetY = 0f
            }
            DisplayScalingMode.INTEGER_PIXEL_PERFECT -> {
                val s = maxOf(1f, kotlin.math.floor(minOf(screenWidth / virtualWidth, screenHeight / virtualHeight)))
                uniformScale = s
                scaleX = uniformScale
                scaleY = uniformScale
                viewportWidth = virtualWidth * uniformScale
                viewportHeight = virtualHeight * uniformScale
                offsetX = (screenWidth - viewportWidth) / 2f
                offsetY = (screenHeight - viewportHeight) / 2f
            }
        }
    }

    /**
     * Convert physical screen touch coordinates (x, y) into virtual design canvas coordinates.
     */
    fun screenToVirtual(screenX: Float, screenY: Float): Offset {
        val vx = (screenX - offsetX) / scaleX
        val vy = (screenY - offsetY) / scaleY
        return Offset(vx, vy)
    }

    /**
     * Convert virtual design canvas coordinates to physical screen coordinates.
     */
    fun virtualToScreen(virtualX: Float, virtualY: Float): Offset {
        val sx = virtualX * scaleX + offsetX
        val sy = virtualY * scaleY + offsetY
        return Offset(sx, sy)
    }

    /**
     * Convert physical screen touch coordinates directly to World Game coordinates.
     */
    fun screenToWorld(screenX: Float, screenY: Float, cameraX: Float, cameraY: Float): Offset {
        val v = screenToVirtual(screenX, screenY)
        return Offset(v.x + cameraX, v.y + cameraY)
    }
}
