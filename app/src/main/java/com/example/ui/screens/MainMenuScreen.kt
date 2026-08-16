package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundManager
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun MainMenuScreen(
    userCoins: Int,
    totalWins: Int,
    totalMatches: Int,
    onStartPassAndPlay: () -> Unit,
    onStartAiMatch: () -> Unit,
    onStartTrials: () -> Unit,
    onOpenArmory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMuted by remember { mutableStateOf(SoundManager.isMuted) }
    var selectedHeroIndex by remember { mutableIntStateOf(0) }
    val featuredHeroes = CharacterCatalog.CHARACTERS
    val currentHero = featuredHeroes[selectedHeroIndex % featuredHeroes.size]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 28.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Operative Profile & Currency Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SleekSurfaceContainer)
                                .border(2.dp, SleekPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = currentHero.badgeIcon, fontSize = 24.sp)
                        }
                        Column {
                            Text(
                                text = currentHero.name,
                                color = SleekTextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "LEVEL 24 ELITE",
                                color = SleekPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Currency Pill & Audio Toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = SleekSurface.copy(alpha = 0.95f),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = Brush.linearGradient(listOf(SleekBorder, SleekSurfaceContainer)),
                                width = 1.5.dp
                            ),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "🪙 $userCoins",
                                    color = SleekPrimary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(SleekGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "★", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        FilledTonalIconButton(
                            onClick = {
                                SoundManager.isMuted = !SoundManager.isMuted
                                isMuted = SoundManager.isMuted
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("audio_toggle_btn"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = SleekSurface,
                                contentColor = SleekPrimary
                            )
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = "Audio Toggle",
                                tint = SleekPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Hero Operative Showcase Card (Sleek Theme Card)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(32.dp)),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.1f))
                        ),
                        width = 3.dp
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(SleekPrimary, SleekPrimaryDark)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Operative Hero Image Box
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.Black.copy(alpha = 0.25f))
                                    .border(2.dp, SleekAccentLime.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = currentHero.imageRes),
                                    contentDescription = currentHero.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "READY FOR WAR",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 1.sp
                            )

                            // Status bar pills
                            Row(
                                modifier = Modifier.padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .width(28.dp)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(SleekAccentLime)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color.White.copy(alpha = 0.3f))
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Frosted glass stats bar
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Black.copy(alpha = 0.35f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatColumn(label = "POWER", value = "${(currentHero.maxHp * 0.75f).toInt()}%")
                                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.2f)))
                                    StatColumn(label = "ARMOR", value = "${currentHero.maxHp} HP")
                                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.2f)))
                                    StatColumn(label = "WIN RATE", value = if (totalMatches > 0) "${(totalWins * 100 / totalMatches)}%" else "100%")
                                }
                            }
                        }
                    }
                }
            }

            // Quick Tactical Arsenal Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArsenalQuickPill(
                        icon = "💣",
                        name = "BOOMER",
                        isSelected = false,
                        onClick = onOpenArmory,
                        modifier = Modifier.weight(1f)
                    )
                    ArsenalQuickPill(
                        icon = "🚀",
                        name = "ROCKET",
                        isSelected = true,
                        onClick = onOpenArmory,
                        modifier = Modifier.weight(1f)
                    )
                    ArsenalQuickPill(
                        icon = "🛡️",
                        name = "SHIELD",
                        isSelected = false,
                        onClick = onOpenArmory,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .clickable { onOpenArmory() },
                        shape = RoundedCornerShape(16.dp),
                        color = SleekSurfaceVariant,
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(SleekAccentLime, SleekSurfaceContainer)),
                            width = 2.dp
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "+", color = SleekPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Main "BATTLE NOW" CTA Button
            item {
                Button(
                    onClick = {
                        SoundManager.playClick()
                        onStartAiMatch()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .shadow(10.dp, RoundedCornerShape(26.dp))
                        .testTag("btn_battle_now"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SleekPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "BATTLE NOW",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                }
            }

            // Mission Modes Header
            item {
                Text(
                    text = "SELECT MISSION MODE",
                    color = SleekPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            // 1. Pass & Play PVP
            item {
                SleekModeCard(
                    title = "PASS & PLAY PVP",
                    subtitle = "2-Player Local Duel on 1 Screen",
                    badge = "LOCAL 1V1",
                    icon = "⚔️",
                    onClick = onStartPassAndPlay,
                    testTag = "btn_mode_pass_and_play"
                )
            }

            // 2. Tactical AI Matchmaking
            item {
                SleekModeCard(
                    title = "TACTICAL AI MATCHMAKING",
                    subtitle = "PVP Simulator vs Smart Combat Bot",
                    badge = "QUICK MATCH",
                    icon = "🤖",
                    onClick = onStartAiMatch,
                    testTag = "btn_mode_ai"
                )
            }

            // 3. Artillery Range / Target Trials
            item {
                SleekModeCard(
                    title = "ARTILLERY TRIALS",
                    subtitle = "Practice Wind, Trajectories & Destructible Maps",
                    badge = "PRACTICE",
                    icon = "🎯",
                    onClick = onStartTrials,
                    testTag = "btn_mode_trials"
                )
            }

            // 4. Weapon Armory
            item {
                SleekModeCard(
                    title = "WEAPONS ARSENAL & CODEX",
                    subtitle = "Inspect All 10 Ballistic & Orbital Weapons",
                    badge = "ARMORY",
                    icon = "🚀",
                    onClick = onOpenArmory,
                    testTag = "btn_mode_armory"
                )
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
        Text(
            text = value,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ArsenalQuickPill(
    icon: String,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(68.dp)
            .clickable { onClick() }
            .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = SleekSurface,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = if (isSelected) Brush.linearGradient(listOf(SleekPrimary, SleekPrimaryDark))
            else Brush.linearGradient(listOf(SleekBorder, SleekBorder)),
            width = if (isSelected) 2.dp else 1.5.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = name,
                color = if (isSelected) SleekPrimary else SleekTextMuted,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun SleekModeCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(20.dp))
            .clickable {
                SoundManager.playClick()
                onClick()
            }
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SleekSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(listOf(SleekBorder, SleekSurfaceContainer)),
            width = 1.5.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SleekSurfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            color = SleekTextDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SleekSurfaceVariant
                        ) {
                            Text(
                                text = badge,
                                color = SleekPrimary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = subtitle,
                        color = SleekTextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SleekSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = SleekPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

