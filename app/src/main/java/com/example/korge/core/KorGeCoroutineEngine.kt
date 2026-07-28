package com.example.korge.core

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KorGeCoroutineEngine(
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {
    val inputChannel = Channel<KorGeInputEvent>(Channel.UNLIMITED)
    val sceneContainer = KorGeSceneContainer(coroutineScope)

    private val _engineState = MutableStateFlow(KorGeEngineState())
    val engineState: StateFlow<KorGeEngineState> = _engineState.asStateFlow()

    private var gameLoopJob: Job? = null
    var isRunning: Boolean = false
        private set

    fun start(onTick: suspend (Float) -> Unit) {
        if (isRunning) return
        isRunning = true

        // 1. Launch Coroutine Input Processor
        coroutineScope.launch {
            for (event in inputChannel) {
                _engineState.value = _engineState.value.copy(lastProcessedInput = event)
            }
        }

        // 2. Launch Coroutine Fixed Ticker Loop
        gameLoopJob = coroutineScope.launch {
            var lastNanos = System.nanoTime()
            while (isActive && isRunning) {
                val nowNanos = System.nanoTime()
                val deltaSeconds = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.1f)
                lastNanos = nowNanos

                // Execute Scene Update
                sceneContainer.updateCurrentScene(deltaSeconds)
                onTick(deltaSeconds)

                // Coroutine Delay / Yield for Smooth Frame Pacing
                delay(16L) // ~60 FPS target yield
            }
        }
    }

    fun stop() {
        isRunning = false
        gameLoopJob?.cancel()
    }

    fun sendInput(event: KorGeInputEvent) {
        inputChannel.trySend(event)
    }
}

data class KorGeEngineState(
    val lastProcessedInput: KorGeInputEvent? = null,
    val frameCount: Long = 0L,
    val isEngineActive: Boolean = true
)
