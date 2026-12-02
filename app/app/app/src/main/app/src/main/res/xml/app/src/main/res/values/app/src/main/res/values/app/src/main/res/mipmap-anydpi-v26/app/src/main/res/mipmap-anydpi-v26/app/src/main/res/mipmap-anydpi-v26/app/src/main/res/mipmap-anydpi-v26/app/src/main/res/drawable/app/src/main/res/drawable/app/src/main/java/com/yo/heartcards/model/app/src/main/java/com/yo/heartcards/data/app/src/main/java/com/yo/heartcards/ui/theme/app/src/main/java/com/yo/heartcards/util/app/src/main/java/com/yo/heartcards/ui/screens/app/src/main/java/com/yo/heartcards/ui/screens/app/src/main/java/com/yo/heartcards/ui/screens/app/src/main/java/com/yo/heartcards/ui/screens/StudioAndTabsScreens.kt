package com.yo.heartcards.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yo.heartcards.data.ContentRepository
import com.yo.heartcards.data.PoetryVault
import com.yo.heartcards.model.*
import com.yo.heartcards.ui.theme.*
import com.yo.heartcards.util.CardMusicPlayer
import com.yo.heartcards.util.MediaAndShareUtils
import java.util.Calendar
import java.util.UUID

@Composable
fun WishesAndCardStudioScreen(
    initialText: String?,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val prefs = remember { context.getSharedPreferences("yo_custom_poems", Context.MODE_PRIVATE) }
    val gson = remember { Gson() }

    var customPoems by remember {
        val raw = prefs.getString("poems", null)
        val type = object : TypeToken<List<WishItem>>() {}.type
        val loaded = if (raw != null) runCatching { gson.fromJson<List<WishItem>>(raw, type) }.getOrDefault(emptyList()) else emptyList()
        mutableStateOf(loaded)
    }
    var generatedPoems by remember { mutableStateOf<List<WishItem>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    var showAddPoem by remember { mutableStateOf(false) }

    var headline by remember { mutableStateOf("Dil Se ❤️") }
    var bodyText by remember(initialText) { mutableStateOf(initialText ?: PoetryVault.allItems.first().text) }
    var sender by remember { mutableStateOf("Yours Forever") }
    var theme by remember { mutableStateOf(CardThemeStyle.CUTE_AND_SWEET) }
    var font by remember { mutableStateOf(CardFontStyle.ROMANTIC_SCRIPT) }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    val allPoems = remember(customPoems, generatedPoems) { generatedPoems + customPoems + PoetryVault.allItems }
    val filteredWishes = remember(selectedCategory, search, allPoems) {
        allPoems.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
                (search.isBlank() || it.text.contains(search, true) || it.title.contains(search, true))
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().background(YoBlushBg), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Card & Poetry Studio ✨", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = YoDarkWine)
            Text("Unlimited Love, Romantic Shayari & Card Maker — 100% Free!", fontSize = 13.sp, color = Color.Gray)
        }
        item {
            val isDark = theme.bgTopHex == 0xFF2D1B3D || theme.bgTopHex == 0xFF3E1F2B
            Card(shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(6.dp)) {
                Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(theme.bgTopHex), Color(theme.bgBottomHex)))).padding(20.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (photoUri != null) {
                            AsyncImage(model = Uri.parse(photoUri), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)))
                            Spacer(Modifier.height(10.dp))
                        }
                        Text(headline, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(theme.accentHex), fontFamily = font.toComposeFontFamily())
                        Spacer(Modifier.height(8.dp))
                        Text(bodyText, fontSize = 16.sp, color = if (isDark) Color.White else YoDarkWine, fontFamily = font.toComposeFontFamily(), textAlign = TextAlign.Center)
                        Spacer(Modifier.height(10.dp))
                        Text("— $sender ❤️", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(theme.accentHex), fontFamily = font.toComposeFontFamily())
                    }
                }
            }
        }
        item {
            OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Card Title") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = bodyText, onValueChange = { bodyText = it }, label = { Text("Custom Message / Poetry") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = sender, onValueChange = { sender = it }, label = { Text("Your Name") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(CardThemeStyle.entries) { t -> FilterChip(selected = theme == t, onClick = { theme = t }, label = { Text("${t.emoji} ${t.title}") }) } }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(CardFontStyle.entries) { f -> FilterChip(selected = font == f, onClick = { font = f }, label = { Text(f.label) }) } }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f)) {
                    Text(if (photoUri == null) "📷 Photo" else "📷 Change")
                }
                Button(
                    onClick = {
                        val bmp = MediaAndShareUtils.renderStaticCardBitmap(context, StaticCardDesign(category = selectedCategory, headline = headline, bodyText = bodyText, sender = sender, theme = theme, font = font, photoUri = photoUri))
                        Toast.makeText(context, if (MediaAndShareUtils.saveBitmapToGallery(context, bmp, headline)) "Saved to Gallery! 🎉" else "Failed", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = YoPinkPrimary), modifier = Modifier.weight(1f)
                ) { Text("Save Gallery") }
                Button(
                    onClick = {
                        val bmp = MediaAndShareUtils.renderStaticCardBitmap(context, StaticCardDesign(category = selectedCategory, headline = headline, bodyText = bodyText, sender = sender, theme = theme, font = font, photoUri = photoUri))
                        MediaAndShareUtils.shareBitmap(context, bmp, "$headline\n\n$bodyText\n— $sender (YO ❤️)")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = YoDarkWine), modifier = Modifier.weight(1f)
                ) { Text("Share") }
            }
        }
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Unlimited Love, Romantic & Cute Poetry 💕", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = YoDarkWine)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { generatedPoems = listOf(PoetryVault.generateUnlimitedPoem(headline, selectedCategory)) + generatedPoems },
                    colors = ButtonDefaults.buttonColors(containerColor = YoPinkPrimary), modifier = Modifier.weight(1f)
                ) { Text("🎲 Generate New") }
                OutlinedButton(onClick = { showAddPoem = true }, modifier = Modifier.weight(1f)) { Text("✍️ Add Own") }
            }
            OutlinedTextField(value = search, onValueChange = { search = it }, placeholder = { Text("Search love, shayari, birthday...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PoetryVault.categories) { cat -> FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) }) }
            }
        }
        items(filteredWishes, key = { it.id }) { wish ->
            val fav = favoriteIds.contains(wish.id)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${wish.category} • ${wish.title}", fontWeight = FontWeight.Bold, color = YoPinkPrimary, fontSize = 13.sp)
                        IconButton(onClick = { onToggleFavorite(wish.id) }) { Icon(if (fav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = YoPinkPrimary) }
                    }
                    Text(wish.text, color = YoDarkWine, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { headline = wish.title; bodyText = wish.text; Toast.makeText(context, "Loaded into Card Editor!", Toast.LENGTH_SHORT).show() }) { Text("Use in Card ✍️") }
                        TextButton(onClick = { clipboard.setText(AnnotatedString(wish.text)); Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show() }) { Text("Copy 📋") }
                    }
                }
            }
        }
    }

    if (showAddPoem) {
        var pTitle by remember { mutableStateOf("") }
        var pText by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { showAddPoem = false }, title = { Text("Save Your Own Shayari / Poem ❤️") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pTitle, onValueChange = { pTitle = it }, label = { Text("Title") })
                    OutlinedTextField(value = pText, onValueChange = { pText = it }, label = { Text("Your Poetry / Lines") }, minLines = 4)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pText.isNotBlank()) {
                        val item = WishItem("my_${UUID.randomUUID()}", "Love & Affection", pTitle.ifBlank { "My Shayari" }, pText, true)
                        customPoems = listOf(item) + customPoems
                        prefs.edit().putString("poems", gson.toJson(customPoems)).apply()
                        showAddPoem = false
                    }
                }) { Text("Save") }
            })
    }
}

