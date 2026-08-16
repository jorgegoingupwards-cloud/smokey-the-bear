package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.game.GameViewModel
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onReturnToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPauseDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Interactive 2D Artillery Battle Canvas
        com.example.ui.components.GameCanvas(
            uiState = uiState,
            onAimAdjust = { angle, power ->
                viewModel.setAimAngle(angle)
                viewModel.setPower(power)
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Tactical Top HUD (HP Bars, Wind, Turn Timer)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showPauseDialog = true },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .testTag("btn_pause")
                ) {
                    Icon(Icons.Default.Pause, contentDescription = "Pause", tint = Color.White)
                }

                com.example.ui.components.TacticalTopHud(
                    uiState = uiState,
                    onPauseClick = { showPauseDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Center: In-flight or Turn notification banner
            AnimatedVisibility(
                visible = uiState.turnState == TurnState.PROJECTILE_FLIGHT || uiState.turnState == TurnState.EXPLOSION_RESOLUTION,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.85f),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFF9100), Color(0xFFFF5252))),
                        width = 1.5.dp
                    )
                ) {
                    Text(
                        text = if (uiState.turnState == TurnState.PROJECTILE_FLIGHT) "🚀 INCOMING ORDNANCE..." else "💥 IMPACT RESOLUTION...",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // 3. Tactical Bottom Controls (D-Pad, Weapons Carousel, Angle, Power, Fire)
            com.example.ui.components.TacticalBottomControls(
                uiState = uiState,
                onMove = { dir -> viewModel.moveActivePlayer(dir) },
                onJump = { viewModel.jumpActivePlayer() },
                onAngleChange = { angle -> viewModel.setAimAngle(angle) },
                onPowerChange = { pwr -> viewModel.setPower(pwr) },
                onSelectWeapon = { idx -> viewModel.selectWeapon(idx) },
                onStartCharge = { viewModel.startChargingPower() },
                onReleaseCharge = { viewModel.releaseChargingPowerAndFire() },
                onFireDirect = { viewModel.fireWeapon() }
            )
        }

        // 4. GAME OVER / VICTORY MODAL DIALOG
        if (uiState.turnState == TurnState.GAME_OVER && uiState.matchStats != null) {
            val stats = uiState.matchStats!!
            val isP1Winner = uiState.winner?.id == 0

            AlertDialog(
                onDismissRequest = {},
                containerColor = SleekSurface,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isP1Winner) "🎉 VICTORY! 🎉" else "💀 DEFEAT 💀",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isP1Winner) SleekPrimary else SleekRed
                        )
                        Text(
                            text = "${stats.winnerName} dominates the battlefield!",
                            fontSize = 13.sp,
                            color = SleekTextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SleekSurfaceContainer
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Turns Played:", color = SleekTextMuted, fontSize = 12.sp)
                                    Text(text = "${stats.turnsPlayed}", color = SleekTextDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "P1 Damage Dealt:", color = SleekTextMuted, fontSize = 12.sp)
                                    Text(text = "${stats.damageDealtP1} DMG", color = SleekPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "P2 Damage Dealt:", color = SleekTextMuted, fontSize = 12.sp)
                                    Text(text = "${stats.damageDealtP2} DMG", color = SleekRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Gold Bounty:", color = SleekTextMuted, fontSize = 12.sp)
                                    Text(text = "+${stats.goldEarned} 🪙", color = SleekGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.initMatch(
                                mode = uiState.gameMode,
                                p1Char = uiState.player1.characterId,
                                p2Char = uiState.player2.characterId,
                                p1Name = uiState.player1.name,
                                p2Name = uiState.player2.name,
                                botDiff = uiState.player2.botDifficulty,
                                theme = uiState.mapTheme
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("btn_rematch")
                    ) {
                        Text(text = "REMATCH", fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = onReturnToMenu,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("btn_menu_return")
                    ) {
                        Text(text = "MAIN MENU", color = SleekPrimary)
                    }
                }
            )
        }

        // 5. PAUSE MENU MODAL
        if (showPauseDialog) {
            AlertDialog(
                onDismissRequest = { showPauseDialog = false },
                containerColor = SleekSurface,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "TACTICAL PAUSE",
                        color = SleekTextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Game Mode: ${uiState.gameMode.name.replace('_', ' ')}",
                            color = SleekTextMuted,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Arena: ${uiState.mapTheme.title}",
                            color = SleekTextMuted,
                            fontSize = 13.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showPauseDialog = false },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary, contentColor = Color.White)
                    ) {
                        Text(text = "RESUME", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            showPauseDialog = false
                            onReturnToMenu()
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("btn_surrender")
                    ) {
                        Text(text = "SURRENDER & EXIT", color = SleekRed)
                    }
                }
            )
        }
    }
}
