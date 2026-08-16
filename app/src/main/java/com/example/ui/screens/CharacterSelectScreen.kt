package com.example.ui.screens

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun CharacterSelectScreen(
    gameMode: GameMode,
    onBack: () -> Unit,
    onStartMatch: (
        p1Char: CharacterId,
        p2Char: CharacterId,
        p1Name: String,
        p2Name: String,
        botDiff: BotDifficulty,
        theme: MapTheme
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var p1Char by remember { mutableStateOf(CharacterId.SHADOW_PANTHER) }
    var p2Char by remember { mutableStateOf(CharacterId.GRIZZLY_HEAVY) }
    var p1Name by remember { mutableStateOf("Operative Nyx") }
    var p2Name by remember { mutableStateOf(if (gameMode == GameMode.PASS_AND_PLAY) "Player 2" else "Iron Boris") }
    var botDiff by remember { mutableStateOf(BotDifficulty.VETERAN) }
    var selectedTheme by remember { mutableStateOf(MapTheme.NEON_CANYON) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilledTonalIconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("btn_back"),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = SleekSurface,
                            contentColor = SleekPrimary
                        )
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = SleekPrimary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = when (gameMode) {
                                GameMode.PASS_AND_PLAY -> "PASS & PLAY PVP SETUP"
                                GameMode.AI_VERSUS -> "TACTICAL AI MATCH SETUP"
                                GameMode.ARTILLERY_RANGE -> "ARTILLERY TRIALS SETUP"
                            },
                            color = SleekTextDark,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Choose your operatives, loadouts and battleground",
                            color = SleekTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // PLAYER 1 SELECTION
            item {
                Text(
                    text = "PLAYER 1 OPERATIVE",
                    color = SleekPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CharacterCatalog.CHARACTERS) { char ->
                        CharacterSelectablePill(
                            profile = char,
                            isSelected = char.id == p1Char,
                            onSelect = {
                                p1Char = char.id
                                p1Name = "Operative ${char.name}"
                                SoundManager.playClick()
                            }
                        )
                    }
                }
            }

            // PLAYER 2 / AI SELECTION (if not training trials)
            if (gameMode != GameMode.ARTILLERY_RANGE) {
                item {
                    Text(
                        text = if (gameMode == GameMode.PASS_AND_PLAY) "PLAYER 2 OPERATIVE" else "OPPONENT BOT OPERATIVE",
                        color = SleekRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(CharacterCatalog.CHARACTERS) { char ->
                            CharacterSelectablePill(
                                profile = char,
                                isSelected = char.id == p2Char,
                                onSelect = {
                                    p2Char = char.id
                                    p2Name = if (gameMode == GameMode.PASS_AND_PLAY) "Player 2" else "Bot ${char.name}"
                                    SoundManager.playClick()
                                }
                            )
                        }
                    }
                }
            }

            // AI DIFFICULTY (if AI mode)
            if (gameMode == GameMode.AI_VERSUS) {
                item {
                    Text(
                        text = "AI TACTICAL DIFFICULTY",
                        color = SleekPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BotDifficulty.values().forEach { diff ->
                            val isSelected = botDiff == diff
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    botDiff = diff
                                    SoundManager.playClick()
                                },
                                label = { Text(diff.name, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SleekPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = SleekSurface,
                                    labelColor = SleekTextDark
                                )
                            )
                        }
                    }
                }
            }

            // BATTLEGROUND MAP THEME
            item {
                Text(
                    text = "BATTLE ARENA THEME",
                    color = SleekPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MapTheme.values().forEach { theme ->
                        val isSelected = selectedTheme == theme
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedTheme = theme
                                SoundManager.playClick()
                            },
                            label = { Text(theme.title, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SleekPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = SleekSurface,
                                labelColor = SleekTextDark
                            )
                        )
                    }
                }
            }

            // ACTIVE OPERATIVE STATS PREVIEW
            item {
                val p1Profile = CharacterCatalog.get(p1Char)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekSurface),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(SleekBorder, SleekSurfaceContainer)),
                        width = 1.5.dp
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SleekSurfaceContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = p1Profile.badgeIcon, fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = "${p1Profile.callsign} (${p1Profile.name})", color = SleekTextDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = p1Profile.title, color = SleekPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "✨ Passive: ${p1Profile.passiveName}", color = SleekPrimaryDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(text = p1Profile.passiveDesc, color = SleekTextMuted, fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "💥 Signature: ${p1Profile.specialWeaponName}", color = SleekRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(text = p1Profile.specialWeaponDesc, color = SleekTextMuted, fontSize = 11.sp)
                    }
                }
            }

            // START BUTTON
            item {
                Button(
                    onClick = {
                        SoundManager.playVictory()
                        onStartMatch(p1Char, p2Char, p1Name, p2Name, botDiff, selectedTheme)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(10.dp, RoundedCornerShape(24.dp))
                        .testTag("btn_deploy_match"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SleekPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DEPLOY TO BATTLEFIELD",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterSelectablePill(
    profile: CharacterProfile,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(135.dp)
            .clickable { onSelect() }
            .shadow(if (isSelected) 6.dp else 1.dp, RoundedCornerShape(16.dp))
            .testTag("pill_char_${profile.id.name}"),
        shape = RoundedCornerShape(16.dp),
        color = SleekSurface,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = if (isSelected) Brush.linearGradient(listOf(SleekPrimary, SleekPrimaryDark))
            else Brush.linearGradient(listOf(SleekBorder, SleekBorder)),
            width = if (isSelected) 2.5.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) SleekSurfaceContainer else SleekSurfaceVariant)
            ) {
                Image(
                    painter = painterResource(id = profile.imageRes),
                    contentDescription = profile.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${profile.badgeIcon} ${profile.name}",
                color = SleekTextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                text = "HP: ${profile.maxHp}",
                color = SleekPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            )
        }
    }
}

