package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.EntityType
import com.example.engine.ProjectileType
import com.example.game.OakGameEngine
import com.example.ui.theme.*

@Composable
fun GameHud(
    engine: OakGameEngine,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    engine.hudTick // Observable snapshots at a lower refresh rate than the canvas.
    val player = engine.player
    val boss = engine.enemies.find { it.type == EntityType.BOSS_AETHELGARD && it.active }

    Box(modifier = modifier.fillMaxSize()) {
        // TOP LEFT: Player Sol-Stats HUD
        Column(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopStart)
                .background(Color(0xCC0E1311), RoundedCornerShape(12.dp))
                .border(1.dp, BrassBronze, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "SUN-WEAVER MAGE",
                color = SolarGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Health Bar (Verdant Blood Vessel)
            val hpPct = (player.health / player.maxHealth).coerceIn(0f, 1f)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Health",
                    tint = ChlorophyllGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1B2820))
                        .border(1.dp, ChlorophyllGreen, RoundedCornerShape(6.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(hpPct)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ChlorophyllDark, ChlorophyllGreen)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${player.health.toInt()}/${player.maxHealth.toInt()}",
                    color = Color.White,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Lux Energy Bar (Mana)
            val luxPct = (player.lux / player.maxLux).coerceIn(0f, 1f)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Lux",
                    tint = SolarGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF2E2417))
                        .border(1.dp, SolarGold, RoundedCornerShape(5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(luxPct)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SolarGoldDark, SolarGold)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${player.lux.toInt()}/${player.maxLux.toInt()}",
                    color = SolarGold,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Heat Gauge (Overcharge Risk)
            val heatPct = (player.heat / player.maxHeat).coerceIn(0f, 1f)
            val heatColor = if (heatPct > 0.8f) SunPlasmaOrange else SolarAmber
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = "Heat",
                    tint = heatColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF221111))
                        .border(1.dp, heatColor, RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(heatPct)
                            .background(heatColor)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (heatPct > 0.8f) "OVERHEAT!" else "${(heatPct * 100).toInt()}%",
                    color = heatColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // TOP RIGHT: Performance Metrics & Pause Button
        Row(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Low Hardware Performance Badge
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .background(Color(0xCC0E1311), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "FPS: ${engine.fps} (${engine.frameTimeMs.toInt()}ms)",
                    color = SolarGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${engine.performanceTier} | P:${engine.particles.activeLimit}",
                    color = ChlorophyllGreen,
                    fontSize = 9.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onPauseClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(BrassDark, CircleShape)
                    .border(1.dp, SolarGold, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pause",
                    tint = SolarGold
                )
            }
        }

        // CENTER TOP: Solarpunk Banner Message Toast
        AnimatedVisibility(
            visible = engine.bannerMessageTimer > 0f,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 58.dp)
                .widthIn(max = 240.dp)
        ) {
            Surface(
                color = Color(0xEE18201C),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SolarGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Banner",
                        tint = SolarGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = engine.currentBannerMessage,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // CENTER TOP (If Boss Active): Grand Boss Health Bar
        if (boss != null) {
            val bossPct = (boss.health / boss.maxHealth).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 105.dp)
                    .fillMaxWidth(0.6f)
                    .background(Color(0xDD0E1311), RoundedCornerShape(8.dp))
                    .border(1.dp, SunPlasmaOrange, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = boss.customLabel.ifEmpty { "INQUISITOR AETHELGARD" },
                    color = SunPlasmaOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF331111))
                        .border(1.dp, SunPlasmaOrange, RoundedCornerShape(5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(bossPct)
                            .background(SunPlasmaOrange)
                    )
                }
            }
        }

        // BOTTOM CENTER: Active Spell Switcher HUD
        Box(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.BottomCenter)
                .clickable { engine.switchNextSpell() }
                .background(Color(0xCC0E1311), CircleShape)
                .border(2.dp, StarCyan, CircleShape)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            val spellIcon = when (engine.activeSpell) {
                ProjectileType.STAR_SHARD_HOMING -> Icons.Default.AutoAwesome
                ProjectileType.SOLAR_BEAM_RAY -> Icons.Default.WbSunny
                ProjectileType.SOL_NOVA_RING -> Icons.Default.RadioButtonChecked
                else -> Icons.Default.FlashOn
            }
            Icon(
                imageVector = spellIcon,
                contentDescription = "Active Spell",
                tint = StarCyan,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
