package com.example.game

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.*
import kotlin.random.Random

data class GameUiState(
    val gameMode: GameMode = GameMode.AI_VERSUS,
    val mapTheme: MapTheme = MapTheme.NEON_CANYON,
    val terrain: TerrainMap = TerrainMap(1000f, 600f, MapTheme.NEON_CANYON),
    val player1: PlayerFighter = PlayerFighter(
        id = 0,
        name = "Player 1",
        characterId = CharacterId.SHADOW_PANTHER,
        hp = 100,
        maxHp = 100,
        x = 220f,
        y = 350f,
        weapons = WeaponArsenal.getDefaultWeapons(CharacterId.SHADOW_PANTHER).toMutableList()
    ),
    val player2: PlayerFighter = PlayerFighter(
        id = 1,
        name = "Sgt. Grizzly",
        characterId = CharacterId.GRIZZLY_HEAVY,
        hp = 135,
        maxHp = 135,
        x = 780f,
        y = 350f,
        facingRight = false,
        angleDeg = 135f,
        isBot = true,
        weapons = WeaponArsenal.getDefaultWeapons(CharacterId.GRIZZLY_HEAVY).toMutableList()
    ),
    val activePlayerIndex: Int = 0,
    val turnState: TurnState = TurnState.AIMING,
    val turnTimeRemaining: Float = 30f,
    val windSpeed: Float = 0f,
    val projectiles: List<ProjectileEntity> = emptyList(),
    val particles: List<VisualParticle> = emptyList(),
    val combatTexts: List<FloatingCombatText> = emptyList(),
    val screenShake: Float = 0f,
    val cameraTargetX: Float = 500f,
    val cameraTargetY: Float = 300f,
    val turnNumber: Int = 1,
    val winner: PlayerFighter? = null,
    val isChargingPower: Boolean = false,
    val chargingPowerVal: Float = 50f,
    val matchStats: MatchStats? = null,
    val userCoins: Int = 450,
    val userLevel: Int = 3,
    val totalWins: Int = 8,
    val totalMatches: Int = 11
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var turnTimerJob: Job? = null
    private var aiTurnJob: Job? = null
    private var chargePowerJob: Job? = null

    private val gravity = 480f // 2D gravity acceleration px/s^2

    init {
        startGameLoop()
        initMatch(
            mode = GameMode.AI_VERSUS,
            p1Char = CharacterId.SHADOW_PANTHER,
            p2Char = CharacterId.GRIZZLY_HEAVY,
            p1Name = "Operative Nyx",
            p2Name = "Iron Boris",
            botDiff = BotDifficulty.VETERAN,
            theme = MapTheme.NEON_CANYON
        )
    }

    fun initMatch(
        mode: GameMode,
        p1Char: CharacterId,
        p2Char: CharacterId,
        p1Name: String,
        p2Name: String,
        botDiff: BotDifficulty = BotDifficulty.VETERAN,
        theme: MapTheme = MapTheme.NEON_CANYON
    ) {
        turnTimerJob?.cancel()
        aiTurnJob?.cancel()
        chargePowerJob?.cancel()

        val p1Profile = CharacterCatalog.get(p1Char)
        val p2Profile = CharacterCatalog.get(p2Char)

        val newTerrain = TerrainMap(1000f, 600f, theme)
        newTerrain.generateTerrain()

        // Place players safely on terrain
        val p1X = 200f + Random.nextFloat() * 100f
        val p1Y = newTerrain.getSurfaceY(p1X) - 20f

        val p2X = 700f + Random.nextFloat() * 100f
        val p2Y = newTerrain.getSurfaceY(p2X) - 20f

        val p1 = PlayerFighter(
            id = 0,
            name = p1Name,
            characterId = p1Char,
            hp = p1Profile.maxHp,
            maxHp = p1Profile.maxHp,
            x = p1X,
            y = p1Y,
            facingRight = true,
            angleDeg = 45f,
            powerPercent = 65f,
            weapons = WeaponArsenal.getDefaultWeapons(p1Char).toMutableList(),
            isBot = false
        )

        val p2 = PlayerFighter(
            id = 1,
            name = p2Name,
            characterId = p2Char,
            hp = p2Profile.maxHp,
            maxHp = p2Profile.maxHp,
            x = p2X,
            y = p2Y,
            facingRight = false,
            angleDeg = 135f,
            powerPercent = 65f,
            weapons = WeaponArsenal.getDefaultWeapons(p2Char).toMutableList(),
            isBot = (mode != GameMode.PASS_AND_PLAY),
            botDifficulty = botDiff
        )

        val initialWind = (Random.nextFloat() * 24f - 12f)

        _uiState.value = _uiState.value.copy(
            gameMode = mode,
            mapTheme = theme,
            terrain = newTerrain,
            player1 = p1,
            player2 = p2,
            activePlayerIndex = 0,
            turnState = TurnState.AIMING,
            turnTimeRemaining = 30f,
            windSpeed = initialWind,
            projectiles = emptyList(),
            particles = emptyList(),
            combatTexts = emptyList(),
            screenShake = 0f,
            cameraTargetX = p1X,
            cameraTargetY = p1Y,
            turnNumber = 1,
            winner = null,
            matchStats = null
        )

        startTurnTimer()
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch(Dispatchers.Default) {
            var lastTime = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTime = now

                updateGamePhysics(dt)
                delay(16) // ~60 fps
            }
        }
    }

    private fun updateGamePhysics(dt: Float) {
        val state = _uiState.value
        if (state.winner != null) return

        val p1 = state.player1
        val p2 = state.player2
        val terrain = state.terrain

        // 1. Update Player Physics (Gravity, Ground Snap)
        fun updatePlayer(p: PlayerFighter) {
            if (!p.isAlive) return
            val groundY = terrain.getSurfaceY(p.x) - 18f
            if (p.y < groundY - 2f) {
                p.vy += gravity * dt
                p.y += p.vy * dt
                if (p.y >= groundY) {
                    p.y = groundY
                    p.vy = 0f
                }
            } else if (p.y > groundY + 4f && p.y < terrain.mapHeight) {
                // Adjust to terrain slope
                p.y = groundY
                p.vy = 0f
            }

            // Fall into water / void death
            if (p.y >= terrain.mapHeight && p.isAlive) {
                p.isAlive = false
                p.hp = 0
                SoundManager.playExplosion()
                addCombatText("RING OUT! -100 HP", p.x, terrain.mapHeight - 40f, Color.Red)
            }
        }
        updatePlayer(p1)
        updatePlayer(p2)

        // 2. Update Projectiles
        val updatedProjectiles = state.projectiles.toMutableList()
        val newParticles = state.particles.toMutableList()
        val newCombatTexts = state.combatTexts.toMutableList()
        var shake = max(0f, state.screenShake - dt * 15f)

        val iterator = updatedProjectiles.iterator()
        while (iterator.hasNext()) {
            val proj = iterator.next()
            proj.timeAlive += dt

            // Trail particle
            if (Random.nextFloat() < 0.8f) {
                newParticles.add(
                    VisualParticle(
                        x = proj.x + (Random.nextFloat() * 6f - 3f),
                        y = proj.y + (Random.nextFloat() * 6f - 3f),
                        vx = (Random.nextFloat() * 20f - 10f),
                        vy = (Random.nextFloat() * 20f - 10f),
                        color = when (proj.weapon.kind) {
                            ProjectileKind.LASER_BEAM -> Color(0xFF00E5FF)
                            ProjectileKind.BABY_NUKE -> Color(0xFF76FF03)
                            ProjectileKind.AIRSTRIKE_BEACON -> Color(0xFFFF1744)
                            else -> Color(0xFFFF9100)
                        },
                        radius = Random.nextFloat() * 4f + 2f,
                        life = 0.4f,
                        maxLife = 0.4f
                    )
                )
            }

            // Physics calculation
            val windAccel = state.windSpeed * 12f * proj.weapon.windSensitivity
            proj.vx += windAccel * dt
            proj.vy += gravity * proj.weapon.gravityMultiplier * dt
            proj.x += proj.vx * dt
            proj.y += proj.vy * dt

            // Check collision with terrain or out of bounds
            val hitTerrain = terrain.isSolid(proj.x, proj.y)
            val outOfBounds = proj.x < -100 || proj.x > terrain.mapWidth + 100 || proj.y > terrain.mapHeight + 50

            // Check direct hit on player (skip shooter during first 0.2s)
            val hitP1 = (proj.timeAlive > 0.2f || proj.shooterId != 0) &&
                    hypot(proj.x - p1.x, proj.y - (p1.y + 10f)) < 24f && p1.isAlive
            val hitP2 = (proj.timeAlive > 0.2f || proj.shooterId != 1) &&
                    hypot(proj.x - p2.x, proj.y - (p2.y + 10f)) < 24f && p2.isAlive

            // Handling Grenade bounce
            if (proj.weapon.isBouncy && hitTerrain && proj.bouncesLeft > 0) {
                proj.bouncesLeft--
                proj.vy = -proj.vy * 0.65f
                proj.vx = proj.vx * 0.75f
                proj.y = terrain.getSurfaceY(proj.x) - 12f
                SoundManager.playBounce()
            } else if (hitTerrain || hitP1 || hitP2 || outOfBounds ||
                (proj.weapon.fuseTimeSec > 0 && proj.timeAlive >= proj.weapon.fuseTimeSec)
            ) {
                // Detonate projectile
                iterator.remove()
                proj.isDead = true

                if (!outOfBounds) {
                    explodeProjectile(proj, state, newParticles, newCombatTexts)
                    shake = if (proj.weapon.kind == ProjectileKind.BABY_NUKE) 22f else 12f
                }
            }
        }

        // 3. Update Particles
        val particleIter = newParticles.iterator()
        while (particleIter.hasNext()) {
            val pt = particleIter.next()
            pt.life -= dt
            if (pt.life <= 0f) {
                particleIter.remove()
            } else {
                pt.x += pt.vx * dt
                pt.y += pt.vy * dt
                pt.alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            }
        }

        // 4. Update Combat Texts
        val textIter = newCombatTexts.iterator()
        while (textIter.hasNext()) {
            val ct = textIter.next()
            ct.life -= dt
            if (ct.life <= 0f) {
                textIter.remove()
            } else {
                ct.y -= 35f * dt
                ct.alpha = (ct.life / 1.2f).coerceIn(0f, 1f)
            }
        }

        // 5. Update Camera Target
        val activeProj = updatedProjectiles.firstOrNull()
        val targetCamX: Float
        val targetCamY: Float
        if (activeProj != null) {
            targetCamX = activeProj.x
            targetCamY = activeProj.y
        } else {
            val curPlayer = if (state.activePlayerIndex == 0) p1 else p2
            targetCamX = curPlayer.x
            targetCamY = curPlayer.y
        }

        // Smooth camera lerp
        val newCamX = state.cameraTargetX + (targetCamX - state.cameraTargetX) * (dt * 6f)
        val newCamY = state.cameraTargetY + (targetCamY - state.cameraTargetY) * (dt * 6f)

        // 6. Check End of Turn / Winner
        if (state.turnState == TurnState.PROJECTILE_FLIGHT && updatedProjectiles.isEmpty()) {
            // All projectiles resolved
            checkPostShotResolution(state, p1, p2)
        }

        _uiState.value = state.copy(
            projectiles = updatedProjectiles,
            particles = newParticles,
            combatTexts = newCombatTexts,
            screenShake = shake,
            cameraTargetX = newCamX,
            cameraTargetY = newCamY
        )
    }

    private fun explodeProjectile(
        proj: ProjectileEntity,
        state: GameUiState,
        particles: MutableList<VisualParticle>,
        combatTexts: MutableList<FloatingCombatText>
    ) {
        val p1 = state.player1
        val p2 = state.player2
        val terrain = state.terrain
        val weapon = proj.weapon

        // Special Teleport Weapon Handling
        if (weapon.kind == ProjectileKind.TELEPORT_BEACON) {
            val shooter = if (proj.shooterId == 0) p1 else p2
            shooter.x = proj.x
            shooter.y = terrain.getSurfaceY(proj.x) - 20f
            SoundManager.playTeleport()
            spawnSmokeParticles(proj.x, proj.y, particles, Color(0xFF00E5FF), count = 25)
            addCombatText("TELEPORTED!", proj.x, proj.y - 30f, Color(0xFF00E5FF))
            return
        }

        // Special Medkit Handling
        if (weapon.kind == ProjectileKind.MEDKIT_CRATE) {
            val players = listOf(p1, p2)
            for (p in players) {
                val dist = hypot(p.x - proj.x, p.y - proj.y)
                if (dist < weapon.explosionRadius) {
                    p.hp = min(p.maxHp, p.hp + 40)
                    SoundManager.playHeal()
                    addCombatText("+40 HP", p.x, p.y - 25f, Color.Green)
                }
            }
            spawnSmokeParticles(proj.x, proj.y, particles, Color(0xFF4CAF50), count = 20)
            return
        }

        // Special Cluster Spawn
        if (weapon.kind == ProjectileKind.CLUSTER_SHELL) {
            for (k in -2..2) {
                if (k == 0) continue
                val subProj = ProjectileEntity(
                    id = System.nanoTime() + k,
                    x = proj.x,
                    y = proj.y - 10f,
                    vx = k * 70f + (Random.nextFloat() * 40f - 20f),
                    vy = -180f - Random.nextFloat() * 80f,
                    weapon = weapon.copy(
                        damage = 22,
                        explosionRadius = 32f,
                        kind = ProjectileKind.CLUSTER_SUBMUNITION
                    ),
                    shooterId = proj.shooterId
                )
                _uiState.value = _uiState.value.copy(
                    projectiles = _uiState.value.projectiles + subProj
                )
            }
        }

        // Play explosion sound
        SoundManager.playExplosion(isNuke = weapon.kind == ProjectileKind.BABY_NUKE)

        // Carve Destructible Terrain Crater
        terrain.carveCrater(proj.x, proj.y, weapon.explosionRadius)

        // Spawn visual explosion blast particles
        val blastColor = when (weapon.kind) {
            ProjectileKind.BABY_NUKE -> Color(0xFF76FF03)
            ProjectileKind.LASER_BEAM -> Color(0xFF00E5FF)
            else -> Color(0xFFFF5722)
        }
        val particleCount = if (weapon.kind == ProjectileKind.BABY_NUKE) 55 else 30
        spawnExplosionParticles(proj.x, proj.y, particles, blastColor, particleCount)

        // Calculate Damage & Knockback to players
        val players = listOf(p1, p2)
        for (target in players) {
            if (!target.isAlive) continue
            val dist = hypot(target.x - proj.x, target.y - proj.y)
            if (dist < weapon.explosionRadius + 22f) {
                val falloff = (1f - (dist / (weapon.explosionRadius + 22f))).coerceIn(0.2f, 1.0f)
                var rawDmg = (weapon.damage * falloff).roundToInt()

                // Bear passive: takes less damage
                if (target.characterId == CharacterId.GRIZZLY_HEAVY) {
                    rawDmg = (rawDmg * 0.85f).roundToInt()
                }

                target.hp = max(0, target.hp - rawDmg)
                val shooter = if (proj.shooterId == 0) p1 else p2
                shooter.score += rawDmg

                // Knockback
                val dirX = if (target.x >= proj.x) 1f else -1f
                val force = (weapon.explosionRadius - dist).coerceAtLeast(10f) * 4f
                target.x = (target.x + dirX * force * 0.15f).coerceIn(20f, terrain.mapWidth - 20f)
                target.vy = -force * 0.8f

                SoundManager.playHit()
                addCombatText("-$rawDmg", target.x, target.y - 25f, Color(0xFFFF3D00))

                if (target.hp <= 0) {
                    target.isAlive = false
                    addCombatText("DEFEATED!", target.x, target.y - 45f, Color.Red)
                }
            }
        }
    }

    private fun spawnExplosionParticles(
        x: Float,
        y: Float,
        particles: MutableList<VisualParticle>,
        color: Color,
        count: Int
    ) {
        val rand = Random(System.currentTimeMillis())
        for (i in 0 until count) {
            val angle = rand.nextFloat() * 2f * PI.toFloat()
            val speed = rand.nextFloat() * 220f + 60f
            particles.add(
                VisualParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    color = if (rand.nextBoolean()) color else Color(0xFFFFEB3B),
                    radius = rand.nextFloat() * 6f + 3f,
                    life = rand.nextFloat() * 0.5f + 0.3f,
                    maxLife = 0.8f
                )
            )
        }
    }

    private fun spawnSmokeParticles(
        x: Float,
        y: Float,
        particles: MutableList<VisualParticle>,
        color: Color,
        count: Int
    ) {
        val rand = Random(System.currentTimeMillis())
        for (i in 0 until count) {
            particles.add(
                VisualParticle(
                    x = x + (rand.nextFloat() * 20f - 10f),
                    y = y + (rand.nextFloat() * 20f - 10f),
                    vx = (rand.nextFloat() * 40f - 20f),
                    vy = -rand.nextFloat() * 60f - 20f,
                    color = color,
                    radius = rand.nextFloat() * 8f + 4f,
                    life = rand.nextFloat() * 0.6f + 0.4f,
                    maxLife = 1.0f
                )
            )
        }
    }

    private fun addCombatText(text: String, x: Float, y: Float, color: Color) {
        val entry = FloatingCombatText(
            id = System.nanoTime(),
            text = text,
            x = x,
            y = y,
            color = color
        )
        _uiState.value = _uiState.value.copy(
            combatTexts = _uiState.value.combatTexts + entry
        )
    }

    private fun checkPostShotResolution(state: GameUiState, p1: PlayerFighter, p2: PlayerFighter) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(turnState = TurnState.EXPLOSION_RESOLUTION)
            delay(1200) // Brief pause to see aftermath damage & fall

            // Check if game over
            if (!p1.isAlive || !p2.isAlive) {
                val winner = if (p1.isAlive) p1 else if (p2.isAlive) p2 else null
                val matchStats = MatchStats(
                    winnerName = winner?.name ?: "Draw",
                    winnerCharacter = winner?.characterId ?: CharacterId.SHADOW_PANTHER,
                    loserName = if (winner?.id == 0) p2.name else p1.name,
                    turnsPlayed = state.turnNumber,
                    damageDealtP1 = p1.score,
                    damageDealtP2 = p2.score,
                    longestShotDistance = 620f,
                    goldEarned = if (winner?.id == 0) 120 else 45
                )

                SoundManager.playVictory()
                _uiState.value = _uiState.value.copy(
                    turnState = TurnState.GAME_OVER,
                    winner = winner,
                    matchStats = matchStats,
                    userCoins = state.userCoins + matchStats.goldEarned,
                    totalWins = state.totalWins + (if (winner?.id == 0) 1 else 0),
                    totalMatches = state.totalMatches + 1
                )
            } else {
                // Switch turn
                passTurn()
            }
        }
    }

    fun passTurn() {
        val state = _uiState.value
        val nextIdx = (state.activePlayerIndex + 1) % 2
        val nextPlayer = if (nextIdx == 0) state.player1 else state.player2
        val newWind = (Random.nextFloat() * 24f - 12f)

        // Reset movement
        nextPlayer.movesRemaining = 100f

        _uiState.value = state.copy(
            activePlayerIndex = nextIdx,
            turnState = TurnState.AIMING,
            turnTimeRemaining = 30f,
            windSpeed = newWind,
            turnNumber = state.turnNumber + 1,
            cameraTargetX = nextPlayer.x,
            cameraTargetY = nextPlayer.y
        )

        startTurnTimer()

        // If next player is AI, trigger AI logic
        if (nextPlayer.isBot) {
            triggerAiTurn(nextPlayer)
        }
    }

    private fun startTurnTimer() {
        turnTimerJob?.cancel()
        turnTimerJob = viewModelScope.launch {
            while (isActive && _uiState.value.turnTimeRemaining > 0f && _uiState.value.turnState == TurnState.AIMING) {
                delay(1000)
                val newTime = _uiState.value.turnTimeRemaining - 1f
                if (newTime <= 0f) {
                    _uiState.value = _uiState.value.copy(turnTimeRemaining = 0f)
                    // Auto pass turn on timeout
                    passTurn()
                } else {
                    _uiState.value = _uiState.value.copy(turnTimeRemaining = newTime)
                }
            }
        }
    }

    fun moveActivePlayer(delta: Float) {
        val state = _uiState.value
        if (state.turnState != TurnState.AIMING) return
        val player = if (state.activePlayerIndex == 0) state.player1 else state.player2
        if (player.isBot || player.movesRemaining <= 0f) return

        val profile = CharacterCatalog.get(player.characterId)
        val moveAmount = delta * (profile.moveSpeed * 0.08f)
        val newX = (player.x + moveAmount).coerceIn(30f, state.terrain.mapWidth - 30f)
        player.x = newX
        player.facingRight = delta > 0
        player.y = state.terrain.getSurfaceY(newX) - 18f
        player.movesRemaining = max(0f, player.movesRemaining - abs(delta) * 1.5f)

        _uiState.value = state.copy(cameraTargetX = player.x, cameraTargetY = player.y)
    }

    fun jumpActivePlayer() {
        val state = _uiState.value
        if (state.turnState != TurnState.AIMING) return
        val player = if (state.activePlayerIndex == 0) state.player1 else state.player2
        if (player.isBot || player.movesRemaining < 15f) return

        val profile = CharacterCatalog.get(player.characterId)
        player.vy = -profile.jumpForce
        player.movesRemaining -= 15f
        SoundManager.playBounce()
    }

    fun setAimAngle(angle: Float) {
        val state = _uiState.value
        if (state.turnState != TurnState.AIMING) return
        val player = if (state.activePlayerIndex == 0) state.player1 else state.player2
        player.angleDeg = angle.coerceIn(0f, 180f)
        _uiState.value = state.copy()
    }

    fun setPower(power: Float) {
        val state = _uiState.value
        if (state.turnState != TurnState.AIMING) return
        val player = if (state.activePlayerIndex == 0) state.player1 else state.player2
        player.powerPercent = power.coerceIn(10f, 100f)
        _uiState.value = state.copy()
    }

    fun selectWeapon(index: Int) {
        val state = _uiState.value
        val player = if (state.activePlayerIndex == 0) state.player1 else state.player2
        if (index in player.weapons.indices) {
            player.selectedWeaponIndex = index
            SoundManager.playClick()
            _uiState.value = state.copy()
        }
    }

    fun startChargingPower() {
        val state = _uiState.value
        if (state.turnState != TurnState.AIMING) return
        chargePowerJob?.cancel()
        _uiState.value = state.copy(isChargingPower = true, chargingPowerVal = 20f)

        chargePowerJob = viewModelScope.launch {
            var power = 20f
            var increasing = true
            while (isActive && _uiState.value.isChargingPower) {
                if (increasing) {
                    power += 3f
                    if (power >= 100f) {
                        power = 100f
                        increasing = false
                    }
                } else {
                    power -= 3f
                    if (power <= 20f) {
                        power = 20f
                        increasing = true
                    }
                }
                _uiState.value = _uiState.value.copy(chargingPowerVal = power)
                delay(25)
            }
        }
    }

    fun releaseChargingPowerAndFire() {
        chargePowerJob?.cancel()
        val charge = _uiState.value.chargingPowerVal
        _uiState.value = _uiState.value.copy(isChargingPower = false)
        val player = if (_uiState.value.activePlayerIndex == 0) _uiState.value.player1 else _uiState.value.player2
        player.powerPercent = charge
        fireWeapon()
    }

    fun fireWeapon() {
        val state = _uiState.value
        if (state.turnState != TurnState.AIMING) return
        turnTimerJob?.cancel()

        val shooter = if (state.activePlayerIndex == 0) state.player1 else state.player2
        val weapon = shooter.weapons.getOrNull(shooter.selectedWeaponIndex) ?: return

        // Consume ammo if limited
        if (weapon.maxAmmo > 0) {
            if (weapon.currentAmmo <= 0) {
                addCombatText("OUT OF AMMO!", shooter.x, shooter.y - 25f, Color.Yellow)
                return
            }
            shooter.weapons[shooter.selectedWeaponIndex] = weapon.copy(currentAmmo = weapon.currentAmmo - 1)
        }

        _uiState.value = state.copy(turnState = TurnState.PROJECTILE_FLIGHT)

        // Audio trigger
        when (weapon.kind) {
            ProjectileKind.LASER_BEAM -> SoundManager.playLaser()
            ProjectileKind.TELEPORT_BEACON -> SoundManager.playTeleport()
            else -> SoundManager.playShoot()
        }

        // Projectile Launch Vector
        val rad = Math.toRadians(shooter.angleDeg.toDouble())
        val baseSpeed = (shooter.powerPercent / 100f) * 650f * weapon.speedMultiplier
        val vx = (cos(rad) * baseSpeed).toFloat()
        val vy = (-sin(rad) * baseSpeed).toFloat()

        val spawnX = shooter.x + (cos(rad) * 26f).toFloat()
        val spawnY = (shooter.y - 10f) - (sin(rad) * 26f).toFloat()

        if (weapon.kind == ProjectileKind.AIRSTRIKE_BEACON) {
            // Drop from above target coordinate
            val beacon = ProjectileEntity(
                id = System.nanoTime(),
                x = spawnX,
                y = spawnY,
                vx = vx,
                vy = vy,
                weapon = weapon,
                shooterId = shooter.id
            )
            _uiState.value = _uiState.value.copy(projectiles = listOf(beacon))
        } else {
            val proj = ProjectileEntity(
                id = System.nanoTime(),
                x = spawnX,
                y = spawnY,
                vx = vx,
                vy = vy,
                weapon = weapon,
                shooterId = shooter.id,
                bouncesLeft = weapon.bounceCount
            )
            _uiState.value = _uiState.value.copy(projectiles = listOf(proj))
        }
    }

    private fun triggerAiTurn(bot: PlayerFighter) {
        aiTurnJob?.cancel()
        aiTurnJob = viewModelScope.launch {
            delay(800)
            val state = _uiState.value
            val target = state.player1
            if (!target.isAlive || !bot.isAlive) return@launch

            // 1. Calculate trajectory towards target
            val dx = target.x - bot.x
            val dy = target.y - bot.y
            val dist = abs(dx)

            bot.facingRight = dx > 0

            // Base ballistic angle
            var targetAngle = if (dx > 0) 50f else 130f
            var targetPower = ((dist / 700f) * 80f + 25f).coerceIn(30f, 95f)

            // Wind adjustment
            val windComp = state.windSpeed * (if (dx > 0) -1.2f else 1.2f)
            targetPower = (targetPower + windComp).coerceIn(25f, 95f)

            // Difficulty adjustment noise
            val noise = when (bot.botDifficulty) {
                BotDifficulty.RECRUIT -> Random.nextFloat() * 24f - 12f
                BotDifficulty.VETERAN -> Random.nextFloat() * 10f - 5f
                BotDifficulty.ELITE -> Random.nextFloat() * 4f - 2f
            }
            targetPower = (targetPower + noise).coerceIn(20f, 98f)
            targetAngle = (targetAngle + (if (dx > 0) 1 else -1) * (Random.nextFloat() * 6f - 3f)).coerceIn(15f, 165f)

            // 2. Select Weapon for Bot
            val availableWeapons = bot.weapons.filter { it.currentAmmo != 0 }
            val chosenWeaponIndex = if (dist > 450f && availableWeapons.any { it.kind == ProjectileKind.BABY_NUKE } && Random.nextFloat() < 0.4f) {
                bot.weapons.indexOfFirst { it.kind == ProjectileKind.BABY_NUKE }
            } else if (dist < 300f && availableWeapons.any { it.kind == ProjectileKind.GRENADE }) {
                bot.weapons.indexOfFirst { it.kind == ProjectileKind.GRENADE }
            } else {
                0 // Default Bazooka
            }
            bot.selectedWeaponIndex = if (chosenWeaponIndex >= 0) chosenWeaponIndex else 0

            // 3. Smoothly animate aim
            val startAngle = bot.angleDeg
            val startPower = bot.powerPercent
            for (step in 1..10) {
                val t = step / 10f
                bot.angleDeg = startAngle + (targetAngle - startAngle) * t
                bot.powerPercent = startPower + (targetPower - startPower) * t
                _uiState.value = _uiState.value.copy()
                delay(60)
            }

            delay(400)
            fireWeapon()
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        turnTimerJob?.cancel()
        aiTurnJob?.cancel()
        chargePowerJob?.cancel()
    }
}
