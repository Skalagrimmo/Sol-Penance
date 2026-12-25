package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.engine.*
import com.example.game.OakGameEngine

@Composable
fun OakCanvasRenderer(
    engine: OakGameEngine,
    modifier: Modifier = Modifier,
    scalingMode: DisplayScalingMode = DisplayScalingMode.FIT_ASPECT_RATIO,
    enableCrtFilter: Boolean = false
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0E1311))
    ) {
        engine.renderTick // Observable invalidation, read in draw phase.
        val proj = UniversalScaleProjection(
            screenWidth = size.width,
            screenHeight = size.height,
            virtualWidth = 960f,
            virtualHeight = 540f,
            mode = scalingMode
        )

        val camX = engine.camera.x - engine.camera.getShakeOffsetX()
        val camY = engine.camera.y - engine.camera.getShakeOffsetY()

        // Apply Universal Screen Scale Transformation Matrix
        withTransform({
            translate(proj.offsetX, proj.offsetY)
            scale(proj.scaleX, proj.scaleY, Offset.Zero)
        }) {
            // Clip to virtual canvas viewport
            clipRect(0f, 0f, proj.virtualWidth, proj.virtualHeight) {
                // 1. Draw Parallax Solarpunk Background Spires
                drawSolarpunkParallaxBackground(camX, camY, proj.virtualWidth, proj.virtualHeight)

                // 2. Draw Tilemap (Culled to Viewport)
                drawTilemap(engine.tilemap, camX, camY, proj.virtualWidth, proj.virtualHeight)

                // 3. Draw Interactive Monoliths / Portals / Chests
                drawInteractables(engine.tilemap, camX, camY)

                // 4. Draw Particles (Behind entities)
                drawParticles(engine.particles, camX, camY)

                // 5. Draw Projectiles & Solar Rays
                drawProjectiles(engine.projectiles, camX, camY)

                // 6. Draw Enemies
                for (enemy in engine.enemies) {
                    if (enemy.active) {
                        drawEnemyEntity(enemy, camX, camY)
                    }
                }

                // 7. Draw Player Entity
                if (engine.player.health > 0f) {
                    drawPlayerEntity(engine.player, camX, camY)
                }

                // 8. CRT Solarpunk Matrix Scanlines (if enabled)
                if (enableCrtFilter) {
                    drawCrtScanlines(proj.virtualWidth, proj.virtualHeight)
                }
            }
        }

        // Draw Decorative Brass Borders if letterboxed
        if (proj.offsetX > 2f) {
            drawRect(color = Color(0xFF141C17), topLeft = Offset(0f, 0f), size = Size(proj.offsetX, size.height))
            drawRect(color = Color(0xFFB8860B), topLeft = Offset(proj.offsetX - 2f, 0f), size = Size(2f, size.height))
            drawRect(color = Color(0xFF141C17), topLeft = Offset(size.width - proj.offsetX, 0f), size = Size(proj.offsetX, size.height))
            drawRect(color = Color(0xFFB8860B), topLeft = Offset(size.width - proj.offsetX, 0f), size = Size(2f, size.height))
        }
        if (proj.offsetY > 2f) {
            drawRect(color = Color(0xFF141C17), topLeft = Offset(0f, 0f), size = Size(size.width, proj.offsetY))
            drawRect(color = Color(0xFFB8860B), topLeft = Offset(0f, proj.offsetY - 2f), size = Size(size.width, 2f))
            drawRect(color = Color(0xFF141C17), topLeft = Offset(0f, size.height - proj.offsetY), size = Size(size.width, proj.offsetY))
            drawRect(color = Color(0xFFB8860B), topLeft = Offset(0f, size.height - proj.offsetY), size = Size(size.width, 2f))
        }
    }
}

