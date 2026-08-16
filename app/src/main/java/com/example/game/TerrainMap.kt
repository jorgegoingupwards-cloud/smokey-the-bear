package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.model.MapTheme
import kotlin.math.*
import kotlin.random.Random

data class ExplosionCrater(
    val cx: Float,
    val cy: Float,
    val radius: Float
)

class TerrainMap(
    val mapWidth: Float = 1000f,
    val mapHeight: Float = 600f,
    val theme: MapTheme = MapTheme.NEON_CANYON
) {
    // Array representing height of terrain at each horizontal pixel/column (0 .. mapWidth)
    private val resolution = 2 // 1 sample every 2 pixels for smooth performance
    val numSamples = (mapWidth / resolution).toInt() + 1
    val heights = FloatArray(numSamples)

    // Dynamic craters
    val craters = mutableListOf<ExplosionCrater>()

    init {
        generateTerrain()
    }

    fun generateTerrain(seed: Long = System.currentTimeMillis()) {
        val rand = Random(seed)
        craters.clear()

        // Base terrain generation using sine waves + perlin-like noise
        val baseGround = mapHeight * 0.65f
        val freq1 = 0.004f + rand.nextFloat() * 0.003f
        val freq2 = 0.012f + rand.nextFloat() * 0.008f
        val amp1 = 80f + rand.nextFloat() * 40f
        val amp2 = 30f + rand.nextFloat() * 20f

        for (i in 0 until numSamples) {
            val x = i * resolution.toFloat()
            // Make center slightly lower (canyon/arena) with hills on sides
            val centerDip = 40f * sin((x / mapWidth) * Math.PI).toFloat()
            val y = baseGround - (sin(x * freq1) * amp1 + cos(x * freq2) * amp2) + centerDip
            heights[i] = y.coerceIn(mapHeight * 0.25f, mapHeight * 0.85f)
        }
    }

    fun getSurfaceY(x: Float): Float {
        val clampedX = x.coerceIn(0f, mapWidth - 1f)
        val idx = (clampedX / resolution).toInt().coerceIn(0, numSamples - 1)
        var y = heights[idx]

        // Check if any crater carved this point deeper
        for (crater in craters) {
            val dx = abs(x - crater.cx)
            if (dx < crater.radius) {
                val dy = sqrt(crater.radius * crater.radius - dx * dx)
                val craterBottom = crater.cy + dy
                if (y in (crater.cy - dy)..craterBottom) {
                    y = max(y, craterBottom)
                }
            }
        }
        return y.coerceAtMost(mapHeight + 50f)
    }

    fun isSolid(x: Float, y: Float): Boolean {
        if (x < 0 || x >= mapWidth) return false
        if (y < 0) return false
        if (y >= mapHeight) return true // Void bottom

        val surfaceY = getSurfaceY(x)
        if (y < surfaceY) return false // In the air

        // Check if inside any hollowed crater
        for (crater in craters) {
            val dx = x - crater.cx
            val dy = y - crater.cy
            if (dx * dx + dy * dy < crater.radius * crater.radius) {
                return false
            }
        }
        return true
    }

    fun carveCrater(cx: Float, cy: Float, radius: Float) {
        craters.add(ExplosionCrater(cx, cy, radius))
        // Modify direct heightmap for points within radius
        val startIdx = max(0, ((cx - radius) / resolution).toInt())
        val endIdx = min(numSamples - 1, ((cx + radius) / resolution).toInt())

        for (i in startIdx..endIdx) {
            val x = i * resolution.toFloat()
            val dx = abs(x - cx)
            if (dx < radius) {
                val dy = sqrt(radius * radius - dx * dx)
                val craterBottom = cy + dy
                if (heights[i] in (cy - dy)..craterBottom) {
                    heights[i] = max(heights[i], craterBottom)
                }
            }
        }
    }

    fun buildTerrainPath(): Path {
        val path = Path()
        path.moveTo(0f, mapHeight)
        path.lineTo(0f, getSurfaceY(0f))

        var x = 0f
        while (x <= mapWidth) {
            val y = getSurfaceY(x)
            path.lineTo(x, y)
            x += resolution * 2
        }

        path.lineTo(mapWidth, mapHeight)
        path.close()
        return path
    }
}
