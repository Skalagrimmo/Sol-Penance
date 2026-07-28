package com.example.korge.core

import kotlinx.coroutines.CoroutineScope

abstract class KorGeScene(val sceneName: String) {
    val rootContainer = KorGeContainer("scene_root_$sceneName")

    open suspend fun init(scope: CoroutineScope) {}
    open suspend fun sceneInit() {}
    open suspend fun sceneMain(dt: Float) {
        rootContainer.update(dt)
    }
    open suspend fun sceneDestroy() {}
}

class KorGeSceneContainer(val scope: CoroutineScope) {
    var currentScene: KorGeScene? = null
        private set

    suspend fun changeSceneTo(newScene: KorGeScene) {
        currentScene?.sceneDestroy()
        currentScene = newScene
        newScene.init(scope)
        newScene.sceneInit()
    }

    suspend fun updateCurrentScene(dt: Float) {
        currentScene?.sceneMain(dt)
    }
}
