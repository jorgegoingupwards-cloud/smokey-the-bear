package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameUiState
import com.example.model.*
import kotlin.math.*

@Composable
fun GameCanvas(
    uiState: GameUiState,
    onAimAdjust: (angle: Float, power: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Load Character Bitmaps
    val catBitmap = remember { BitmapFactory.decodeResource(context.resources, R.drawable.char_cat) }
    val bearBitmap = remember { BitmapFactory.decodeResource(context.resources, R.drawable.char_bear) }
    val foxBitmap = remember { BitmapFactory.decodeResource(context.resources, R.drawable.char_fox) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    if (uiState.turnState == TurnState.AIMING) {
                        val activePlayer = if (uiState.activePlayerIndex == 0) uiState.player1 else uiState.player2
                        if (!activePlayer.isBot) {
                            val newAngle = (activePlayer.angleDeg - dragAmount.y * 0.5f).coerceIn(0f, 180f)
                            val newPower = (activePlayer.powerPercent + dragAmount.x * 0.3f).coerceIn(10f, 100f)
                            onAimAdjust(newAngle, newPower)
                        }
                    }
                }
            }
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val mapWidth = uiState.terrain.mapWidth
        val mapHeight = uiState.terrain.mapHeight

        // Coordinate scaling to fit device screen smoothly
        val scaleX = canvasWidth / mapWidth
        val scaleY = canvasHeight / mapHeight
        val scale = min(scaleX, scaleY)

        val offsetX = (canvasWidth - mapWidth * scale) / 2f + (if (uiState.screenShake > 0) (kotlin.random.Random.nextFloat() * uiState.screenShake * 2 - uiState.screenShake) else 0f)
        val offsetY = (canvasHeight - mapHeight * scale) / 2f + (if (uiState.screenShake > 0) (kotlin.random.Random.nextFloat() * uiState.screenShake * 2 - uiState.screenShake) else 0f)

        // 1. Draw Sky & Atmosphere
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(uiState.mapTheme.skyColorTop, uiState.mapTheme.skyColorBottom),
                startY = 0f,
                endY = canvasHeight
            )
        )

        // Backdrop mountains / floating silhouettes
        drawBackdropElements(mapWidth * scale, mapHeight * scale, offsetX, offsetY, uiState.mapTheme)

        // 2. Draw Destructible Terrain
        drawTerrain(uiState.terrain, scale, offsetX, offsetY, uiState.mapTheme)

        // 3. Draw Trajectory Preview
        val activePlayer = if (uiState.activePlayerIndex == 0) uiState.player1 else uiState.player2
        if (uiState.turnState == TurnState.AIMING && !activePlayer.isBot) {
            drawTrajectoryPreview(
                player = activePlayer,
                wind = uiState.windSpeed,
                terrain = uiState.terrain,
                scale = scale,
                offsetX = offsetX,
                offsetY = offsetY
            )
        }

        // 4. Draw Characters
        drawCharacter(uiState.player1, catBitmap, bearBitmap, foxBitmap, scale, offsetX, offsetY, uiState.activePlayerIndex == 0)
        drawCharacter(uiState.player2, catBitmap, bearBitmap, foxBitmap, scale, offsetX, offsetY, uiState.activePlayerIndex == 1)

        // 5. Draw Projectiles
        for (proj in uiState.projectiles) {
            drawProjectile(proj, scale, offsetX, offsetY)
        }

        // 6. Draw Particles
        for (particle in uiState.particles) {
            drawCircle(
                color = particle.color.copy(alpha = particle.alpha),
                radius = particle.radius * scale,
                center = Offset(offsetX + particle.x * scale, offsetY + particle.y * scale)
            )
        }

        // 7. Draw Floating Combat Text
        for (text in uiState.combatTexts) {
            drawCircle(
                color = text.color.copy(alpha = text.alpha * 0.4f),
                radius = 16f * scale,
                center = Offset(offsetX + text.x * scale, offsetY + text.y * scale)
            )
        }

        // 8. Hazard Abyss/Acid Water at bottom
        drawHazardWater(canvasWidth, canvasHeight, mapHeight * scale, offsetY, uiState.mapTheme)
    }
}

