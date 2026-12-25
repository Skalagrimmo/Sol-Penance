package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SettingsEntity
import com.example.game.OakGameEngine
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TouchControlsOverlay(
    engine: OakGameEngine,
    settings: SettingsEntity,
    onUpdateSettings: (SettingsEntity) -> Unit,
    modifier: Modifier = Modifier,
    opacity: Float = 0.8f
) {
    var isEditLayoutMode by remember { mutableStateOf(false) }

    // Dynamic drag offsets
    var dpadDx by remember(settings.dpadOffsetX) { mutableStateOf(settings.dpadOffsetX) }
    var dpadDy by remember(settings.dpadOffsetY) { mutableStateOf(settings.dpadOffsetY) }
    var actionsDx by remember(settings.actionsOffsetX) { mutableStateOf(settings.actionsOffsetX) }
    var actionsDy by remember(settings.actionsOffsetY) { mutableStateOf(settings.actionsOffsetY) }
    var scaleFactor by remember(settings.buttonScale) { mutableStateOf(settings.buttonScale) }

    // Gesture Action Toast Feedback State
    var gestureFeedbackText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(gestureFeedbackText) {
        if (gestureFeedbackText != null) {
            delay(1000)
            gestureFeedbackText = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(opacity)
    ) {
        // 1. Gesture Recognition Layer (if enabled or HYBRID/GESTURES mode)
        if (settings.enableGestures && settings.controlMode != "BUTTONS" && !isEditLayoutMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        var totalDx = 0f
                        var totalDy = 0f

                        detectDragGestures(
                            onDragStart = {
                                totalDx = 0f
                                totalDy = 0f
                            },
                            onDragEnd = {
                                val threshold = 35f
                                if (abs(totalDx) > threshold || abs(totalDy) > threshold) {
                                    if (abs(totalDy) > abs(totalDx)) {
                                        if (totalDy < -threshold) {
                                            // Swipe Up -> Jump
                                            engine.inputJump()
                                            gestureFeedbackText = "SWIPE UP ➔ JUMP"
                                        } else if (totalDy > threshold) {
                                            // Swipe Down -> Parry / Shield
                                            engine.inputParry()
                                            gestureFeedbackText = "SWIPE DOWN ➔ PARRY"
                                        }
                                    } else {
                                        if (totalDx > threshold) {
                                            // Swipe Right -> Solar Dash Right
                                            engine.inputDirectionalDash(1f)
                                            gestureFeedbackText = "SWIPE RIGHT ➔ SOLAR DASH"
                                        } else if (totalDx < -threshold) {
                                            // Swipe Left -> Solar Dash Left
                                            engine.inputDirectionalDash(-1f)
                                            gestureFeedbackText = "SWIPE LEFT ➔ SOLAR DASH"
                                        }
                                    }
                                }
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            totalDx += dragAmount.x
                            totalDy += dragAmount.y
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                engine.inputCastSpell()
                                gestureFeedbackText = "DOUBLE TAP ➔ SOLAR SPELL"
                            },
                            onTap = {
                                engine.inputLightMeleeCombo()
                                gestureFeedbackText = "TAP ➔ LIGHT COMBO"
                            }
                        )
                    }
            )
        }

        // Gesture Action Toast Indicator
        AnimatedVisibility(
            visible = gestureFeedbackText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 70.dp)
        ) {
            gestureFeedbackText?.let { text ->
                Surface(
                    color = Color(0xDD141C17),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SolarGold),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = text,
                        color = SolarGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Edit Layout Top Control Bar
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { engine.cancelInput(); isEditLayoutMode = !isEditLayoutMode },
                shape = RoundedCornerShape(8.dp),
                color = if (isEditLayoutMode) SolarGold else Color(0xCC18201C),
                border = androidx.compose.foundation.BorderStroke(1.dp, SolarGold),
                modifier = Modifier.testTag("btn_toggle_custom_layout")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenWith,
                        contentDescription = "Edit Controller Layout",
                        tint = if (isEditLayoutMode) Color.Black else SolarGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEditLayoutMode) "DONE" else "LAYOUT",
                        color = if (isEditLayoutMode) Color.Black else SolarGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Layout Customization Tool Overlay Panel (if editing)
        if (isEditLayoutMode) {
            Surface(
                color = Color(0xEE141C17),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SolarGold),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DRAG BUTTON CLUSTERS TO CUSTOMIZE POSITIONS",
                        color = SolarGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Left-Handed Preset
                        OutlinedButton(
                            onClick = {
                                dpadDx = 220f
                                actionsDx = -220f
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Left-Handed", fontSize = 10.sp, color = Color.White)
                        }

                        // Default Preset
                        OutlinedButton(
                            onClick = {
                                dpadDx = 0f
                                dpadDy = 0f
                                actionsDx = 0f
                                actionsDy = 0f
                                scaleFactor = 1.0f
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Reset Default", fontSize = 10.sp, color = Color.White)
                        }

                        // Scale -
                        IconButton(
                            onClick = { scaleFactor = (scaleFactor - 0.1f).coerceAtLeast(0.7f) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Smaller", tint = SolarGold)
                        }

                        Text(
                            text = "${(scaleFactor * 100).roundToInt()}%",
                            color = Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )

                        // Scale +
                        IconButton(
                            onClick = { scaleFactor = (scaleFactor + 0.1f).coerceAtMost(1.5f) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Bigger", tint = SolarGold)
                        }

                        // Save Layout
                        Button(
                            onClick = {
                                onUpdateSettings(
                                    settings.copy(
                                        dpadOffsetX = dpadDx,
                                        dpadOffsetY = dpadDy,
                                        actionsOffsetX = actionsDx,
                                        actionsOffsetY = actionsDy,
                                        buttonScale = scaleFactor
                                    )
                                )
                                isEditLayoutMode = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = Color.Black),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("SAVE LAYOUT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. LEFT SIDE: Virtual D-Pad / Movement Cluster
        // Movement buttons remain available in gesture mode.
        run {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset { IntOffset(dpadDx.roundToInt(), dpadDy.roundToInt()) }
                    .scale(scaleFactor)
                    .padding(bottom = 16.dp, start = 16.dp)
                    .then(
                        if (isEditLayoutMode) {
                            Modifier
                                .border(1.5.dp, SolarGold, RoundedCornerShape(12.dp))
                                .background(Color(0x55FFD700), RoundedCornerShape(12.dp))
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        dpadDx += dragAmount.x
                                        dpadDy += dragAmount.y
                                    }
                                }
                        } else Modifier
                    )
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(4.dp)
                ) {
                    TouchActionButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        testTag = "btn_move_left",
                        color = SolarGold,
                        onPress = { if (!isEditLayoutMode) engine.inputMove(-1f) },
                        onRelease = { engine.releaseMove(-1f) }
                    )

                    TouchActionButton(
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        testTag = "btn_move_right",
                        color = SolarGold,
                        onPress = { if (!isEditLayoutMode) engine.inputMove(1f) },
                        onRelease = { if (!isEditLayoutMode) engine.inputMove(0f) }
                    )
                }
            }

            // 3. RIGHT SIDE: Action Buttons Cluster
            if (settings.controlMode != "GESTURES" || isEditLayoutMode) Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset { IntOffset(actionsDx.roundToInt(), actionsDy.roundToInt()) }
                    .scale(scaleFactor)
                    .padding(bottom = 16.dp, end = 16.dp)
                    .then(
                        if (isEditLayoutMode) {
                            Modifier
                                .border(1.5.dp, SolarGold, RoundedCornerShape(12.dp))
                                .background(Color(0x55FFD700), RoundedCornerShape(12.dp))
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        actionsDx += dragAmount.x
                                        actionsDy += dragAmount.y
                                    }
                                }
                        } else Modifier
                    )
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TouchActionButton(
                            icon = Icons.Default.Bolt,
                            testTag = "btn_heavy_thrust",
                            color = SunPlasmaOrange,
                            sizeDp = 50,
                            onPress = { if (!isEditLayoutMode) engine.inputHeavyChargedThrust() }
                        )
                        // Solar Dash
                        TouchActionButton(
                            icon = Icons.Default.FastForward,
                            testTag = "btn_solar_dash",
                            color = SolarGold,
                            sizeDp = 50,
                            onPress = { if (!isEditLayoutMode) engine.inputSolarDash() }
                        )

                        // Cast Spell
                        TouchActionButton(
                            icon = Icons.Default.AutoAwesome,
                            testTag = "btn_cast_spell",
                            color = StarCyan,
                            sizeDp = 56,
                            onPress = { if (!isEditLayoutMode) engine.inputCastSpell() }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Parry / Heavy Shield
                        TouchActionButton(
                            icon = Icons.Default.Shield,
                            testTag = "btn_parry",
                            color = SunPlasmaOrange,
                            sizeDp = 50,
                            onPress = { if (!isEditLayoutMode) engine.inputParry() }
                        )

                        // Light Melee Blade
                        TouchActionButton(
                            icon = Icons.Default.Hardware,
                            testTag = "btn_melee_blade",
                            color = SolarGold,
                            sizeDp = 56,
                            onPress = { if (!isEditLayoutMode) engine.inputLightMeleeCombo() }
                        )

                        // Jump
                        TouchActionButton(
                            icon = Icons.Default.ArrowUpward,
                            testTag = "btn_jump",
                            color = ChlorophyllGreen,
                            sizeDp = 54,
                            onPress = { if (!isEditLayoutMode) engine.inputJump() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TouchActionButton(
    icon: ImageVector,
    testTag: String,
    color: Color,
    sizeDp: Int = 54,
    onPress: () -> Unit,
    onRelease: (() -> Unit)? = null
) {
    val currentPress by rememberUpdatedState(onPress)
    val currentRelease by rememberUpdatedState(onRelease)
    Surface(
        shape = CircleShape,
        color = Color(0xCC18201C),
        border = androidx.compose.foundation.BorderStroke(2.dp, color),
        modifier = Modifier
            .size(sizeDp.dp)
            .testTag(testTag)
            .pointerInput(testTag) {
                detectTapGestures(onPress = {
                    currentPress()
                    try { tryAwaitRelease() } finally { currentRelease?.invoke() }
                })
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = testTag,
                tint = color,
                modifier = Modifier.size((sizeDp * 0.5f).dp)
            )
        }
    }
}