private fun DrawScope.drawSolarpunkParallaxBackground(camX: Float, camY: Float, vWidth: Float, vHeight: Float) {
    val bgShiftX = (camX * 0.2f) % 200f
    val bgShiftY = (camY * 0.2f) % 200f

    // Subtle golden sun ray gradients in background
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x33FFD700), Color(0x000E1311)),
            center = Offset(vWidth * 0.8f - bgShiftX, 100f - bgShiftY),
            radius = 600f
        )
    )

    // Distant Brass Spires silhouette
    val spireWidth = 120f
    var startX = -bgShiftX - spireWidth
    while (startX < vWidth + spireWidth) {
        drawRect(
            color = Color(0xFF141C17),
            topLeft = Offset(startX, vHeight * 0.4f),
            size = Size(spireWidth * 0.7f, vHeight * 0.6f)
        )
        // Spire rooftop dome
        drawCircle(
            color = Color(0xFF1B2820),
            radius = spireWidth * 0.35f,
            center = Offset(startX + spireWidth * 0.35f, vHeight * 0.4f)
        )
        startX += spireWidth * 1.8f
    }
}

private fun DrawScope.drawTilemap(tilemap: OakTilemap, camX: Float, camY: Float, vWidth: Float, vHeight: Float) {
    val tileSize = tilemap.tileSize
    val startCol = (camX / tileSize).toInt().coerceIn(0, tilemap.cols - 1)
    val endCol = ((camX + vWidth) / tileSize).toInt().coerceIn(0, tilemap.cols - 1)
    val startRow = (camY / tileSize).toInt().coerceIn(0, tilemap.rows - 1)
    val endRow = ((camY + vHeight) / tileSize).toInt().coerceIn(0, tilemap.rows - 1)

    for (r in startRow..endRow) {
        for (c in startCol..endCol) {
            val tileType = tilemap.getTile(c, r)
            if (tileType == OakTilemap.TILE_EMPTY) continue

            val px = c * tileSize - camX
            val py = r * tileSize - camY

            when (tileType) {
                OakTilemap.TILE_BRASS_WALL -> {
                    // Golden brass wall block with engraved border
                    drawRect(color = Color(0xFF2E2417), topLeft = Offset(px, py), size = Size(tileSize, tileSize))
                    drawRect(color = Color(0xFFB8860B), topLeft = Offset(px, py), size = Size(tileSize, tileSize), style = Stroke(2f))
                    drawCircle(color = Color(0xFFFFD700), radius = 2f, center = Offset(px + tileSize / 2f, py + tileSize / 2f))
                }
                OakTilemap.TILE_OVERGROWN_VINE -> {
                    // Overgrown green flora wall
                    drawRect(color = Color(0xFF047857), topLeft = Offset(px, py), size = Size(tileSize, tileSize))
                    drawCircle(color = Color(0xFF10B981), radius = 4f, center = Offset(px + 8f, py + 12f))
                    drawCircle(color = Color(0xFF34D399), radius = 3f, center = Offset(px + 22f, py + 20f))
                }
                OakTilemap.TILE_ONE_WAY_LEDGE -> {
                    // Brass jumpthrough ledge
                    drawRect(color = Color(0xFFB8860B), topLeft = Offset(px, py), size = Size(tileSize, 6f))
                }
                OakTilemap.TILE_SPIKE_HAZARD -> {
                    // Spire spikes
                    val path = Path().apply {
                        moveTo(px, py + tileSize)
                        lineTo(px + tileSize / 2f, py + 4f)
                        lineTo(px + tileSize, py + tileSize)
                        close()
                    }
                    drawPath(path, color = Color(0xFFFF5722))
                    drawPath(path, color = Color(0xFFFFD700), style = Stroke(1.5f))
                }
                OakTilemap.TILE_ENERGY_BARRIER -> {
                    // Glowing Laser Gate
                    drawRect(color = Color(0x66FF5722), topLeft = Offset(px + 12f, py), size = Size(8f, tileSize))
                    drawRect(color = Color(0xFFFFD700), topLeft = Offset(px + 14f, py), size = Size(4f, tileSize))
                }
                OakTilemap.TILE_PRISM_DOOR -> {
                    // Locked Crystal Door
                    drawRect(color = Color(0xFF00E5FF), topLeft = Offset(px, py), size = Size(tileSize, tileSize))
                    drawRect(color = Color.White, topLeft = Offset(px + 4f, py + 4f), size = Size(tileSize - 8f, tileSize - 8f), style = Stroke(2f))
                }
                OakTilemap.TILE_SUN_MIRROR -> {
                    // Sun Refractor
                    drawCircle(color = Color(0xFFFFD700), radius = tileSize / 2.5f, center = Offset(px + tileSize / 2f, py + tileSize / 2f))
                    drawCircle(color = Color.White, radius = tileSize / 4f, center = Offset(px + tileSize / 2f, py + tileSize / 2f), style = Stroke(2f))
                }
            }
        }
    }
}

