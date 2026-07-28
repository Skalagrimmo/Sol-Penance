package com.example.korge.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

open class KorGeNode(
    var id: String = "",
    var x: Float = 0f,
    var y: Float = 0f,
    var scaleX: Float = 1f,
    var scaleY: Float = 1f,
    var alpha: Float = 1f,
    var visible: Boolean = true
) {
    var parent: KorGeNode? = null
    val children = mutableListOf<KorGeNode>()
    private val updaters = mutableListOf<(dt: Float) -> Unit>()

    fun addChild(child: KorGeNode) {
        child.parent = this
        children.add(child)
    }

    fun removeChild(child: KorGeNode) {
        child.parent = null
        children.remove(child)
    }

    fun addUpdater(block: (dt: Float) -> Unit) {
        updaters.add(block)
    }

    fun update(dt: Float) {
        if (!visible) return
        for (updater in updaters) {
            updater(dt)
        }
        for (i in children.indices.reversed()) {
            if (i < children.size) {
                children[i].update(dt)
            }
        }
    }

    fun launchInNodeScope(scope: CoroutineScope, block: suspend CoroutineScope.() -> Unit) {
        scope.launch(block = block)
    }
}

class KorGeContainer(id: String = "container") : KorGeNode(id = id)