private fun DrawScope.drawBackdropElements(
    w: Float,
    h: Float,
    offX: Float,
    offY: Float,
    theme: MapTheme
) {
    // Distant mountain peaks
    val bgPath = Path().apply {
        moveTo(offX, offY + h * 0.7f)
        lineTo(offX + w * 0.25f, offY + h * 0.45f)
        lineTo(offX + w * 0.45f, offY + h * 0.55f)
        lineTo(offX + w * 0.7f, offY + h * 0.38f)
        lineTo(offX + w * 0.9f, offY + h * 0.52f)
        lineTo(offX + w, offY + h * 0.7f)
        lineTo(offX + w, offY + h)
        lineTo(offX, offY + h)
        close()
    }
    drawPath(bgPath, color = theme.skyColorBottom.copy(alpha = 0.6f))
}

private fun DrawScope.drawTerrain(
    terrain: com.example.game.TerrainMap,
    scale: Float,
    offX: Float,
    offY: Float,
    theme: MapTheme
) {
    val path = Path()
    path.moveTo(offX, offY + terrain.mapHeight * scale)
    path.lineTo(offX, offY + terrain.getSurfaceY(0f) * scale)

    var x = 0f
    while (x <= terrain.mapWidth) {
        val y = terrain.getSurfaceY(x)
        path.lineTo(offX + x * scale, offY + y * scale)
        x += 4f
    }

    path.lineTo(offX + terrain.mapWidth * scale, offY + terrain.mapHeight * scale)
    path.close()

    // Draw main ground body
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(theme.terrainTopColor, theme.terrainBodyColor),
            startY = offY + terrain.mapHeight * 0.2f * scale,
            endY = offY + terrain.mapHeight * scale
        )
    )

    // Draw glowing surface rim line
    val rimPath = Path()
    rimPath.moveTo(offX, offY + terrain.getSurfaceY(0f) * scale)
    var rx = 0f
    while (rx <= terrain.mapWidth) {
        val ry = terrain.getSurfaceY(rx)
        rimPath.lineTo(offX + rx * scale, offY + ry * scale)
        rx += 4f
    }
    drawPath(
        path = rimPath,
        color = theme.accentGlow,
        style = Stroke(width = 3.5f * scale, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawTrajectoryPreview(
    player: PlayerFighter,
    wind: Float,
    terrain: com.example.game.TerrainMap,
    scale: Float,
    offsetX: Float,
    offsetY: Float
) {
    val isFox = player.characterId == CharacterId.COMMANDER_FOX
    val maxSteps = if (isFox) 45 else 22 // Fox Radar passive shows longer path
    val dt = 0.045f
    val rad = Math.toRadians(player.angleDeg.toDouble())
    val baseSpeed = (player.powerPercent / 100f) * 650f

    var px = player.x + (cos(rad) * 26f).toFloat()
    var py = (player.y - 10f) - (sin(rad) * 26f).toFloat()
    var vx = (cos(rad) * baseSpeed).toFloat()
    var vy = (-sin(rad) * baseSpeed).toFloat()

    val path = Path()
    path.moveTo(offsetX + px * scale, offsetY + py * scale)

    for (i in 0 until maxSteps) {
        val windAccel = wind * 12f
        vx += windAccel * dt
        vy += 480f * dt
        px += vx * dt
        py += vy * dt

        path.lineTo(offsetX + px * scale, offsetY + py * scale)
        if (terrain.isSolid(px, py)) {
            // Draw impact crosshair
            drawCircle(
                color = if (isFox) Color(0xFFFF1744) else Color(0xFFFFD600),
                radius = 5f * scale,
                center = Offset(offsetX + px * scale, offsetY + py * scale)
            )
            break
        }
    }

    drawPath(
        path = path,
        color = if (isFox) Color(0xFFFF5252).copy(alpha = 0.85f) else Color(0xFFFFEB3B).copy(alpha = 0.6f),
        style = Stroke(
            width = 2.5f * scale,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * scale, 8f * scale))
        )
    )
}