private fun DrawScope.drawInteractables(tilemap: OakTilemap, camX: Float, camY: Float) {
    val tileSize = tilemap.tileSize
    for (r in 0 until tilemap.rows) {
        for (c in 0 until tilemap.cols) {
            val tileType = tilemap.getTile(c, r)
            val px = c * tileSize - camX
            val py = r * tileSize - camY

            if (tileType == OakTilemap.TILE_MONOLITH_ALTAR) {
                // Monolith Altar: Golden Obelisk wrapped in green energy
                drawRect(color = Color(0xFF2E2417), topLeft = Offset(px + 8f, py - 16f), size = Size(16f, 48f))
                drawRect(color = Color(0xFFFFD700), topLeft = Offset(px + 8f, py - 16f), size = Size(16f, 48f), style = Stroke(2f))
                drawCircle(color = Color(0xFF10B981), radius = 8f, center = Offset(px + 16f, py - 20f))
            } else if (tileType == OakTilemap.TILE_LORE_CHEST) {
                // Relic Chest
                drawRect(color = Color(0xFFB8860B), topLeft = Offset(px + 4f, py + 8f), size = Size(24f, 20f))
                drawCircle(color = Color(0xFFFFD700), radius = 4f, center = Offset(px + 16f, py + 18f))
            } else if (tileType == OakTilemap.TILE_ROOM_PORTAL) {
                // Archway Doorway
                drawRect(color = Color(0xAA00E5FF), topLeft = Offset(px + 4f, py - 16f), size = Size(24f, 48f))
            }
        }
    }
}

