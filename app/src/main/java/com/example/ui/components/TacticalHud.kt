package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.game.GameUiState
import com.example.model.*
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TacticalTopHud(
    uiState: GameUiState,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlayer = if (uiState.activePlayerIndex == 0) uiState.player1 else uiState.player2
    val enemyPlayer = if (uiState.activePlayerIndex == 0) uiState.player2 else uiState.player1
    val p1Profile = CharacterCatalog.get(uiState.player1.characterId)
    val p2Profile = CharacterCatalog.get(uiState.player2.characterId)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(
            containerColor = SleekDarkHudBg.copy(alpha = 0.94f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(SleekAccentLime.copy(alpha = 0.5f), SleekPrimary.copy(alpha = 0.5f))
            ),
            width = 1.5.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Player 1 Badge
            PlayerHeaderBadge(
                player = uiState.player1,
                profile = p1Profile,
                isActive = uiState.activePlayerIndex == 0,
                modifier = Modifier.weight(1f)
            )

            // Center: Wind & Timer Gauge
            Column(
                modifier = Modifier.padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Turn Timer
                val isUrgent = uiState.turnTimeRemaining <= 5f
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isUrgent) SleekRed else SleekDarkCardBg,
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(listOf(SleekAccentLime, SleekPrimary)),
                        width = 1.dp
                    )
                ) {
                    Text(
                        text = "⏱ ${uiState.turnTimeRemaining.roundToInt()}s",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Wind Vector
                val windVal = uiState.windSpeed
                val windDir = if (windVal > 0) "➔" else if (windVal < 0) "⬅" else "●"
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💨 ${abs(windVal).roundToInt()} m/s $windDir",
                        color = if (abs(windVal) > 6) SleekAccentLime else SleekBg.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Player 2 Badge
            PlayerHeaderBadge(
                player = uiState.player2,
                profile = p2Profile,
                isActive = uiState.activePlayerIndex == 1,
                isRightAligned = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PlayerHeaderBadge(
    player: PlayerFighter,
    profile: CharacterProfile,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    isRightAligned: Boolean = false
) {
    val hpPercent = (player.hp.toFloat() / player.maxHp).coerceIn(0f, 1f)
    val barColor = if (hpPercent > 0.5f) SleekAccentLime else if (hpPercent > 0.25f) SleekGold else SleekRed

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isRightAligned) Arrangement.End else Arrangement.Start
    ) {
        if (!isRightAligned) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SleekDarkCardBg)
                    .border(2.dp, if (isActive) SleekAccentLime else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = profile.badgeIcon, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Column(
            horizontalAlignment = if (isRightAligned) Alignment.End else Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = player.name,
                    color = if (isActive) SleekAccentLime else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                if (isActive) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "TURN", color = SleekAccentLime, fontSize = 8.sp, fontWeight = FontWeight.Black)
                }
            }

            // HP Bar
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF1E2E19))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(hpPercent)
                        .background(barColor)
                )
            }
            Text(
                text = "${player.hp}/${player.maxHp} HP",
                color = SleekBg.copy(alpha = 0.8f),
                fontSize = 10.sp
            )
        }

        if (isRightAligned) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SleekDarkCardBg)
                    .border(2.dp, if (isActive) SleekGold else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = profile.badgeIcon, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun TacticalBottomControls(
    uiState: GameUiState,
    onMove: (Float) -> Unit,
    onJump: () -> Unit,
    onAngleChange: (Float) -> Unit,
    onPowerChange: (Float) -> Unit,
    onSelectWeapon: (Int) -> Unit,
    onStartCharge: () -> Unit,
    onReleaseCharge: () -> Unit,
    onFireDirect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlayer = if (uiState.activePlayerIndex == 0) uiState.player1 else uiState.player2

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        // Quick Weapons Tray
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            shape = RoundedCornerShape(16.dp),
            color = SleekDarkHudBg.copy(alpha = 0.94f),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(SleekPrimary.copy(alpha = 0.5f), SleekDarkCardBg)),
                width = 1.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ARSENAL:",
                    color = SleekAccentLime,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 6.dp)
                )

                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(activePlayer.weapons) { index, weapon ->
                        val isSelected = index == activePlayer.selectedWeaponIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) SleekPrimary else SleekDarkCardBg,
                            border = if (isSelected) CardDefaults.outlinedCardBorder().copy(
                                brush = Brush.linearGradient(listOf(SleekAccentLime, SleekPrimary)),
                                width = 1.5.dp
                            ) else null,
                            modifier = Modifier
                                .clickable { onSelectWeapon(index) }
                                .testTag("weapon_btn_$index")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = weapon.icon, fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = weapon.name,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    val ammoStr = if (weapon.maxAmmo < 0) "∞" else "${weapon.currentAmmo}/${weapon.maxAmmo}"
                                    Text(
                                        text = "$ammoStr | ${weapon.damage} DMG",
                                        color = if (isSelected) SleekAccentLime else SleekBg.copy(alpha = 0.6f),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Main Controller Dashboard
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SleekDarkHudBg.copy(alpha = 0.96f),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.verticalGradient(listOf(SleekAccentLime.copy(alpha = 0.4f), SleekDarkCardBg)),
                width = 1.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. LEFT: Movement D-Pad
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(110.dp)
                ) {
                    // Fuel meter
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = "MOVE",
                            color = SleekAccentLime,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .width(50.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF1E2E19))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((activePlayer.movesRemaining / 100f).coerceIn(0f, 1f))
                                    .background(SleekAccentLime)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = { onMove(-1f) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("btn_move_left"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = SleekDarkCardBg)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Move Left", tint = Color.White)
                        }

                        FilledTonalIconButton(
                            onClick = onJump,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("btn_jump"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = SleekPrimary)
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Jump", tint = Color.White)
                        }

                        FilledTonalIconButton(
                            onClick = { onMove(1f) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("btn_move_right"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = SleekDarkCardBg)
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Move Right", tint = Color.White)
                        }
                    }
                }

                // 2. CENTER: Angle & Power Fine-Tune
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Angle Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📐 ${activePlayer.angleDeg.roundToInt()}°",
                            color = SleekAccentLime,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            FilledTonalButton(
                                onClick = { onAngleChange(activePlayer.angleDeg - 5f) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(24.dp)
                                    .testTag("angle_minus"),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekDarkCardBg)
                            ) {
                                Text("-5°", fontSize = 10.sp, color = Color.White)
                            }
                            FilledTonalButton(
                                onClick = { onAngleChange(activePlayer.angleDeg + 5f) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(24.dp)
                                    .testTag("angle_plus"),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = SleekDarkCardBg)
                            ) {
                                Text("+5°", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                    Slider(
                        value = activePlayer.angleDeg,
                        onValueChange = onAngleChange,
                        valueRange = 0f..180f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .testTag("slider_angle"),
                        colors = SliderDefaults.colors(
                            thumbColor = SleekAccentLime,
                            activeTrackColor = SleekAccentLime,
                            inactiveTrackColor = SleekDarkCardBg
                        )
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Power Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚡ ${activePlayer.powerPercent.roundToInt()}% PWR",
                            color = SleekGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Slider(
                        value = activePlayer.powerPercent,
                        onValueChange = onPowerChange,
                        valueRange = 10f..100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .testTag("slider_power"),
                        colors = SliderDefaults.colors(
                            thumbColor = SleekGold,
                            activeTrackColor = SleekGold,
                            inactiveTrackColor = SleekDarkCardBg
                        )
                    )
                }

                // 3. RIGHT: Big FIRE Trigger
                val isTurnDisabled = uiState.turnState != TurnState.AIMING || activePlayer.isBot
                Button(
                    onClick = onFireDirect,
                    enabled = !isTurnDisabled,
                    modifier = Modifier
                        .size(width = 75.dp, height = 75.dp)
                        .shadow(10.dp, CircleShape)
                        .testTag("btn_fire"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isChargingPower) SleekAccentLime else SleekPrimary,
                        disabledContainerColor = SleekDarkCardBg
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "FIRE",
                            tint = if (uiState.isChargingPower) SleekPrimaryDark else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "FIRE",
                            color = if (uiState.isChargingPower) SleekPrimaryDark else Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