private fun DrawScope.drawCharacter(
    player: PlayerFighter,
    catBmp: Bitmap?,
    bearBmp: Bitmap?,
    foxBmp: Bitmap?,
    scale: Float,
    offX: Float,
    offY: Float,
    isActive: Boolean
) {
    if (!player.isAlive) return

    val cx = offX + player.x * scale
    val cy = offY + (player.y - 12f) * scale
    val charSize = 44f * scale

    // Selection Aura
    if (isActive) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.5f), Color.Transparent),
                center = Offset(cx, cy),
                radius = 36f * scale
            ),
            radius = 36f * scale,
            center = Offset(cx, cy)
        )
    }

    // Draw Animal Avatar Box / Silhouette
    val charColor = when (player.characterId) {
        CharacterId.SHADOW_PANTHER -> Color(0xFF1E293B)
        CharacterId.GRIZZLY_HEAVY -> Color(0xFF78350F)
        CharacterId.COMMANDER_FOX -> Color(0xFFC2410C)
    }

    // Base body circle
    drawCircle(
        color = charColor,
        radius = 18f * scale,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = if (player.id == 0) Color(0xFF00E5FF) else Color(0xFFFF5252),
        radius = 18f * scale,
        center = Offset(cx, cy),
        style = Stroke(width = 3f * scale)
    )

    // Aiming Cannon / Barrel Line
    val rad = Math.toRadians(player.angleDeg.toDouble())
    val barrelLen = 28f * scale
    val barrelEndX = cx + (cos(rad) * barrelLen).toFloat()
    val barrelEndY = cy - (sin(rad) * barrelLen).toFloat()
    drawLine(
        color = Color(0xFFF8FAFC),
        start = Offset(cx, cy),
        end = Offset(barrelEndX, barrelEndY),
        strokeWidth = 5f * scale,
        cap = StrokeCap.Round
    )

    // Character Head Icon / Badge
    val badge = when (player.characterId) {
        CharacterId.SHADOW_PANTHER -> "🐱"
        CharacterId.GRIZZLY_HEAVY -> "🐻"
        CharacterId.COMMANDER_FOX -> "🦊"
    }

    // Health Bar
    val barWidth = 48f * scale
    val barHeight = 6f * scale
    val barY = cy - 30f * scale
    val hpPercent = (player.hp.toFloat() / player.maxHp).coerceIn(0f, 1f)

    // Health background
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.7f),
        topLeft = Offset(cx - barWidth / 2f, barY),
        size = Size(barWidth, barHeight),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * scale)
    )
    // Health fill
    val hpColor = if (hpPercent > 0.5f) Color(0xFF10B981) else if (hpPercent > 0.25f) Color(0xFFF59E0B) else Color(0xFFEF4444)
    drawRoundRect(
        color = hpColor,
        topLeft = Offset(cx - barWidth / 2f, barY),
        size = Size(barWidth * hpPercent, barHeight),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * scale)
    )
}

private fun DrawScope.drawProjectile(
    proj: ProjectileEntity,
    scale: Float,
    offX: Float,
    offY: Float
) {
    val px = offX + proj.x * scale
    val py = offY + proj.y * scale

    val projColor = when (proj.weapon.kind) {
        ProjectileKind.LASER_BEAM -> Color(0xFF00E5FF)
        ProjectileKind.BABY_NUKE -> Color(0xFF76FF03)
        ProjectileKind.GRENADE -> Color(0xFFFFEB3B)
        ProjectileKind.AIRSTRIKE_BEACON -> Color(0xFFFF1744)
        ProjectileKind.TELEPORT_BEACON -> Color(0xFFD500F9)
        ProjectileKind.MEDKIT_CRATE -> Color(0xFF00E676)
        else -> Color(0xFFFF5722)
    }

    val radius = when (proj.weapon.kind) {
        ProjectileKind.BABY_NUKE -> 9f * scale
        ProjectileKind.LASER_BEAM -> 5f * scale
        else -> 6.5f * scale
    }

    // Glowing core
    drawCircle(
        color = projColor,
        radius = radius,
        center = Offset(px, py)
    )
    drawCircle(
        color = Color.White,
        radius = radius * 0.5f,
        center = Offset(px, py)
    )
}

private fun DrawScope.drawHazardWater(
    w: Float,
    h: Float,
    groundBottom: Float,
    offY: Float,
    theme: MapTheme
) {
    val waterTop = offY + groundBottom + 10f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0284C7).copy(alpha = 0.8f), Color(0xFF0C4A6E)),
            startY = waterTop,
            endY = h
        ),
        topLeft = Offset(0f, waterTop),
        size = Size(w, (h - waterTop).coerceAtLeast(30f))
    )
}