@Composable
fun MusicTabScreen() {
    val context = LocalContext.current
    val player = remember { CardMusicPlayer(context) }
    var playingUri by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var customSongs by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    DisposableEffect(Unit) { onDispose { player.stop() } }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) customSongs = customSongs + ((uri.lastPathSegment?.substringAfterLast('/') ?: "My Song") to uri.toString())
    }
    Column(modifier = Modifier.fillMaxSize().background(YoBlushBg).padding(16.dp)) {
        Text("Music & Romantic Melodies 🎵", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = YoDarkWine)
        Text("100% Free! Pick MP3 songs from your phone.", fontSize = 13.sp, color = Color.Gray)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { picker.launch(arrayOf("audio/*")) }, colors = ButtonDefaults.buttonColors(containerColor = YoPinkPrimary), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.LibraryMusic, null); Spacer(Modifier.width(8.dp)); Text("Pick Custom Song from Phone (FREE)")
        }
        Spacer(Modifier.height(16.dp))
        (listOf("Built-in Sweet Chime Melody" to null) + customSongs).forEach { (title, uri) ->
            val active = isPlaying && playingUri == uri
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MusicNote, null, tint = YoPinkPrimary); Spacer(Modifier.width(12.dp))
                    Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), color = YoDarkWine)
                    IconButton(onClick = { if (active) { player.stop(); isPlaying = false } else { playingUri = uri; isPlaying = true; player.play(uri, false) } }) {
                        Icon(if (active) Icons.Default.PauseCircle else Icons.Default.PlayCircle, null, tint = YoPinkPrimary, modifier = Modifier.size(34.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun RemindersTabScreen(reminders: List<ReminderItem>, onAddReminder: (ReminderItem) -> Unit, onDeleteReminder: (String) -> Unit) {
    var showAdd by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().background(YoBlushBg).padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text("Special Day Reminders 📅", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = YoDarkWine); Text("Never miss a birthday or anniversary!", fontSize = 13.sp, color = Color.Gray) }
            FloatingActionButton(onClick = { showAdd = true }, containerColor = YoPinkPrimary, contentColor = Color.White) { Icon(Icons.Default.Add, null) }
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(reminders, key = { it.id }) { item ->
                val daysLeft = remember(item) {
                    val now = Calendar.getInstance()
                    val target = Calendar.getInstance().apply { set(Calendar.MONTH, item.monthIndex); set(Calendar.DAY_OF_MONTH, item.day.coerceIn(1, 28)); if (before(now)) add(Calendar.YEAR, 1) }
                    ((target.timeInMillis - now.timeInMillis) / 86400000).coerceAtLeast(0)
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.personName} • ${item.occasion}", fontWeight = FontWeight.Bold, color = YoDarkWine)
                            Text("${item.day} ${ContentRepository.months[item.monthIndex]} • In $daysLeft days", color = YoPinkPrimary, fontSize = 13.sp)
                        }
                        IconButton(onClick = { onDeleteReminder(item.id) }) { Icon(Icons.Default.Delete, null, tint = Color.Gray) }
                    }
                }
            }
        }
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }; var occ by remember { mutableStateOf("Birthday") }; var day by remember { mutableStateOf("14") }; var mIdx by remember { mutableIntStateOf(1) }
        AlertDialog(onDismissRequest = { showAdd = false }, title = { Text("Add Reminder") }, text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Person Name") })
                OutlinedTextField(value = occ, onValueChange = { occ = it }, label = { Text("Occasion") })
                OutlinedTextField(value = day, onValueChange = { if (it.all(Char::isDigit)) day = it }, label = { Text("Day (1-31)") })
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(ContentRepository.months.indices.toList()) { i -> FilterChip(selected = mIdx == i, onClick = { mIdx = i }, label = { Text(ContentRepository.months[i].take(3)) }) } }
            }
        }, confirmButton = { Button(onClick = { if (name.isNotBlank()) { onAddReminder(ReminderItem(personName = name, occasion = occ, day = day.toIntOrNull()?.coerceIn(1, 31) ?: 1, monthIndex = mIdx)); showAdd = false } }) { Text("Save") } })
    }
}

@Composable
fun SavedHistoryScreen(savedCards: List<CardData>, onPlayCard: (CardData) -> Unit, onDeleteCard: (String) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(YoBlushBg)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = YoDarkWine) }
            Text("My Saved Cards (${savedCards.size})", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = YoDarkWine)
        }
        if (savedCards.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No saved cards yet! Create one for free ❤️", color = Color.Gray) }
        else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(savedCards, key = { it.id }) { card ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().clickable { onPlayCard(card) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(card.experienceType.emoji, fontSize = 30.sp); Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("For ${card.recipientName}", fontWeight = FontWeight.Bold, color = YoDarkWine)
                            Text("${card.experienceType.title} • ${card.themeStyle.title}", fontSize = 12.sp, color = YoPinkPrimary)
                        }
                        IconButton(onClick = { onDeleteCard(card.id) }) { Icon(Icons.Default.Delete, null, tint = Color.Gray) }
                    }
                }
            }
        }
    }
}
