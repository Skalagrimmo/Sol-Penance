package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SaveSlotEntity
import com.example.ui.theme.*

@Composable
fun TitleMenuScreen(
    saveSlots: List<SaveSlotEntity>,
    onStartNewGame: (slotId: Int) -> Unit,
    onLoadSaveSlot: (SaveSlotEntity) -> Unit,
    onOpenLevelBuilder: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var showSlotPicker by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SolarpunkDarkBg)
    ) {
        // Hero Background Image
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner_1785153900694),
            contentDescription = "Solarpunk Hero Banner",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.55f
        )

        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xBB0E1311),
                            Color(0xDD0E1311),
                            Color(0xFF0E1311)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Title Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Surface(
                    color = Color(0xCC2E2417),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SolarGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = "2012 Low Hardware",
                            tint = ChlorophyllGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ARMHF 2012 1GB RAM OPTIMIZED ENGINE",
                            color = ChlorophyllGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "SOL PENANCE",
                    color = SolarGold,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )

                Text(
                    text = "A DARK SOLARPUNK MAGE METROIDVANIA",
                    color = SolarpunkOnSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            // Main Buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Button(
                    onClick = { showSlotPicker = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_start_penance")
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("START PENANCE", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onOpenLevelBuilder,
                    colors = ButtonDefaults.buttonColors(containerColor = ChlorophyllDark, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_title_level_builder")
                ) {
                    Icon(imageVector = Icons.Default.Dashboard, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("TILED LEVEL BUILDER", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SolarGold),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrassBronze),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_title_settings")
                ) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("OPTIMIZATION & SETTINGS")
                }
            }

            // Footer
            Text(
                text = "Oak Go-Engine Architecture | Energy Blades & Star Rays",
                color = Color.Gray,
                fontSize = 10.sp
            )
        }

        // Slot Picker Dialog
        if (showSlotPicker) {
            AlertDialog(
                onDismissRequest = { showSlotPicker = false },
                title = { Text("SELECT SAVE MONOLITH SLOT", color = SolarGold, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (slotId in 1..3) {
                            val slot = saveSlots.find { it.slotId == slotId }
                            Surface(
                                color = Color(0xFF18201C),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrassBronze),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("SLOT $slotId", color = SolarGold, fontWeight = FontWeight.Bold)
                                        if (slot != null) {
                                            Text("Room: ${slot.currentRoomId}", color = Color.White, fontSize = 11.sp)
                                            Text("HP: ${slot.currentHealth.toInt()} | Lux: ${slot.currentLux.toInt()}", color = ChlorophyllGreen, fontSize = 10.sp)
                                        } else {
                                            Text("Empty Monolith Slot", color = Color.Gray, fontSize = 11.sp)
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (slot != null) {
                                            Button(
                                                onClick = {
                                                    showSlotPicker = false
                                                    onLoadSaveSlot(slot)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = ChlorophyllDark)
                                            ) {
                                                Text("Load")
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                showSlotPicker = false
                                                onStartNewGame(slotId)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = Color.Black)
                                        ) {
                                            Text("New")
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSlotPicker = false }) {
                        Text("Cancel", color = SolarGold)
                    }
                },
                containerColor = Color(0xFF0E1311)
            )
        }
    }
}
