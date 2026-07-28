package com.example.engine

import kotlin.math.sqrt

data class OakVector2D(
    var x: Float = 0f,
    var y: Float = 0f
) {
    fun set(nx: Float, ny: Float) {
        x = nx
        y = ny
    }

    fun add(otherX: Float, otherY: Float) {
        x += otherX
        y += otherY
    }

    fun length(): Float = sqrt(x * x + y * y)

    fun normalize() {
        val len = length()
        if (len > 0.0001f) {
            x /= len
            y /= len
        }
    }
}

data class OakRect(
    var left: Float = 0f,
    var top: Float = 0f,
    var right: Float = 0f,
    var bottom: Float = 0f
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun set(l: Float, t: Float, r: Float, b: Float) {
        left = l
        top = t
        right = r
        bottom = b
    }

    fun intersects(other: OakRect): Boolean {
        return left < other.right && right > other.left && top < other.bottom && bottom > other.top
    }

    fun contains(px: Float, py: Float): Boolean {
        return px >= left && px <= right && py >= top && py <= bottom
    }
}