private fun DrawScope.drawParticles(particles: OakParticlePool, camX: Float, camY: Float) {
    for (i in 0 until particles.activeLimit) {
        val p = particles.pool[i]
        if (!p.active) continue

        val px = p.x - camX
        val py = p.y - camY

        drawCircle(
            color = Color(p.color).copy(alpha = p.alpha),
            radius = p.size,
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawProjectiles(projectiles: OakProjectilePool, camX: Float, camY: Float) {
    for (p in projectiles.pool) {
        if (!p.active) continue
        val px = p.x - camX
        val py = p.y - camY

        when (p.type) {
            ProjectileType.ENERGY_BLADE_SWOOSH -> {
                // Golden Arc Swipe
                drawCircle(color = Color(0xFFFFD700), radius = p.width / 2f, center = Offset(px, py))
                drawCircle(color = Color.White, radius = p.width / 3f, center = Offset(px, py))
            }
            ProjectileType.HEAVY_THRUST_BLADE -> {
                drawRect(color = Color(0xFFFF5722), topLeft = Offset(px - p.width / 2f, py - p.height / 2f), size = Size(p.width, p.height))
            }
            ProjectileType.SOLAR_BEAM_RAY -> {
                // Continuous beam line
                drawRect(color = Color(0xEEFFD700), topLeft = Offset(px - p.width / 2f, py - p.height / 2f), size = Size(p.width, p.height))
                drawRect(color = Color.White, topLeft = Offset(px - p.width / 2f, py - p.height / 4f), size = Size(p.width, p.height / 2f))
            }
            ProjectileType.STAR_SHARD_HOMING -> {
                drawCircle(color = Color(0xFF00E5FF), radius = 8f, center = Offset(px, py))
                drawCircle(color = Color.White, radius = 4f, center = Offset(px, py))
            }
            ProjectileType.SOL_NOVA_RING -> {
                drawCircle(color = Color(0xFFFF9800), radius = p.width / 2f, center = Offset(px, py), style = Stroke(4f))
            }
            ProjectileType.ENEMY_PLASMA_BALL -> {
                drawCircle(color = Color(0xFFFF5722), radius = 7f, center = Offset(px, py))
            }
            else -> {}
        }
    }
}

private fun DrawScope.drawPlayerEntity(player: OakEntity, camX: Float, camY: Float) {
    val px = player.x - camX
    val py = player.y - camY

    // Invincibility flashing
    if (player.invincibleTimer > 0f && (player.animTime * 20).toInt() % 2 == 0) return

    val bodyColor = if (player.isDashing) Color(0xFFFFD700) else Color(0xFFE2E8F0)
    val dirMult = if (player.facingRight) 1f else -1f

    // Mage Robe & Body
    drawRect(
        color = Color(0xFF1B2820),
        topLeft = Offset(px - player.width / 2f, py - player.height / 2f),
        size = Size(player.width, player.height)
    )
    // Brass Sun Armor Trim
    drawRect(
        color = Color(0xFFB8860B),
        topLeft = Offset(px - player.width / 2f, py - player.height / 2f + 8f),
        size = Size(player.width, 6f)
    )
    // Golden Energy Blade in Hand
    val bladeX = px + dirMult * 14f
    val bladeY = py - 4f
    drawRect(
        color = Color(0xFFFFD700),
        topLeft = Offset(bladeX - 3f, bladeY - 18f),
        size = Size(6f, 32f)
    )
    drawRect(
        color = Color.White,
        topLeft = Offset(bladeX - 1f, bladeY - 18f),
        size = Size(2f, 32f)
    )

    // Parry Aura Shield if active
    if (player.parryTimer > 0f) {
        drawCircle(color = Color(0x9900E5FF), radius = 26f, center = Offset(px, py))
        drawCircle(color = Color.White, radius = 26f, center = Offset(px, py), style = Stroke(2f))
    }
}

private fun DrawScope.drawEnemyEntity(enemy: OakEntity, camX: Float, camY: Float) {
    val px = enemy.x - camX
    val py = enemy.y - camY

    when (enemy.type) {
        EntityType.ENEMY_SENTRY -> {
            // Floating Sun Sentry
            drawCircle(color = Color(0xFFB8860B), radius = 16f, center = Offset(px, py))
            drawCircle(color = Color(0xFFFF5722), radius = 8f, center = Offset(px, py))
        }
        EntityType.ENEMY_CRAWLER -> {
            drawRect(color = Color(0xFF047857), topLeft = Offset(px - 14f, py - 10f), size = Size(28f, 20f))
        }
        EntityType.ENEMY_SHIELD_KNIGHT -> {
            // Brass Shield Knight
            drawRect(color = Color(0xFF2E2417), topLeft = Offset(px - 16f, py - 24f), size = Size(32f, 48f))
            // Massive Brass Shield in front
            val shieldX = px + (if (enemy.facingRight) 12f else -20f)
            drawRect(color = Color(0xFFB8860B), topLeft = Offset(shieldX, py - 22f), size = Size(8f, 44f))
        }
        EntityType.ENEMY_SPORE -> {
            drawCircle(color = Color(0xFF10B981), radius = 12f, center = Offset(px, py))
        }
        EntityType.BOSS_AETHELGARD -> {
            // Main Boss: Inquisitor Aethelgard
            drawRect(color = Color(0xFF4A1525), topLeft = Offset(px - 24f, py - 36f), size = Size(48f, 72f))
            drawRect(color = Color(0xFFFFD700), topLeft = Offset(px - 24f, py - 36f), size = Size(48f, 72f), style = Stroke(3f))
            drawCircle(color = Color(0xFFFF5722), radius = 14f, center = Offset(px, py - 18f))
        }
        else -> {}
    }

    // Health Bar overhead for enemies
    if (enemy.health < enemy.maxHealth && enemy.health > 0f) {
        val barW = 32f
        val pct = (enemy.health / enemy.maxHealth).coerceIn(0f, 1f)
        drawRect(color = Color.Black, topLeft = Offset(px - barW / 2f, py - enemy.height / 2f - 10f), size = Size(barW, 4f))
        drawRect(color = Color(0xFFFF5722), topLeft = Offset(px - barW / 2f, py - enemy.height / 2f - 10f), size = Size(barW * pct, 4f))
    }
}

private fun DrawScope.drawCrtScanlines(vWidth: Float, vHeight: Float) {
    var y = 0f
    while (y < vHeight) {
        drawRect(color = Color(0x22000000), topLeft = Offset(0f, y), size = Size(vWidth, 2f))
        y += 6f
    }
}
