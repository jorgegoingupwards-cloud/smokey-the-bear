package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R

enum class CharacterId {
    SHADOW_PANTHER, // Stealth Black Cat Operative
    GRIZZLY_HEAVY,  // Armored Battle Bear
    COMMANDER_FOX   // Tactical Officer Fox
}

data class CharacterProfile(
    val id: CharacterId,
    val name: String,
    val callsign: String,
    val title: String,
    val maxHp: Int,
    val moveSpeed: Float,
    val jumpForce: Float,
    val passiveName: String,
    val passiveDesc: String,
    val specialWeaponName: String,
    val specialWeaponDesc: String,
    val imageRes: Int,
    val themeColor: Color,
    val badgeIcon: String
)

object CharacterCatalog {
    val CHARACTERS = listOf(
        CharacterProfile(
            id = CharacterId.SHADOW_PANTHER,
            name = "Nyx",
            callsign = "Shadow Panther",
            title = "Stealth Infiltrator",
            maxHp = 100,
            moveSpeed = 75f,
            jumpForce = 240f,
            passiveName = "Shadow Agility",
            passiveDesc = "+25% Move speed & higher jump clearance on steep slopes",
            specialWeaponName = "Shadow Teleport & Dart",
            specialWeaponDesc = "Instant translocator device and high-velocity armor piercing dart",
            imageRes = R.drawable.char_cat,
            themeColor = Color(0xFF00E5FF),
            badgeIcon = "🐱"
        ),
        CharacterProfile(
            id = CharacterId.GRIZZLY_HEAVY,
            name = "Boris",
            callsign = "Iron Grizzly",
            title = "Heavy Juggernaut",
            maxHp = 135,
            moveSpeed = 45f,
            jumpForce = 190f,
            passiveName = "Ironclad Plating",
            passiveDesc = "Takes 20% less explosive knockback & starts with +35 max HP",
            specialWeaponName = "Minigun Cluster Barrage",
            specialWeaponDesc = "Multi-warhead heavy artillery carpet bombing",
            imageRes = R.drawable.char_bear,
            themeColor = Color(0xFFFF9100),
            badgeIcon = "🐻"
        ),
        CharacterProfile(
            id = CharacterId.COMMANDER_FOX,
            name = "Reynard",
            callsign = "Tactical Fox",
            title = "Field Marshal",
            maxHp = 110,
            moveSpeed = 60f,
            jumpForce = 215f,
            passiveName = "Radar Ballistics",
            passiveDesc = "Reveals extended trajectory prediction path and wind compensation",
            specialWeaponName = "Orbital Laser Strike",
            specialWeaponDesc = "Pinpoint surgical beam from satellite command",
            imageRes = R.drawable.char_fox,
            themeColor = Color(0xFFFF5252),
            badgeIcon = "🦊"
        )
    )

    fun get(id: CharacterId): CharacterProfile {
        return CHARACTERS.find { it.id == id } ?: CHARACTERS.first()
    }
}

enum class ProjectileKind {
    BAZOOKA,
    GRENADE,
    CLUSTER_SHELL,
    CLUSTER_SUBMUNITION,
    LASER_BEAM,
    BABY_NUKE,
    DRILL_TORPEDO,
    AIRSTRIKE_BEACON,
    AIRSTRIKE_MISSILE,
    MEDKIT_CRATE,
    TELEPORT_BEACON
}

data class Weapon(
    val id: String,
    val name: String,
    val icon: String,
    val description: String,
    val damage: Int,
    val explosionRadius: Float,
    val maxAmmo: Int, // -1 for unlimited
    val currentAmmo: Int,
    val kind: ProjectileKind,
    val speedMultiplier: Float = 1.0f,
    val gravityMultiplier: Float = 1.0f,
    val windSensitivity: Float = 1.0f,
    val isBouncy: Boolean = false,
    val bounceCount: Int = 0,
    val fuseTimeSec: Float = 0f,
    val costGold: Int = 0,
    val isSpecial: Boolean = false
)

