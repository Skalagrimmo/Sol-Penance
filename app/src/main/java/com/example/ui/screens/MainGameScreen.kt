package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LoreRelicEntity
import com.example.data.local.SettingsEntity
import com.example.game.OakGameEngine
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.isActive
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun MainGameScreen(
    engine: OakGameEngine,
    settings: SettingsEntity,
    relics: List<LoreRelicEntity>,
    onSaveGame: () -> Unit,
    onUpdateSettings: (SettingsEntity) -> Unit,
    onQuitToTitle: () -> Unit
) {
    var isPaused by remember { mutableStateOf(false) }

    // Display clock and one fixed-step simulation owner on the UI thread.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var foreground by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle, engine) {
        val observer = LifecycleEventObserver { _, _ ->
            foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (!foreground) engine.cancelInput()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); engine.cancelInput() }
    }
    val saveCallback by rememberUpdatedState(onSaveGame)
    LaunchedEffect(isPaused, foreground, engine.isGameOver, engine.isVictory, settings.targetFps, settings.maxParticleCount, settings.performanceProfile) {
        if (isPaused || !foreground || engine.isGameOver || engine.isVictory) return@LaunchedEffect
        val step = 1.0 / 60.0
        val target = settings.targetFps.coerceIn(30, 60)
        val displayInterval = 1.0 / target
        var lastTime = 0L
        var accumulator = 0.0
        var renderElapsed = 0.0
        var hudElapsed = 0.0
        var frames = 0
        engine.targetFps = target
        engine.maxParticlesConfig = settings.maxParticleCount
        engine.performanceTier = settings.performanceProfile
        while (isActive) {
            val now = withFrameNanos { it }
            if (lastTime == 0L) { lastTime = now; continue }
            val dt = ((now - lastTime) / 1_000_000_000.0).coerceIn(0.0, 0.1)
            lastTime = now
            accumulator += dt
            renderElapsed += dt
            hudElapsed += dt
            if (renderElapsed + 0.001 >= displayInterval) {
                var ticks = 0
                while (accumulator + 0.000001 >= step && ticks < 6 && !engine.isGameOver && !engine.isVictory) {
                    engine.update(step.toFloat())
                    accumulator = (accumulator - step).coerceAtLeast(0.0)
                    ticks++
                }
                if (ticks == 6) accumulator = accumulator.coerceAtMost(step)
                renderElapsed %= displayInterval
                frames++
                val refresh = hudElapsed >= 0.25 || engine.isGameOver || engine.isVictory
                if (refresh) {
                    engine.fps = (frames / hudElapsed.coerceAtLeast(0.001)).toInt()
                    engine.frameTimeMs = (hudElapsed * 1000 / frames).toFloat()
                    frames = 0; hudElapsed = 0.0
                }
                engine.publishFrame(refresh)
                if (engine.consumeCheckpointSave()) saveCallback()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SolarpunkDarkBg)
    ) {
        // 1. Direct Canvas Rendering Engine Layer
        val modeEnum = try {
            com.example.engine.DisplayScalingMode.valueOf(settings.displayScalingMode)
        } catch (_: Exception) {
            com.example.engine.DisplayScalingMode.FIT_ASPECT_RATIO
        }

        OakCanvasRenderer(
            engine = engine,
            scalingMode = modeEnum,
            enableCrtFilter = settings.enableCrtShaderEffect,
            modifier = Modifier.fillMaxSize()
        )

        // 2. HUD Overlay
        GameHud(
            engine = engine,
            onPauseClick = { engine.cancelInput(); isPaused = true },
            modifier = Modifier.fillMaxSize()
        )

        // 3. Touch Controls Overlay
        if (!isPaused && foreground && !engine.isGameOver && !engine.isVictory) TouchControlsOverlay(
            engine = engine,
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            opacity = settings.touchControlsOpacity,
            modifier = Modifier.fillMaxSize()
        )

        // 4. Pause Menu Dialog
        if (isPaused) {
            PauseMenuDialog(
                engine = engine,
                settings = settings,
                relics = relics,
                onResume = { isPaused = false },
                onSaveGame = onSaveGame,
                onUpdateSettings = onUpdateSettings,
                onQuitToMain = onQuitToTitle
            )
        }

        // 5. Game Over Dialog
        if (engine.isGameOver) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("SOL PENANCE EXPIRED", color = SunPlasmaOrange, fontWeight = FontWeight.Bold) },
                text = { Text("Your Lux energy dissipated in the overgrown spires. Respawn at the last consecrated Monolith Altar?", color = Color.White) },
                confirmButton = {
                    Button(
                        onClick = { engine.respawnAtLastMonolith() },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = Color.Black)
                    ) {
                        Text("RESPAWN AT MONOLITH")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onQuitToTitle) {
                        Text("Quit to Title", color = Color.Gray)
                    }
                },
                containerColor = Color(0xFF18201C)
            )
        }

        // 6. Victory Screen Dialog
        if (engine.isVictory) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("VICTORY - SOL PENANCE CONSECRATED!", color = SolarGold, fontWeight = FontWeight.Bold) },
                text = { Text("Inquisitor Aethelgard has been purged of corruption! The Solar Core radiates pure Lux across all overgrown spires.", color = Color.White) },
                confirmButton = {
                    Button(
                        onClick = onQuitToTitle,
                        colors = ButtonDefaults.buttonColors(containerColor = ChlorophyllDark, contentColor = Color.White)
                    ) {
                        Text("RETURN TO TITLE")
                    }
                },
                containerColor = Color(0xFF18201C)
            )
        }
    }
}
