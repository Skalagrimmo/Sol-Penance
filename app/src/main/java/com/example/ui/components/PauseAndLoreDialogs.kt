package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LoreRelicEntity
import com.example.data.local.SettingsEntity
import com.example.game.OakGameEngine
import com.example.ui.theme.*

enum class PauseTab {
    MENU,
    MAP,
    LORE,
    SETTINGS
}

@Composable
fun PauseMenuDialog(
    engine: OakGameEngine,
    settings: SettingsEntity,
    relics: List<LoreRelicEntity>,
    onResume: () -> Unit,
    onSaveGame: () -> Unit,
    onUpdateSettings: (SettingsEntity) -> Unit,
    onQuitToMain: () -> Unit
) {
    var activeTab by remember { mutableStateOf(PauseTab.MENU) }

    Dialog(onDismissRequest = onResume, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = Color(0xFF18201C),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, SolarGold),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SOL PENANCE - PAUSED",
                        color = SolarGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = activeTab == PauseTab.MENU,
                            onClick = { activeTab = PauseTab.MENU },
                            label = { Text("Menu") }
                        )
                        FilterChip(
                            selected = activeTab == PauseTab.MAP,
                            onClick = { activeTab = PauseTab.MAP },
                            label = { Text("Map") }
                        )
                        FilterChip(
                            selected = activeTab == PauseTab.LORE,
                            onClick = { activeTab = PauseTab.LORE },
                            label = { Text("Relics") }
                        )
                        FilterChip(
                            selected = activeTab == PauseTab.SETTINGS,
                            onClick = { activeTab = PauseTab.SETTINGS },
                            label = { Text("Settings") }
                        )
                    }
                }

                HorizontalDivider(color = BrassBronze, modifier = Modifier.padding(vertical = 12.dp))

                // Content View
                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        PauseTab.MENU -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Button(
                                    onClick = onResume,
                                    colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = Color.Black),
                                    modifier = Modifier.fillMaxWidth(0.7f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Resume Game", fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        onSaveGame()
                                        engine.showBanner("Game Progress Saved to Monolith Slot!")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChlorophyllDark, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth(0.7f)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Save Game Progress", fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = onQuitToMain,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrassDark, contentColor = SolarGold),
                                    modifier = Modifier.fillMaxWidth(0.7f)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Quit to Main Menu")
                                }
                            }
                        }
                        PauseTab.MAP -> {
                            WorldMapView(currentRoomId = engine.currentRoomId)
                        }
                        PauseTab.LORE -> {
                            LoreRelicsView(relics = relics)
                        }
                        PauseTab.SETTINGS -> {
                            SettingsView(settings = settings, onUpdateSettings = onUpdateSettings)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorldMapView(currentRoomId: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1311), RoundedCornerShape(12.dp))
            .border(1.dp, BrassBronze, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("SPIRE ZENITH - METROIDVANIA MAP", color = SolarGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        val mapRooms = listOf(
            Triple("ROOM_VERDANT_CANOPY_1", "Verdant Canopy - Entrance", "(Start / Dash)"),
            Triple("ROOM_VERDANT_CANOPY_2", "Verdant Canopy - Vine Shaft", "(Wall Jump)"),
            Triple("ROOM_PRISM_SANCTUM_1", "The Prism Sanctum", "(Star Shards)"),
            Triple("ROOM_BRASS_CATACOMBS_1", "Brass Catacombs", "(Sol Battery / Beam)"),
            Triple("ROOM_SOLAR_CORE_BOSS", "The Solar Core", "(Boss Aethelgard)")
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(mapRooms) { (id, name, desc) ->
                val isCurrent = id == currentRoomId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isCurrent) Color(0xFF2E2417) else Color(0xFF18201C),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (isCurrent) SolarGold else BrassBronze,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = name, color = if (isCurrent) SolarGold else Color.White, fontWeight = FontWeight.Bold)
                        Text(text = desc, color = ChlorophyllGreen, fontSize = 11.sp)
                    }
                    if (isCurrent) {
                        Surface(color = SolarGold, shape = RoundedCornerShape(4.dp)) {
                            Text("YOU ARE HERE", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding( horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoreRelicsView(relics: List<LoreRelicEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(relics) { relic ->
            Surface(
                color = if (relic.isDiscovered) Color(0xFF18201C) else Color(0xFF0E1311),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (relic.isDiscovered) SolarGold else Color.DarkGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (relic.isDiscovered) relic.title else "??? Unknown Relic",
                            color = if (relic.isDiscovered) SolarGold else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = if (relic.isDiscovered) ChlorophyllDark else Color.DarkGray,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (relic.isDiscovered) relic.category else "LOCKED",
                                color = Color.White,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (relic.isDiscovered) relic.description else "Explore deeper into the Sol Spire to discover this relic.",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                    if (relic.isDiscovered) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "\"${relic.loreText}\"", color = SolarGoldDark, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "Effect: ${relic.statBonusDescription}", color = StarCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsView(
    settings: SettingsEntity,
    onUpdateSettings: (SettingsEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("DEEP HARDWARE OPTIMIZATION PROFILE", color = SolarGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)

        // Performance Profile Selection (2012 Low Hardware focus)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Optimization Profile:", color = Color.White, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = settings.performanceProfile == "ULTRA_LOW_2012",
                    onClick = { onUpdateSettings(settings.copy(performanceProfile = "ULTRA_LOW_2012", targetFps = 30, maxParticleCount = 30)) },
                    label = { Text("2012 ARMHF (30 FPS)", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = settings.performanceProfile == "SOLARPUNK_HD",
                    onClick = { onUpdateSettings(settings.copy(performanceProfile = "SOLARPUNK_HD", targetFps = 60, maxParticleCount = 120)) },
                    label = { Text("HD (60 FPS)", fontSize = 10.sp) }
                )
            }
        }

        // Universal Display Scaling Mode Selection
        Column {
            Text("Universal Display Scaling Mode:", color = Color.White, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = settings.displayScalingMode == "FIT_ASPECT_RATIO",
                    onClick = { onUpdateSettings(settings.copy(displayScalingMode = "FIT_ASPECT_RATIO")) },
                    label = { Text("Aspect Fit", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = settings.displayScalingMode == "FULL_SCREEN_STRETCH",
                    onClick = { onUpdateSettings(settings.copy(displayScalingMode = "FULL_SCREEN_STRETCH")) },
                    label = { Text("Fill Stretch", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = settings.displayScalingMode == "INTEGER_PIXEL_PERFECT",
                    onClick = { onUpdateSettings(settings.copy(displayScalingMode = "INTEGER_PIXEL_PERFECT")) },
                    label = { Text("Pixel Perfect", fontSize = 10.sp) }
                )
            }
        }

        // Flexible Input Controller & Gestures
        Column {
            Text("Input Controller & Touch Gestures:", color = Color.White, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = settings.controlMode == "HYBRID",
                    onClick = { onUpdateSettings(settings.copy(controlMode = "HYBRID", enableGestures = true)) },
                    label = { Text("Hybrid (Buttons+Gestures)", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = settings.controlMode == "BUTTONS",
                    onClick = { onUpdateSettings(settings.copy(controlMode = "BUTTONS")) },
                    label = { Text("Buttons Only", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = settings.controlMode == "GESTURES",
                    onClick = { onUpdateSettings(settings.copy(controlMode = "GESTURES", enableGestures = true)) },
                    label = { Text("Gestures Only", fontSize = 10.sp) }
                )
            }
        }

        // CRT Retro Filter Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Solarpunk CRT Retro Matrix Filter:", color = Color.White, fontSize = 12.sp)
            Switch(
                checked = settings.enableCrtShaderEffect,
                onCheckedChange = { onUpdateSettings(settings.copy(enableCrtShaderEffect = it)) }
            )
        }

        // Touch Control Opacity
        Column {
            Text("Touch Control Opacity: ${(settings.touchControlsOpacity * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
            Slider(
                value = settings.touchControlsOpacity,
                onValueChange = { onUpdateSettings(settings.copy(touchControlsOpacity = it)) },
                valueRange = 0.2f..1.0f
            )
        }
    }
}
