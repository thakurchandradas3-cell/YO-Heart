package com.yo.heartcards.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yo.heartcards.data.ContentRepository
import com.yo.heartcards.model.CardTemplate
import com.yo.heartcards.model.ExperienceType
import com.yo.heartcards.ui.theme.*

@Composable
fun HomeScreen(
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenHistory: () -> Unit,
    onStartCreate: (ExperienceType, CardTemplate?) -> Unit,
    onOpenStudioWithWish: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<ExperienceType?>(null) }
    var showOnlyFavs by remember { mutableStateOf(false) }

    val filteredTemplates = remember(searchQuery, selectedType, showOnlyFavs, favoriteIds) {
        ContentRepository.templates.filter { tpl ->
            val matchType = selectedType == null || tpl.type == selectedType
            val matchFav = !showOnlyFavs || favoriteIds.contains(tpl.id)
            val matchQuery = searchQuery.isBlank() ||
                tpl.defaultTitle.contains(searchQuery, true) ||
                tpl.type.title.contains(searchQuery, true) ||
                tpl.defaultLetter.contains(searchQuery, true)
            matchType && matchFav && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(YoBlushBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(44.dp).clickable { onOpenMenu() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = YoDarkWine)
                    }
                }

                Text(
                    "YO ❤️",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = YoPinkPrimary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, YoSoftRed)
                    ) {
                        Text(
                            "✨ ALL FREE",
                            color = YoPinkPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, YoSoftRed),
                        modifier = Modifier.size(38.dp).clickable { onOpenHistory() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.History, contentDescription = "Saved Cards", tint = YoPinkPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Write a Letter They'll Cherish",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = YoDarkWine
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onStartCreate(ExperienceType.BIRTHDAY, null) },
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, YoSoftRed),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
                ) {
                    Text("Create Now ❤️", color = YoSoftRed, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search templates, love, birthday...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = YoPinkPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = YoPinkPrimary,
                        unfocusedBorderColor = YoLightPinkPill
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showOnlyFavs = !showOnlyFavs },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (showOnlyFavs) YoPinkPrimary else Color.White)
                ) {
                    Icon(
                        if (showOnlyFavs) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorites",
                        tint = if (showOnlyFavs) Color.White else YoPinkPrimary
                    )
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text("All (${ContentRepository.templates.size})") }
                    )
                }
                items(ExperienceType.entries) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                        label = { Text("${type.emoji} ${type.title}") }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("You will love this ✨", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = YoDarkWine)
                Surface(color = YoLightPinkPill, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "${filteredTemplates.size} CARDS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = YoPinkPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        items(filteredTemplates, key = { it.id }) { template ->
            val isFav = favoriteIds.contains(template.id)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color(0xFF130B14)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(155.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(template.defaultTheme.bgTopHex),
                                            Color(template.defaultTheme.bgBottomHex)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(template.type.emoji, fontSize = 36.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    template.defaultTitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(template.defaultTheme.accentHex)
                                )
                                Text("Tap Make it", fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                        IconButton(
                            onClick = { onToggleFavorite(template.id) },
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        ) {
                            Icon(
                                if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) Color(0xFFFF4D6D) else Color.White
                            )
                        }
                        Surface(
                            color = Color(0xFFFFE0EA),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                        ) {
                            Text(
                                "FREE",
                                color = YoPinkPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(template.type.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = YoDarkWine)
                                Text(template.type.subtitle, fontSize = 13.sp, color = YoSoftRed, fontWeight = FontWeight.Medium)
                            }
                            OutlinedButton(
                                onClick = { onStartCreate(template.type, template) },
                                shape = RoundedCornerShape(50),
                                border = androidx.compose.foundation.BorderStroke(1.dp, YoSoftRed)
                            ) {
                                Text("Make it ↗", color = YoSoftRed, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(template.type.description, fontSize = 13.sp, color = Color(0xFF6B4F5B))
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    "Cute Poetry & Wishes (Free to Use) ✍️",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = YoDarkWine,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ContentRepository.wishesAndPoetry.take(6)) { wish ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .width(250.dp)
                                .border(1.dp, YoLightPinkPill, RoundedCornerShape(18.dp))
                                .clickable { onOpenStudioWithWish(wish.text) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    "${wish.category} • ${wish.title}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = YoPinkPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(wish.text, maxLines = 4, fontSize = 13.sp, color = YoDarkWine)
                                Spacer(Modifier.height(8.dp))
                                Text("Tap to make card →", fontSize = 12.sp, color = YoSoftRed, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
