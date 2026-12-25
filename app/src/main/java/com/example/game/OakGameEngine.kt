package com.example.game

import com.example.data.local.SaveSlotEntity
import com.example.engine.*
import com.example.engine.ecs.*
import com.example.game.world.OakWorldManager
import androidx.compose.runtime.*
import com.example.korge.core.KorGeInputEvent

class OakGameEngine(
    val worldManager: OakWorldManager = OakWorldManager()
) {
    // KorGE Coroutine Stack Core Engine
    private val pendingInputs = ArrayDeque<KorGeInputEvent>()
    private var moveDirection = 0f
    private var wallJumpTimer = 0f
    var renderTick by mutableLongStateOf(0L)
        private set
    var hudTick by mutableLongStateOf(0L)
        private set
    private val collectedRelics = mutableSetOf<String>()
    private var checkpointRoom = "ROOM_VERDANT_CANOPY_1"
    private var lastInteractId = ""
    private var checkpointSave = false
    private var customSpawnX = 120f
    private var customSpawnY = 160f
    fun consumeCheckpointSave(): Boolean = checkpointSave.also { checkpointSave = false }
    fun publishFrame(refreshHud: Boolean = false) { renderTick++; if (refreshHud) hudTick++ }
    fun cancelInput() { pendingInputs.clear(); moveDirection = 0f; player.vx = 0f; player.isDashing = false; player.dashTimer = 0f; wallJumpTimer = 0f }
    private fun queue(event: KorGeInputEvent) { if (pendingInputs.size < 32) pendingInputs.addLast(event) }

    // ECS Engine Core
    val ecsWorld = EcsWorld()
    val ecsPhysicsSystem = PhysicsSystem(ecsWorld, OakPhysics())
    val ecsCombatSystem = CombatSystem(ecsWorld)

    // Engine Core
    var tilemap: OakTilemap = worldManager.buildTilemapForRoom("ROOM_VERDANT_CANOPY_1")
    val camera = OakCamera()
    val physics = OakPhysics()
    val particles = OakParticlePool(capacity = 150)
    val projectiles = OakProjectilePool(capacity = 60)

    // Player & Entities
    val player = OakEntity(id = "player", type = EntityType.PLAYER, x = 120f, y = 480f)
    val enemies = mutableListOf<OakEntity>()

    // Current State
    var currentRoomId: String = "ROOM_VERDANT_CANOPY_1"
    var activeSpell: ProjectileType = ProjectileType.STAR_SHARD_HOMING
    var currentSlotId: Int = 1

    // Game Flow Flags
    var isGameOver by mutableStateOf(false)
    var isVictory by mutableStateOf(false)
    var currentBannerMessage: String = "Welcome, Sun-Weaver. Seek the Zenith Spire."
    var bannerMessageTimer: Float = 4f

    // Performance Profiling
    var fps: Int = 60
    var frameTimeMs: Float = 16.6f
    var targetFps: Int = 30
    var maxParticlesConfig: Int = 40
    var performanceTier: String = "ARMHF 2012 ULTRA-LOW"

    init {
        loadRoom("ROOM_VERDANT_CANOPY_1", 120f, 480f)

    }

    private fun processPendingInputs() {
        while (true) {
            val event = pendingInputs.removeFirstOrNull() ?: break
            when (event) {
                is KorGeInputEvent.Move -> if (event.directionX != 0f) player.facingRight = event.directionX > 0f
                is KorGeInputEvent.Jump -> executeJump()
                is KorGeInputEvent.SolarDash -> executeSolarDash()
                is KorGeInputEvent.LightMeleeCombo -> executeLightMeleeCombo()
                is KorGeInputEvent.HeavyChargedThrust -> executeHeavyChargedThrust()
                is KorGeInputEvent.Parry -> executeParry()
                is KorGeInputEvent.CastSpell -> executeCastSpell()
                is KorGeInputEvent.SwitchSpell -> executeSwitchNextSpell()
            }
        }
    }

    fun loadSaveSlot(saveSlot: SaveSlotEntity) {
        isGameOver = false; isVictory = false
        checkpointSave = false
        collectedRelics.clear()
        if (saveSlot.unlockedSolarDash) collectedRelics.add("RELIC_ROSARY")
        if (saveSlot.unlockedWallCling) collectedRelics.add("RELIC_VINE_SIGIL")
        if (saveSlot.unlockedStarSight) collectedRelics.add("RELIC_PRISM_CORE")
        if (saveSlot.unlockedBeamPhase || saveSlot.maxHealth > 100f) collectedRelics.add("SCRIPTURE_I")
        checkpointRoom = saveSlot.activatedMonoliths.removePrefix("MONOLITH_").takeIf { worldManager.rooms.containsKey(it) } ?: "ROOM_VERDANT_CANOPY_1"
        currentSlotId = saveSlot.slotId
        player.heat = 0f
        player.health = if (saveSlot.currentHealth > 0f) saveSlot.currentHealth.coerceAtMost(saveSlot.maxHealth) else saveSlot.maxHealth
        player.maxHealth = saveSlot.maxHealth
        player.lux = saveSlot.currentLux
        player.maxLux = saveSlot.maxLux
        player.unlockedSolarDash = saveSlot.unlockedSolarDash
        player.unlockedWallCling = saveSlot.unlockedWallCling
        player.unlockedBeamPhase = saveSlot.unlockedBeamPhase || "SCRIPTURE_I" in collectedRelics
        player.unlockedStarSight = saveSlot.unlockedStarSight
        loadRoom(saveSlot.currentRoomId.takeIf { worldManager.rooms.containsKey(it) } ?: "ROOM_VERDANT_CANOPY_1", saveSlot.playerX, saveSlot.playerY)
    }

    fun toSaveSlotEntity(): SaveSlotEntity {
        return SaveSlotEntity(
            slotId = currentSlotId,
            currentHealth = player.health,
            maxHealth = player.maxHealth,
            currentLux = player.lux,
            maxLux = player.maxLux,
            currentRoomId = currentRoomId,
            playerX = player.x,
            playerY = player.y,
            unlockedSolarDash = player.unlockedSolarDash,
            unlockedWallCling = player.unlockedWallCling,
            unlockedBeamPhase = player.unlockedBeamPhase,
            unlockedStarSight = player.unlockedStarSight,
            equippedRelics = collectedRelics.joinToString(","),
            activatedMonoliths = "MONOLITH_$checkpointRoom"
        )
    }

    fun loadRoom(roomId: String, spawnX: Float, spawnY: Float) {
        currentRoomId = roomId
        tilemap = worldManager.buildTilemapForRoom(roomId)
        player.x = spawnX.takeIf { it.isFinite() }?.coerceIn(48f, tilemap.cols * tilemap.tileSize - 48f) ?: 120f
        player.y = spawnY.takeIf { it.isFinite() }?.coerceIn(52f, 524f) ?: 480f
        resetTransient()
        for ((index, id) in tilemap.interactables.toMap()) {
            if (id in collectedRelics) tilemap.setTile(index % tilemap.cols, index / tilemap.cols, OakTilemap.TILE_EMPTY)
        }
        if (player.unlockedBeamPhase) for (i in tilemap.tiles.indices) {
            if (tilemap.tiles[i] == OakTilemap.TILE_PRISM_DOOR) tilemap.tiles[i] = OakTilemap.TILE_EMPTY
        }

        enemies.clear()
        enemies.addAll(worldManager.spawnEntitiesForRoom(roomId))

        // Attach entities to ECS World
        ecsWorld.clear()
        player.attachToEcsWorld(ecsWorld)
        enemies.forEach { it.attachToEcsWorld(ecsWorld) }

        projectiles.clear()
        particles.clear()

        // Set Camera Bounds
        camera.minX = 0f
        camera.minY = 0f
        camera.maxX = tilemap.cols * tilemap.tileSize
        camera.maxY = tilemap.rows * tilemap.tileSize

        val roomName = worldManager.rooms[roomId]?.name ?: "Sol Spire"
        camera.update(1f, player.x, player.y)
        showBanner("Entering: $roomName")
        publishFrame(true)
    }

    fun loadCustomLevelMap(
        tilemap: OakTilemap,
        customEntities: List<OakEntity>,
        playerSpawnX: Float,
        playerSpawnY: Float
    ) {
        isGameOver = false; isVictory = false
        player.health = player.maxHealth; player.lux = player.maxLux
        currentRoomId = "CUSTOM_LEVEL"
        this.tilemap = tilemap

        customSpawnX = playerSpawnX; customSpawnY = playerSpawnY
        player.x = playerSpawnX
        player.y = playerSpawnY
        resetTransient()

        enemies.clear()
        enemies.addAll(customEntities)

        ecsWorld.clear()
        player.attachToEcsWorld(ecsWorld)
        enemies.forEach { it.attachToEcsWorld(ecsWorld) }

        projectiles.clear()
        particles.clear()

        camera.minX = 0f
        camera.minY = 0f
        camera.maxX = tilemap.cols * tilemap.tileSize
        camera.maxY = tilemap.rows * tilemap.tileSize

        camera.update(1f, player.x, player.y)
        showBanner("Playtesting Custom Spire Level!")
        publishFrame(true)
    }

    private fun resetTransient() {
        cancelInput(); lastInteractId = ""; player.vy = 0f
        player.active = true; player.isGrounded = false; player.isWallSliding = false; player.isClimbingVine = false
        player.isTouchingWallLeft = false; player.isTouchingWallRight = false
        player.invincibleTimer = 0f; player.parryTimer = 0f; player.attackTimer = 0f; player.staggerTimer = 0f
        player.animState = PlayerAnimState.IDLE; player.updateHitbox()
        camera.shakeTimer = 0f; camera.shakeIntensity = 0f
    }

    fun showBanner(msg: String, duration: Float = 3.5f) {
        currentBannerMessage = msg
        bannerMessageTimer = duration
    }

    // --- CONTROLS INPUT API (KorGE Coroutine Dispatching) ---

    fun inputMove(directionX: Float) {
        moveDirection = directionX.coerceIn(-1f, 1f)
        if (directionX != 0f) player.facingRight = directionX > 0f
    }

    fun releaseMove(direction: Float) { if (moveDirection == direction) inputMove(0f) }

    fun inputJump() {
        queue(KorGeInputEvent.Jump)
    }

    fun inputDirectionalDash(direction: Float) { queue(KorGeInputEvent.Move(direction)); queue(KorGeInputEvent.SolarDash) }

    fun inputSolarDash() {
        queue(KorGeInputEvent.SolarDash)
    }

    fun inputLightMeleeCombo() {
        queue(KorGeInputEvent.LightMeleeCombo)
    }

    fun inputHeavyChargedThrust() {
        queue(KorGeInputEvent.HeavyChargedThrust)
    }

    fun inputParry() {
        queue(KorGeInputEvent.Parry)
    }

    fun inputCastSpell() {
        queue(KorGeInputEvent.CastSpell)
    }

    fun switchNextSpell() {
        queue(KorGeInputEvent.SwitchSpell)
    }

    // --- COROUTINE EXECUTORS ---

    private fun executeMove(directionX: Float) {
        if (player.staggerTimer > 0f || player.health <= 0f) { if (!player.isDashing) player.vx = 0f; return }
        if (player.isDashing || wallJumpTimer > 0f) return

        val moveSpeed = 160f
        player.vx = directionX * moveSpeed
        if (directionX > 0f) player.facingRight = true
        else if (directionX < 0f) player.facingRight = false

        if (player.isGrounded && directionX != 0f && player.attackTimer <= 0f) {
            player.animState = PlayerAnimState.RUN
            // Footstep particles
            if (Math.random() < 0.2) {
                particles.emit(
                    player.x, player.y + player.height / 2f,
                    -directionX * 20f, -10f,
                    size = 3f, life = 0.3f, color = 0xFF8B5A2B, type = ParticleType.BRASS_DUST
                )
            }
        } else if (player.isGrounded && directionX == 0f && player.attackTimer <= 0f) {
            player.animState = PlayerAnimState.IDLE
        }
    }

    private fun executeJump() {
        if (player.staggerTimer > 0f || player.health <= 0f) return

        if (player.isGrounded) {
            player.vy = -380f
            player.isGrounded = false
            player.animState = PlayerAnimState.JUMP
            particles.emitBurst(player.x, player.y + player.height / 2f, count = 6, speed = 40f, color = 0xFFFFD700)
        } else if (player.isWallSliding && (player.unlockedWallCling || player.isClimbingVine)) {
            // Wall Jump
            wallJumpTimer = 0.18f
            player.vy = -360f
            player.vx = if (player.isTouchingWallLeft) 220f else -220f
            player.facingRight = player.isTouchingWallLeft
            player.animState = PlayerAnimState.JUMP
            particles.emitBurst(player.x, player.y, count = 8, speed = 60f, color = 0xFF10B981)
        }
    }

    private fun executeSolarDash() {
        if (player.health <= 0f || player.staggerTimer > 0f) return
        if (!player.unlockedSolarDash) {
            showBanner("Solar Dash is Locked! Find the Sun Artifact.")
            return
        }
        if (player.dashTimer > 0f || player.lux < 10f) return

        player.lux -= 10f
        player.isDashing = true
        player.dashTimer = 0.25f
        player.invincibleTimer = 0.3f
        val dashDir = if (player.facingRight) 1f else -1f
        player.vx = dashDir * 480f
        player.vy = 0f
        player.animState = PlayerAnimState.DASH

        particles.emitBurst(player.x, player.y, count = 12, speed = 120f, color = 0xFFFFD700, type = ParticleType.SOLAR_SPARK)
        camera.addShake(intensity = 3f, duration = 0.15f)
    }

    private fun executeLightMeleeCombo() {
        if (player.attackTimer > 0f) return
        player.attackTimer = 0.35f

        val currentCombo = when (player.animState) {
            PlayerAnimState.MELEE_COMBO_1 -> PlayerAnimState.MELEE_COMBO_2
            PlayerAnimState.MELEE_COMBO_2 -> PlayerAnimState.MELEE_COMBO_3
            else -> PlayerAnimState.MELEE_COMBO_1
        }
        player.animState = currentCombo

        val offsetDir = if (player.facingRight) 1f else -1f
        val hitX = player.x + offsetDir * 28f
        val hitY = player.y

        val damage = when (currentCombo) {
            PlayerAnimState.MELEE_COMBO_3 -> 35f
            else -> 20f
        }

        // Spawn Melee Energy Blade Hitbox
        projectiles.spawn(
            x = hitX,
            y = hitY,
            vx = offsetDir * 40f,
            vy = 0f,
            width = 36f,
            height = 36f,
            damage = damage,
            life = 0.15f,
            isFriendly = true,
            type = ProjectileType.ENERGY_BLADE_SWOOSH
        )

        particles.emitBurst(hitX, hitY, count = 8, speed = 80f, color = 0xFFFFD700, type = ParticleType.ENERGY_BLADE_SWOOSH)
    }

    private fun executeHeavyChargedThrust() {
        if (player.attackTimer > 0f) return
        player.attackTimer = 0.6f
        player.animState = PlayerAnimState.HEAVY_THRUST

        val offsetDir = if (player.facingRight) 1f else -1f
        val hitX = player.x + offsetDir * 36f

        projectiles.spawn(
            x = hitX,
            y = player.y,
            vx = offsetDir * 80f,
            vy = 0f,
            width = 48f,
            height = 24f,
            damage = 50f, // Heavy shield breaker
            life = 0.25f,
            isFriendly = true,
            type = ProjectileType.HEAVY_THRUST_BLADE
        )

        particles.emitBurst(hitX, player.y, count = 14, speed = 140f, color = 0xFFFF5722, type = ParticleType.SOLAR_SPARK)
        camera.addShake(intensity = 6f, duration = 0.2f)
    }

    private fun executeParry() {
        if (player.parryTimer > 0f) return
        player.parryTimer = 0.35f // 350ms parry window
        player.animState = PlayerAnimState.PARRY_ACTIVE

        particles.emitBurst(player.x, player.y, count = 8, speed = 50f, color = 0xFF00E5FF)
    }

    private fun executeCastSpell() {
        if (player.lux < 15f) {
            showBanner("Lux Energy Depleted!")
            return
        }
        if (player.heat > 85f) {
            showBanner("Overheated! Sol Core Needs Cooling.")
            return
        }

        player.lux -= 15f
        player.heat += 22f

        val offsetDir = if (player.facingRight) 1f else -1f

        when (activeSpell) {
            ProjectileType.SOLAR_BEAM_RAY -> {
                player.animState = PlayerAnimState.CAST_BEAM
                // Continuous beam projectile
                projectiles.spawn(
                    x = player.x + offsetDir * 20f,
                    y = player.y,
                    vx = offsetDir * 550f,
                    vy = 0f,
                    width = 28f,
                    height = 20f,
                    damage = 40f,
                    life = 0.8f,
                    isFriendly = true,
                    type = ProjectileType.SOLAR_BEAM_RAY
                )
                particles.emitBurst(player.x, player.y, count = 10, speed = 100f, color = 0xFFFFD700, type = ParticleType.BEAM_PLASMA)
                camera.addShake(intensity = 4f, duration = 0.2f)
            }
            ProjectileType.STAR_SHARD_HOMING -> {
                player.animState = PlayerAnimState.CAST_STAR_BURST
                // Spawn 3 homing star shards
                for (i in -1..1) {
                    projectiles.spawn(
                        x = player.x + offsetDir * 16f,
                        y = player.y + i * 12f,
                        vx = offsetDir * 240f,
                        vy = i * 60f,
                        width = 16f,
                        height = 16f,
                        damage = 22f,
                        life = 1.8f,
                        isFriendly = true,
                        type = ProjectileType.STAR_SHARD_HOMING
                    )
                }
                particles.emitBurst(player.x, player.y, count = 12, speed = 90f, color = 0xFF00E5FF, type = ParticleType.STAR_SHARD_GLOW)
            }
            ProjectileType.SOL_NOVA_RING -> {
                player.animState = PlayerAnimState.CAST_SOL_NOVA
                projectiles.spawn(
                    x = player.x,
                    y = player.y,
                    vx = 0f,
                    vy = 0f,
                    width = 40f,
                    height = 40f,
                    damage = 60f,
                    life = 0.4f,
                    isFriendly = true,
                    type = ProjectileType.SOL_NOVA_RING
                )
                camera.addShake(intensity = 8f, duration = 0.3f)
            }
            else -> {}
        }
    }

    private fun executeSwitchNextSpell() {
        activeSpell = when (activeSpell) {
            ProjectileType.STAR_SHARD_HOMING -> ProjectileType.SOLAR_BEAM_RAY
            ProjectileType.SOLAR_BEAM_RAY -> ProjectileType.SOL_NOVA_RING
            else -> ProjectileType.STAR_SHARD_HOMING
        }
        val name = when (activeSpell) {
            ProjectileType.STAR_SHARD_HOMING -> "Star Shards (Homing)"
            ProjectileType.SOLAR_BEAM_RAY -> "Beam of Helios"
            ProjectileType.SOL_NOVA_RING -> "Sol Nova (Shockwave)"
            else -> "Spell"
        }
        showBanner("Equipped Spell: $name", 2f)
    }

    // --- MAIN UPDATE TICK ---

    fun update(dt: Float) {
        if (isGameOver || isVictory || !dt.isFinite() || dt <= 0f) return
        wallJumpTimer = (wallJumpTimer - dt).coerceAtLeast(0f)
        if (particles.activeLimit != maxParticlesConfig.coerceIn(0, particles.pool.size)) particles.activeLimit = maxParticlesConfig
        processPendingInputs()
        executeMove(moveDirection)

        if (bannerMessageTimer > 0f) {
            bannerMessageTimer -= dt
        }

        // Lux Natural Regen
        if (player.lux < player.maxLux) {
            player.lux += 6f * dt
            if (player.lux > player.maxLux) player.lux = player.maxLux
        }

        // Single authoritative gameplay tick: do not decrement timers in ECS again.
        player.updateTimers(dt)
        physics.updateEntityPhysics(player, tilemap, dt)

        // Find nearest active enemy for homing projectiles
        val nearestEnemy = enemies.asSequence().filter { it.active }.minByOrNull {
            val dx = it.x - player.x
            val dy = it.y - player.y
            dx * dx + dy * dy
        }

        // Update Projectiles & Particles
        projectiles.update(dt, particles, nearestEnemy, tilemap)
        particles.update(dt)

        // Update Camera
        camera.update(dt, player.x, player.y)

        // Check Hazards on Player (Spikes, Laser Gate)
        val col = (player.x / tilemap.tileSize).toInt()
        val row = (player.y / tilemap.tileSize).toInt()

        if (tilemap.isHazard(col, row) || tilemap.isHazard(col, ((player.hitbox.bottom + 1f) / tilemap.tileSize).toInt())) {
            if (player.takeDamage(20f)) {
                camera.addShake(8f, 0.3f)
                particles.emitBurst(player.x, player.y, 10, 90f, color = 0xFFFF5722)
            }
        }

        if (tilemap.getTile(col, row) == OakTilemap.TILE_ENERGY_BARRIER && !player.isDashing && !player.unlockedBeamPhase) {
            if (player.takeDamage(25f)) {
                showBanner("Barrier Burning! Use Solar Dash to Phase Through.")
                camera.addShake(10f, 0.35f)
            }
        }

        // Check Interactor Portals / Save Monoliths / Chests
        val interactId = tilemap.getInteractId(col, row)
        if (interactId != lastInteractId && interactId.isNotEmpty()) {
            lastInteractId = interactId
            if (interactId.startsWith("MONOLITH_")) {
                checkpointRoom = currentRoomId
                checkpointSave = true
                player.health = player.maxHealth
                player.lux = player.maxLux
                player.heat = 0f
                showBanner("Consecrated Sol Monolith! Life & Lux Restored.")
            } else if (interactId.startsWith("ROOM_")) {
                // Portal transition
                val portal = worldManager.rooms[currentRoomId]?.portals?.find { it.targetRoomId == interactId }
                if (portal != null) {
                    loadRoom(portal.targetRoomId, portal.spawnX, portal.spawnY)
                    return
                }
            } else if (interactId.startsWith("RELIC_") || interactId.startsWith("SCRIPTURE_")) {
                tilemap.setTile(col, row, OakTilemap.TILE_EMPTY)
                if (!collectedRelics.add(interactId)) return
                checkpointSave = true
                when (interactId) {
                    "RELIC_ROSARY" -> {
                        player.unlockedSolarDash = true
                        showBanner("Discovered: Rosary of Chlorophyll! Unlocked Solar Dash.")
                    }
                    "RELIC_VINE_SIGIL" -> {
                        player.unlockedWallCling = true
                        showBanner("Discovered: Vine Sigil! Wall Cling unlocked.")
                    }
                    "RELIC_PRISM_CORE" -> {
                        player.unlockedStarSight = true
                        showBanner("Discovered: Fractured Prism Key! Unlocked Star Beam Sight.")
                    }
                    "SCRIPTURE_I" -> {
                        player.unlockedBeamPhase = true
                        for (i in tilemap.tiles.indices) if (tilemap.tiles[i] == OakTilemap.TILE_PRISM_DOOR) tilemap.tiles[i] = OakTilemap.TILE_EMPTY
                        player.maxHealth += 20f
                        player.health = player.maxHealth
                        showBanner("Discovered: Canon of Overgrowth! +20 Max Health.")
                    }
                }
            }
        }

        if (interactId.isEmpty()) lastInteractId = ""

        // Update Enemies & Enemy AI
        for (enemy in enemies) {
            if (!enemy.active) continue
            enemy.updateTimers(dt)
            updateEnemyAI(enemy, dt)
            physics.updateEntityPhysics(enemy, tilemap, dt)

            // Player - Enemy Collision & Parry Logic
            if (enemy.hitbox.intersects(player.hitbox)) {
                if (player.parryTimer > 0f) {
                    // PARRY TRIGGERED!
                    player.parryTimer = 0f
                    player.animState = PlayerAnimState.PARRY_EXECUTE
                    enemy.takeDamage(80f)
                    player.lux = (player.lux + 40f).coerceAtMost(player.maxLux)
                    camera.addShake(12f, 0.4f)
                    particles.emitBurst(player.x, player.y, count = 20, speed = 200f, color = 0xFFFFD700)
                    showBanner("PARRY EXECUTION STRIKE!")
                } else if (!player.isDashing) {
                    if (player.takeDamage(15f)) {
                        camera.addShake(6f, 0.2f)
                    }
                }
            }
        }

        // Projectile - Entity Collisions
        for (proj in projectiles.pool) {
            if (!proj.active) continue

            if (proj.isFriendly) {
                // Collide against active enemies
                for (enemy in enemies) {
                    if (enemy.active && proj.hitbox.intersects(enemy.hitbox) && lineClear(if (proj.type == ProjectileType.ENERGY_BLADE_SWOOSH || proj.type == ProjectileType.HEAVY_THRUST_BLADE) player.x else proj.x, proj.y, enemy.x, enemy.y) && proj.hitEnemyIds.add(enemy.id)) {
                        val isHeavy = proj.type == ProjectileType.HEAVY_THRUST_BLADE
                        if (enemy.type == EntityType.ENEMY_SHIELD_KNIGHT && !isHeavy && enemy.facingRight != (proj.vx > 0)) {
                            // Shield Blocked!
                            particles.emitBurst(proj.x, proj.y, 6, 60f, color = 0xFFB8860B)
                            showBanner("Shield Blocked! Use Heavy Charged Thrust.")
                        } else {
                            enemy.takeDamage(proj.damage)
                            particles.emitBurst(proj.x, proj.y, 8, 80f, color = 0xFFFFD700)
                            if (enemy.health <= 0f) {
                                enemy.active = false
                                particles.emitBurst(enemy.x, enemy.y, 20, 150f, color = 0xFF10B981)
                                if (enemy.type == EntityType.BOSS_AETHELGARD) {
                                    isVictory = true
                                    showBanner("SOL PENANCE EXPIATED! INQUISITOR AETHELGARD DEFEATED.")
                                }
                            }
                        }
                        if (proj.type != ProjectileType.SOLAR_BEAM_RAY && proj.type != ProjectileType.SOL_NOVA_RING) {
                            proj.active = false
                            break
                        }
                    }
                }
            } else {
                // Enemy projectile hitting player
                if (proj.hitbox.intersects(player.hitbox)) {
                    if (player.parryTimer > 0f) {
                        // Reflect Projectile!
                        proj.isFriendly = true
                        proj.vx = -proj.vx * 1.5f
                        proj.vy = -proj.vy * 1.5f
                        particles.emitBurst(proj.x, proj.y, 10, 120f, color = 0xFF00E5FF)
                        showBanner("PRISM DEFLECT!")
                    } else if (!player.isDashing) {
                        if (player.takeDamage(proj.damage)) {
                            proj.active = false
                            camera.addShake(6f, 0.2f)
                        }
                    }
                }
            }
        }

        for (enemy in enemies) if (enemy.active && enemy.health <= 0f) {
            enemy.active = false
            if (enemy.type == EntityType.BOSS_AETHELGARD) isVictory = true
        }
        player.syncToEcs(); enemies.forEach { it.syncToEcs() }
        // Check Player Death
        if (player.health <= 0f) {
            player.animState = PlayerAnimState.DEAD
            isVictory = false
            isGameOver = true
            showBanner("YOUR SOL-PENANCE HAS FAILED. Press Respawn.")
        }
    }

    private fun lineClear(x: Float, y: Float, endX: Float, endY: Float): Boolean {
        val dx = endX - x; val dy = endY - y
        val distance = kotlin.math.sqrt(dx * dx + dy * dy)
        return distance < 1f || tilemap.raycastSolid(x, y, dx / distance, dy / distance, distance) >= distance
    }

    private fun updateEnemyAI(enemy: OakEntity, dt: Float) {
        val dx = player.x - enemy.x
        val dy = player.y - enemy.y
        val dist = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()

        when (enemy.type) {
            EntityType.ENEMY_SENTRY -> {
                // Ranged Solar Shooter
                if (dist < 300f) {
                    enemy.facingRight = dx > 0
                    if (enemy.attackTimer <= 0f) {
                        enemy.attackTimer = 2.2f
                        val offsetDir = if (enemy.facingRight) 1f else -1f
                        projectiles.spawn(
                            x = enemy.x + offsetDir * 16f,
                            y = enemy.y,
                            vx = offsetDir * 200f,
                            vy = 0f,
                            width = 14f,
                            height = 14f,
                            damage = 15f,
                            life = 2.5f,
                            isFriendly = false,
                            type = ProjectileType.ENEMY_PLASMA_BALL
                        )
                    }
                }
            }
            EntityType.ENEMY_CRAWLER -> {
                // Fast Vine Melee
                if (dist < 220f) {
                    enemy.facingRight = dx > 0
                    enemy.vx = (if (dx > 0) 120f else -120f)
                } else {
                    enemy.vx = 0f
                }
            }
            EntityType.ENEMY_SHIELD_KNIGHT -> {
                // Slow armored shield knight
                if (dist < 250f) {
                    enemy.facingRight = dx > 0
                    enemy.vx = (if (dx > 0) 60f else -60f)
                } else {
                    enemy.vx = 0f
                }
            }
            EntityType.ENEMY_SPORE -> {
                // Floating explosive spore
                if (dist < 200f) {
                    enemy.vx = (if (dx > 0) 70f else -70f)
                    enemy.vy = (if (dy > 0) 50f else -50f)
                }
            }
            EntityType.BOSS_AETHELGARD -> {
                // BOSS STATE MACHINE
                enemy.facingRight = dx > 0
                if (enemy.attackTimer <= 0f) {
                    enemy.attackTimer = 2.8f
                    val action = (Math.random() * 3).toInt()
                    when (action) {
                        0 -> {
                            // Beam Barrage
                            for (i in -2..2) {
                                projectiles.spawn(
                                    x = enemy.x,
                                    y = enemy.y + i * 20f,
                                    vx = (if (dx > 0) 280f else -280f),
                                    vy = i * 40f,
                                    width = 18f,
                                    height = 18f,
                                    damage = 25f,
                                    life = 2.0f,
                                    isFriendly = false,
                                    type = ProjectileType.ENEMY_PLASMA_BALL
                                )
                            }
                            camera.addShake(8f, 0.3f)
                        }
                        1 -> {
                            // Dash Thrust towards player
                            enemy.vx = (if (dx > 0) 300f else -300f)
                        }
                        2 -> {
                            // Radial Sol Shockwave
                            particles.emitBurst(enemy.x, enemy.y, 30, 200f, color = 0xFFFF5722)
                        }
                    }
                }
            }
            else -> {}
        }
    }

    fun respawnAtLastMonolith() {
        player.health = player.maxHealth
        player.lux = player.maxLux
        player.heat = 0f
        isGameOver = false
        isVictory = false
        if (currentRoomId == "CUSTOM_LEVEL") { resetTransient(); player.x = customSpawnX; player.y = customSpawnY; player.updateHitbox(); publishFrame(true); return }
        val checkpoint = worldManager.rooms[checkpointRoom]
        val spawnX = checkpoint?.initialMonolithX?.let { ((it / 32f).toInt() + 0.5f) * 32f } ?: 120f
        loadRoom(checkpointRoom, spawnX, 500f)
        showBanner("Respawned at Monolith Altar.")
    }
}
