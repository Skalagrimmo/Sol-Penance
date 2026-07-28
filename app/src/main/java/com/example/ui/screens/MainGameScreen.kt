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

    // Game Engine Core Frame Loop
    LaunchedEffect(isPaused, engine.isGameOver, engine.isVictory, settings.targetFps) {
        var lastTime = System.nanoTime()
        val targetFrameTimeNanos = 1_000_000_000L / settings.targetFps.coerceAtLeast(20)

        while (isActive) {
            val now = System.nanoTime()
            val deltaNanos = now - lastTime
            lastTime = now

            val dt = (deltaNanos / 1_000_000_000f).coerceIn(0.001f, 0.1f)

            if (!isPaused && !engine.isGameOver && !engine.isVictory) {
                engine.update(dt)
            }

            // Update FPS metrics
            engine.frameTimeMs = deltaNanos / 1_000_000f
            engine.fps = if (deltaNanos > 0) (1_000_000_000L / deltaNanos).toInt() else settings.targetFps
            engine.targetFps = settings.targetFps
            engine.performanceTier = settings.performanceProfile

            // Throttle to target FPS
            val sleepNanos = targetFrameTimeNanos - (System.nanoTime() - now)
            if (sleepNanos > 0) {
                kotlinx.coroutines.delay(sleepNanos / 1_000_000L)
            } else {
                kotlinx.coroutines.yield()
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
            onPauseClick = { isPaused = true },
            modifier = Modifier.fillMaxSize()
        )

        // 3. Touch Controls Overlay
        TouchControlsOverlay(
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