object WeaponArsenal {
    fun getDefaultWeapons(characterId: CharacterId): List<Weapon> {
        val baseList = mutableListOf(
            Weapon(
                id = "bazooka",
                name = "Tactical Bazooka",
                icon = "🚀",
                description = "Direct ballistic missile. Reliable area damage affected by wind.",
                damage = 38,
                explosionRadius = 46f,
                maxAmmo = -1,
                currentAmmo = -1,
                kind = ProjectileKind.BAZOOKA,
                speedMultiplier = 1.0f,
                gravityMultiplier = 1.0f,
                windSensitivity = 1.0f
            ),
            Weapon(
                id = "grenade",
                name = "Bouncing Frag",
                icon = "💣",
                description = "Ricochets off terrain surfaces before detonating after 3.2s fuse.",
                damage = 48,
                explosionRadius = 54f,
                maxAmmo = 4,
                currentAmmo = 4,
                kind = ProjectileKind.GRENADE,
                speedMultiplier = 0.95f,
                gravityMultiplier = 1.15f,
                windSensitivity = 0.7f,
                isBouncy = true,
                bounceCount = 3,
                fuseTimeSec = 3.2f
            ),
            Weapon(
                id = "cluster",
                name = "Cluster Bomb",
                icon = "💥",
                description = "High-arc shell that bursts into 4 mini explosive submunitions.",
                damage = 60,
                explosionRadius = 38f,
                maxAmmo = 3,
                currentAmmo = 3,
                kind = ProjectileKind.CLUSTER_SHELL,
                speedMultiplier = 0.9f,
                gravityMultiplier = 1.1f,
                windSensitivity = 0.8f
            ),
            Weapon(
                id = "laser",
                name = "Sniper Railgun",
                icon = "⚡",
                description = "Hyper-velocity beam with near zero drop. Ignores wind.",
                damage = 42,
                explosionRadius = 24f,
                maxAmmo = 3,
                currentAmmo = 3,
                kind = ProjectileKind.LASER_BEAM,
                speedMultiplier = 2.4f,
                gravityMultiplier = 0.15f,
                windSensitivity = 0.05f
            ),
            Weapon(
                id = "nuke",
                name = "Tactical Nuke",
                icon = "☢️",
                description = "Massive devastating warhead! Enormous blast crater & huge damage.",
                damage = 75,
                explosionRadius = 88f,
                maxAmmo = 1,
                currentAmmo = 1,
                kind = ProjectileKind.BABY_NUKE,
                speedMultiplier = 0.85f,
                gravityMultiplier = 1.2f,
                windSensitivity = 1.2f
            ),
            Weapon(
                id = "drill",
                name = "Drill Torpedo",
                icon = "🕳️",
                description = "Drills straight through dirt platforms before detonating beneath.",
                damage = 44,
                explosionRadius = 50f,
                maxAmmo = 2,
                currentAmmo = 2,
                kind = ProjectileKind.DRILL_TORPEDO,
                speedMultiplier = 1.1f,
                gravityMultiplier = 0.8f,
                windSensitivity = 0.4f
            ),
            Weapon(
                id = "airstrike",
                name = "Airstrike Beacon",
                icon = "🚁",
                description = "Deploys a target marker. Rains 3 heavy shells directly from sky.",
                damage = 65,
                explosionRadius = 50f,
                maxAmmo = 2,
                currentAmmo = 2,
                kind = ProjectileKind.AIRSTRIKE_BEACON,
                speedMultiplier = 0.9f,
                gravityMultiplier = 1.0f,
                windSensitivity = 0.5f
            ),
            Weapon(
                id = "teleport",
                name = "Teleport Beacon",
                icon = "🧲",
                description = "Instantly relocates you to wherever this beacon lands.",
                damage = 0,
                explosionRadius = 20f,
                maxAmmo = 2,
                currentAmmo = 2,
                kind = ProjectileKind.TELEPORT_BEACON,
                speedMultiplier = 1.0f,
                gravityMultiplier = 1.0f,
                windSensitivity = 0.4f
            ),
            Weapon(
                id = "medkit",
                name = "Emergency Medkit",
                icon = "💉",
                description = "Launches a supply canister that heals +40 HP in impact radius.",
                damage = -40, // Negative for healing
                explosionRadius = 55f,
                maxAmmo = 2,
                currentAmmo = 2,
                kind = ProjectileKind.MEDKIT_CRATE,
                speedMultiplier = 0.85f,
                gravityMultiplier = 1.1f,
                windSensitivity = 0.8f
            )
        )

        // Character specific Super Weapon
        when (characterId) {
            CharacterId.SHADOW_PANTHER -> {
                baseList.add(
                    0,
                    Weapon(
                        id = "super_darts",
                        name = "Twin Shadow Darts",
                        icon = "🗡️",
                        description = "Signature: Rapid piercing stealth darts with armor ignore.",
                        damage = 52,
                        explosionRadius = 32f,
                        maxAmmo = 2,
                        currentAmmo = 2,
                        kind = ProjectileKind.BAZOOKA,
                        speedMultiplier = 1.6f,
                        gravityMultiplier = 0.6f,
                        windSensitivity = 0.3f,
                        isSpecial = true
                    )
                )
            }
            CharacterId.GRIZZLY_HEAVY -> {
                baseList.add(
                    0,
                    Weapon(
                        id = "super_minigun",
                        name = "Grizzly Heavy Barrage",
                        icon = "🛡️",
                        description = "Signature: 5 heavy micro-shells fired in rapid succession.",
                        damage = 70,
                        explosionRadius = 45f,
                        maxAmmo = 2,
                        currentAmmo = 2,
                        kind = ProjectileKind.CLUSTER_SHELL,
                        speedMultiplier = 1.0f,
                        gravityMultiplier = 1.0f,
                        windSensitivity = 0.5f,
                        isSpecial = true
                    )
                )
            }
            CharacterId.COMMANDER_FOX -> {
                baseList.add(
                    0,
                    Weapon(
                        id = "super_orbital",
                        name = "Orbital Ion Cannon",
                        icon = "🛰️",
                        description = "Signature: Satellite targeting coordinates. Searing vertical laser beam.",
                        damage = 70,
                        explosionRadius = 60f,
                        maxAmmo = 2,
                        currentAmmo = 2,
                        kind = ProjectileKind.AIRSTRIKE_BEACON,
                        speedMultiplier = 1.0f,
                        gravityMultiplier = 1.0f,
                        windSensitivity = 0.1f,
                        isSpecial = true
                    )
                )
            }
        }
        return baseList
    }
}

