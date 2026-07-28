package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.*
import com.example.engine.builder.*
import com.example.game.OakGameEngine
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelBuilderScreen(
    builderState: TiledLevelBuilderState,
    gameEngine: OakGameEngine,
    onTestLevel: () -> Unit,
    onSaveLevelToDb: (name: String, csvData: String) -> Unit,
    onExitBuilder: () -> Unit
) {
    var showExportDialog by remember { mutableStateOf(false) }
    var exportCsvText by remember { mutableStateOf("") }
    var showPresetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SolarpunkDarkBg)
    ) {
        // 1. Top Control Bar Header
        Surface(
            color = Color(0xFF141C17),
            tonalElevation = 4.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, BrassBronze)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title & Preset Button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExitBuilder) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = SolarGold)
                    }
                    Text(
                        text = "TILED LEVEL BUILDER",
                        color = SolarGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { showPresetDialog = true }) {
                        Text("PRESETS", color = ChlorophyllGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Tool Selectors
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = builderState.selectedTool == BuilderTool.PENCIL,
                        onClick = { builderState.selectedTool = BuilderTool.PENCIL },
                        label = { Text("Pencil") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarGold,
                            selectedLabelColor = Color.Black
                        )
                    )
                    FilterChip(
                        selected = builderState.selectedTool == BuilderTool.ERASER,
                        onClick = { builderState.selectedTool = BuilderTool.ERASER },
                        label = { Text("Eraser") },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarGold,
                            selectedLabelColor = Color.Black
                        )
                    )
                    FilterChip(
                        selected = builderState.selectedTool == BuilderTool.RECT_FILL,
                        onClick = { builderState.selectedTool = BuilderTool.RECT_FILL },
                        label = { Text("Fill") },
                        leadingIcon = { Icon(Icons.Default.CropSquare, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarGold,
                            selectedLabelColor = Color.Black
                        )
                    )
                }

                // Action Buttons (Grid toggle, Clear, Export, Playtest)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { builderState.showGridLines = !builderState.showGridLines }) {
                        Icon(
                            imageVector = Icons.Default.GridOn,
                            contentDescription = "Toggle Grid",
                            tint = if (builderState.showGridLines) SolarGold else Color.Gray
                        )
                    }

                    IconButton(onClick = {
                        exportCsvText = builderState.exportToCsvString()
                        showExportDialog = true
                    }) {
                        Icon(imageVector = Icons.Default.Code, contentDescription = "Export Code", tint = SolarGold)
                    }

                    Button(
                        onClick = {
                            // Inject custom level into GameEngine
                            gameEngine.loadCustomLevelMap(
                                tilemap = builderState.tilemap,
                                customEntities = builderState.buildEntitiesList(),
                                playerSpawnX = builderState.playerSpawnTileX * builderState.tileSize + 16f,
                                playerSpawnY = builderState.playerSpawnTileY * builderState.tileSize + 16f
                            )
                            onTestLevel()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChlorophyllDark, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("btn_playtest_level")
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PLAYTEST", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // 2. Interactive Tile Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF0A0F0D))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(builderState.selectedTool, builderState.selectedPaletteItem) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val col = (change.position.x / builderState.tileSize).toInt()
                            val row = (change.position.y / builderState.tileSize).toInt()
                            builderState.handleTileTap(col, row)
                        }
                    }
                    .pointerInput(builderState.selectedTool, builderState.selectedPaletteItem) {
                        detectTapGestures { offset ->
                            val col = (offset.x / builderState.tileSize).toInt()
                            val row = (offset.y / builderState.tileSize).toInt()
                            builderState.handleTileTap(col, row)
                        }
                    }
            ) {
                val map = builderState.tilemap
                val tileSize = map.tileSize

                // Render Tiles
                for (r in 0 until map.rows) {
                    for (c in 0 until map.cols) {
                        val px = c * tileSize
                        val py = r * tileSize
                        val t = map.getTile(c, r)

                        when (t) {
                            OakTilemap.TILE_BRASS_WALL -> {
                                drawRect(color = Color(0xFF2E2417), topLeft = Offset(px, py), size = Size(tileSize, tileSize))
                                drawRect(color = Color(0xFFB8860B), topLeft = Offset(px, py), size = Size(tileSize, tileSize), style = Stroke(1.5f))
                            }
                            OakTilemap.TILE_OVERGROWN_VINE -> {
                                drawRect(color = Color(0xFF047857), topLeft = Offset(px, py), size = Size(tileSize, tileSize))
                            }
                            OakTilemap.TILE_ONE_WAY_LEDGE -> {
                                drawRect(color = Color(0xFFD97706), topLeft = Offset(px, py), size = Size(tileSize, 6f))
                            }
                            OakTilemap.TILE_SPIKE_HAZARD -> {
                                val p = Path().apply {
                                    moveTo(px, py + tileSize)
                                    lineTo(px + tileSize / 2f, py + 4f)
                                    lineTo(px + tileSize, py + tileSize)
                                    close()
                                }
                                drawPath(p, color = Color(0xFFFF5722))
                            }
                            OakTilemap.TILE_ENERGY_BARRIER -> {
                                drawRect(color = Color(0xAA00E5FF), topLeft = Offset(px + 12f, py), size = Size(8f, tileSize))
                            }
                            OakTilemap.TILE_PRISM_DOOR -> {
                                drawRect(color = Color(0xFF8B5CF6), topLeft = Offset(px, py), size = Size(tileSize, tileSize))
                            }
                            OakTilemap.TILE_SUN_MIRROR -> {
                                drawCircle(color = Color(0xFFFFD700), radius = tileSize / 2.5f, center = Offset(px + tileSize / 2f, py + tileSize / 2f))
                            }
                            OakTilemap.TILE_MONOLITH_ALTAR -> {
                                drawRect(color = Color(0xFF34D399), topLeft = Offset(px + 8f, py + 4f), size = Size(16f, 24f))
                            }
                            OakTilemap.TILE_LORE_CHEST -> {
                                drawRect(color = Color(0xFFF59E0B), topLeft = Offset(px + 4f, py + 8f), size = Size(24f, 18f))
                            }
                            OakTilemap.TILE_ROOM_PORTAL -> {
                                drawRect(color = Color(0xFF06B6D4), topLeft = Offset(px + 6f, py + 2f), size = Size(20f, 28f))
                            }
                        }
                    }
                }

                // Render Placed Entities Markers
                for (e in builderState.placedEntities) {
                    val ex = e.tileX * tileSize + tileSize / 2f
                    val ey = e.tileY * tileSize + tileSize / 2f
                    drawCircle(color = Color(0xFFFF5722), radius = 10f, center = Offset(ex, ey))
                    drawCircle(color = Color.White, radius = 4f, center = Offset(ex, ey))
                }

                // Render Player Spawn Marker
                val psx = builderState.playerSpawnTileX * tileSize + tileSize / 2f
                val psy = builderState.playerSpawnTileY * tileSize + tileSize / 2f
                drawCircle(color = Color(0xFFFFD700), radius = 12f, center = Offset(psx, psy))
                drawCircle(color = Color(0xFF10B981), radius = 6f, center = Offset(psx, psy))

                // Render Grid Lines
                if (builderState.showGridLines) {
                    for (c in 0..map.cols) {
                        drawLine(color = Color(0x33FFFFFF), start = Offset(c * tileSize, 0f), end = Offset(c * tileSize, map.rows * tileSize))
                    }
                    for (r in 0..map.rows) {
                        drawLine(color = Color(0x33FFFFFF), start = Offset(0f, r * tileSize), end = Offset(map.cols * tileSize, r * tileSize))
                    }
                }

                // Fill Start Preview
                builderState.fillStartCol?.let { sc ->
                    builderState.fillStartRow?.let { sr ->
                        drawRect(
                            color = Color(0xAAFFD700),
                            topLeft = Offset(sc * tileSize, sr * tileSize),
                            size = Size(tileSize, tileSize),
                            style = Stroke(3f)
                        )
                    }
                }
            }
        }

        // 3. Palette Carousel Dock
        Surface(
            color = Color(0xFF141C17),
            border = androidx.compose.foundation.BorderStroke(1.dp, BrassBronze)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = "TILE & ENTITY PALETTE",
                    color = SolarGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(builderState.paletteList) { item ->
                        val isSelected = builderState.selectedPaletteItem == item
                        Surface(
                            color = if (isSelected) Color(0xFF2E2417) else Color(0xFF1A231E),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) SolarGold else Color.DarkGray
                            ),
                            modifier = Modifier
                                .clickable { builderState.selectedPaletteItem = item }
                                .padding(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val colorInt = when (item) {
                                    is PaletteItem.Tile -> item.colorHex
                                    is PaletteItem.EntitySpawner -> item.colorHex
                                    is PaletteItem.PlayerSpawn -> 0xFFFFD700
                                }
                                Surface(
                                    color = Color(colorInt),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.size(16.dp)
                                ) {}
                                Spacer(modifier = Modifier.width(6.dp))
                                val label = when (item) {
                                    is PaletteItem.Tile -> item.name
                                    is PaletteItem.EntitySpawner -> item.name
                                    is PaletteItem.PlayerSpawn -> "Player Start"
                                }
                                Text(
                                    text = label,
                                    color = if (isSelected) SolarGold else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Export / Import Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("LEVEL CODE EXPORT / IMPORT", color = SolarGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Copy or edit the level layout matrix CSV data below:", color = Color.LightGray, fontSize = 12.sp)
                    OutlinedTextField(
                        value = exportCsvText,
                        onValueChange = { exportCsvText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SolarGold,
                            unfocusedBorderColor = BrassBronze,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        builderState.importFromCsvString(exportCsvText)
                        onSaveLevelToDb(builderState.levelName, exportCsvText)
                        showExportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = Color.Black)
                ) {
                    Text("LOAD / SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF141C17)
        )
    }

    // Preset Dialog
    if (showPresetDialog) {
        AlertDialog(
            onDismissRequest = { showPresetDialog = false },
            title = { Text("LOAD LEVEL PRESET", color = SolarGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            builderState.clearAll()
                            showPresetDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E2417)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Blank Sol-Canvas", color = SolarGold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPresetDialog = false }) {
                    Text("Close", color = SolarGold)
                }
            },
            containerColor = Color(0xFF141C17)
        )
    }
}
