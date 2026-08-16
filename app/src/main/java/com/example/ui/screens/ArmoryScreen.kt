package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CharacterId
import com.example.model.Weapon
import com.example.model.WeaponArsenal
import com.example.ui.theme.*

@Composable
fun ArmoryScreen(
    userCoins: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weaponsList = remember {
        val all = mutableListOf<Weapon>()
        all.addAll(WeaponArsenal.getDefaultWeapons(CharacterId.SHADOW_PANTHER))
        all.addAll(WeaponArsenal.getDefaultWeapons(CharacterId.GRIZZLY_HEAVY).filter { it.isSpecial })
        all.addAll(WeaponArsenal.getDefaultWeapons(CharacterId.COMMANDER_FOX).filter { it.isSpecial })
        all.distinctBy { it.id }
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilledTonalIconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("armory_btn_back"),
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
                            text = "TACTICAL ARSENAL CODEX",
                            color = SleekTextDark,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Ballistic profiles, explosive radii and ordnance specs",
                            color = SleekTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            items(weaponsList) { weapon ->
                WeaponDetailCard(weapon = weapon)
            }
        }
    }
}

@Composable
private fun WeaponDetailCard(weapon: Weapon) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SleekSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = if (weapon.isSpecial) Brush.horizontalGradient(listOf(SleekPrimary, SleekGold))
            else Brush.horizontalGradient(listOf(SleekBorder, SleekSurfaceContainer)),
            width = if (weapon.isSpecial) 2.dp else 1.2.dp
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SleekSurfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = weapon.icon, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = weapon.name,
                                color = SleekTextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            if (weapon.isSpecial) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SleekSurfaceVariant
                                ) {
                                    Text(
                                        text = "SIGNATURE",
                                        color = SleekPrimary,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = weapon.description,
                            color = SleekTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Specs Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecBadge(
                    label = "DAMAGE",
                    value = if (weapon.damage < 0) "+40 HP" else "${weapon.damage} DMG",
                    color = if (weapon.damage < 0) SleekPrimary else SleekRed,
                    modifier = Modifier.weight(1f)
                )
                SpecBadge(
                    label = "BLAST RADIUS",
                    value = "${weapon.explosionRadius.toInt()}m",
                    color = SleekGold,
                    modifier = Modifier.weight(1f)
                )
                val ammoText = if (weapon.maxAmmo < 0) "UNLIMITED" else "${weapon.maxAmmo} ROUNDS"
                SpecBadge(
                    label = "CAPACITY",
                    value = ammoText,
                    color = SleekBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SpecBadge(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = SleekSurfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = SleekTextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(text = value, color = color, fontSize = 11.sp, fontWeight = FontWeight.Black)
        }
    }
}