enum class GameMode {
    PASS_AND_PLAY,  // 2-Player Local PVP
    AI_VERSUS,      // Quick Match vs Tactical Bot
    ARTILLERY_RANGE // Target range training
}

enum class BotDifficulty {
    RECRUIT,  // Casual / beginner AI
    VETERAN,  // Tactical aiming AI
    ELITE     // High-accuracy calculations
}

enum class MapTheme(
    val title: String,
    val skyColorTop: Color,
    val skyColorBottom: Color,
    val terrainTopColor: Color,
    val terrainBodyColor: Color,
    val accentGlow: Color
) {
    NEON_CANYON(
        title = "Neon Canyon",
        skyColorTop = Color(0xFF0F172A),
        skyColorBottom = Color(0xFF1E293B),
        terrainTopColor = Color(0xFF10B981),
        terrainBodyColor = Color(0xFF064E3B),
        accentGlow = Color(0xFF34D399)
    ),
    CYBER_FORTRESS(
        title = "Cyber Fortress",
        skyColorTop = Color(0xFF180E29),
        skyColorBottom = Color(0xFF2E1065),
        terrainTopColor = Color(0xFFEC4899),
        terrainBodyColor = Color(0xFF831843),
        accentGlow = Color(0xFFF472B6)
    ),
    SNOW_PEAKS(
        title = "Glacier Outpost",
        skyColorTop = Color(0xFF0C4A6E),
        skyColorBottom = Color(0xFF0284C7),
        terrainTopColor = Color(0xFFE0F2FE),
        terrainBodyColor = Color(0xFF0369A1),
        accentGlow = Color(0xFF38BDF8)
    )
}

enum class TurnState {
    TURN_START,
    AIMING,
    FIRING_ANIM,
    PROJECTILE_FLIGHT,
    EXPLOSION_RESOLUTION,
    TURN_ENDED,
    GAME_OVER
}

data class PlayerFighter(
    val id: Int, // 0 for Player 1, 1 for Player 2 / Bot
    val name: String,
    val characterId: CharacterId,
    var hp: Int,
    val maxHp: Int,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var angleDeg: Float = 45f,
    var powerPercent: Float = 60f,
    var selectedWeaponIndex: Int = 0,
    var weapons: MutableList<Weapon>,
    val isBot: Boolean = false,
    val botDifficulty: BotDifficulty = BotDifficulty.VETERAN,
    var isAlive: Boolean = true,
    var movesRemaining: Float = 100f,
    var score: Int = 0,
    var consecutiveHits: Int = 0
)

data class ProjectileEntity(
    val id: Long,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val weapon: Weapon,
    val shooterId: Int,
    var timeAlive: Float = 0f,
    var bouncesLeft: Int = 0,
    var isDead: Boolean = false,
    val trailPoints: MutableList<Pair<Float, Float>> = mutableListOf(),
    var subMunitionDelay: Float = 0f
)

data class VisualParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    var radius: Float,
    var alpha: Float = 1f,
    var life: Float = 1f,
    val maxLife: Float = 1f
)

data class FloatingCombatText(
    val id: Long,
    val text: String,
    var x: Float,
    var y: Float,
    val color: Color,
    var alpha: Float = 1f,
    var life: Float = 1.2f
)

data class MatchStats(
    val winnerName: String,
    val winnerCharacter: CharacterId,
    val loserName: String,
    val turnsPlayed: Int,
    val damageDealtP1: Int,
    val damageDealtP2: Int,
    val longestShotDistance: Float,
    val goldEarned: Int
)
