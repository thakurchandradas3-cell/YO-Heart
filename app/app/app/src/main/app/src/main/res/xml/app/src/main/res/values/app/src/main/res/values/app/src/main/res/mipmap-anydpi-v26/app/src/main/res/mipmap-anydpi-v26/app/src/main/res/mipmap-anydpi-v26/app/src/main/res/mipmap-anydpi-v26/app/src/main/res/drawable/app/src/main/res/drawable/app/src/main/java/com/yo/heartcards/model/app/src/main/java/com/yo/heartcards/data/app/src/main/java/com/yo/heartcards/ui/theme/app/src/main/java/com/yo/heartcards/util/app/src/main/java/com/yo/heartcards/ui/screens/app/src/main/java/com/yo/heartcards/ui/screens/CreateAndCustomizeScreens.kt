package com.yo.heartcards.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.yo.heartcards.data.ContentRepository
import com.yo.heartcards.data.PoetryVault
import com.yo.heartcards.model.*
import com.yo.heartcards.ui.theme.*

@Composable
fun AddDetailsScreen(
    draft: CardData,
    onUpdateDraft: (CardData) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var name by remember(draft.id) { mutableStateOf(draft.recipientName) }
    var sender by remember(draft.id) { mutableStateOf(draft.senderName) }
    var day by remember(draft.id) { mutableIntStateOf(draft.day) }
    var month by remember(draft.id) { mutableStateOf(draft.month) }
    var type by remember(draft.id) { mutableStateOf(draft.experienceType) }
    var showDayMenu by remember { mutableStateOf(false) }
    var showMonthMenu by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF141118)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) }
            Text("Add Details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                Text("FREE ✨", color = YoPinkPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Surface(color = Color(0xFFFFD166), shape = RoundedCornerShape(8.dp)) {
                Text("CREATE A ${type.title.uppercase()}", fontWeight = FontWeight.ExtraBold, color = Color.Black, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
            Surface(color = YoSoftRed, shape = RoundedCornerShape(8.dp), modifier = Modifier.offset(y = (-4).dp)) {
                Text("CARD IN YO ❤️!", fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF211C26)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Who is this surprise for?", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Recipient Name") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = YoSoftRed, unfocusedBorderColor = Color.Gray),
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sender, onValueChange = { sender = it }, label = { Text("Your Name") }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = YoSoftRed, unfocusedBorderColor = Color.Gray),
                    modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { showDayMenu = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Day: $day ▾", color = Color.White) }
                        DropdownMenu(expanded = showDayMenu, onDismissRequest = { showDayMenu = false }) {
                            (1..31).forEach { d -> DropdownMenuItem(text = { Text("$d") }, onClick = { day = d; showDayMenu = false }) }
                        }
                    }
                    Box(modifier = Modifier.weight(1.4f)) {
                        OutlinedButton(onClick = { showMonthMenu = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Month: $month ▾", color = Color.White) }
                        DropdownMenu(expanded = showMonthMenu, onDismissRequest = { showMonthMenu = false }) {
                            ContentRepository.months.forEach { m -> DropdownMenuItem(text = { Text(m) }, onClick = { month = m; showMonthMenu = false }) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                onUpdateDraft(draft.copy(recipientName = name.ifBlank { "Special Someone" }, senderName = sender.ifBlank { "Your Secret Admirer" }, day = day, month = month, experienceType = type))
                onNext()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Next →", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(16.dp))
        Text("Explore more experiences", color = Color(0xFFBCA9B5), fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ExperienceType.entries) { exp -> FilterChip(selected = type == exp, onClick = { type = exp }, label = { Text("${exp.emoji} ${exp.title}") }) }
        }
    }
}

@Composable
fun CustomizeScreen(
    draft: CardData,
    onUpdateDraft: (CardData) -> Unit,
    onBack: () -> Unit,
    onPreview: () -> Unit
) {
    val context = LocalContext.current
    var dialogType by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            uris.forEach { runCatching { context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
            onUpdateDraft(draft.copy(photoUris = uris.map { it.toString() }))
        }
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            onUpdateDraft(draft.copy(musicUri = uri.toString(), musicTitle = uri.lastPathSegment?.substringAfterLast('/') ?: "Custom Song"))
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF141118))) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) }
            Text("Customize (100% Free)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Surface(color = YoPinkPrimary, shape = RoundedCornerShape(50)) {
                Text("ALL UNLOCKED", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                Text("Make it personal", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Set your own password, music, 5 photos & unlimited poetry!", color = Color(0xFFBCA9B5), fontSize = 13.sp)
            }
            item { CustomizeRow("🎂 Cake", draft.cakeName) { dialogType = "cake" } }
            item { CustomizeRow("🤝 Bond", draft.bondTags.joinToString(", ")) { dialogType = "bond" } }
            item { CustomizeRow("🐰 Companion", draft.mascotName) { dialogType = "mascot" } }
            item { CustomizeRow("🌹 Rose Bouquet Notes", "${draft.roseNotes.size} notes (Tap to edit)") { dialogType = "notes" } }
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF231E29))) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("⏰ Birthday/Event Countdown", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Switch(checked = draft.showCountdown, onCheckedChange = { onUpdateDraft(draft.copy(showCountdown = it)) })
                    }
                }
            }
            // Custom 4-Digit Password Editor (Tap to set ANY PIN!)
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF231E29))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🔒 Custom Passcode Lock", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Switch(checked = draft.usePasscode, onCheckedChange = { onUpdateDraft(draft.copy(usePasscode = it)) })
                        }
                        if (draft.usePasscode) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                repeat(4) { i ->
                                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(YoPinkPrimary), contentAlignment = Alignment.Center) {
                                        Text(draft.passcode.getOrNull(i)?.toString() ?: "-", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                OutlinedButton(onClick = { dialogType = "pin" }, shape = RoundedCornerShape(50)) {
                                    Text("Change PIN ✏️", color = Color(0xFFFF85A2), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF231E29)), modifier = Modifier.fillMaxWidth().clickable { dialogType = "letter" }) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("✉️ Letter & Poetry", color = Color.White, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { dialogType = "poetry" }) { Text("✨ Unlimited Poetry", color = Color(0xFFFF85A2)) }
                        }
                        Text(draft.letterText, color = Color(0xFFD8C9D2), maxLines = 3, fontSize = 13.sp)
                    }
                }
            }
            item {
                Text("✍️ Font Style", color = Color.White, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardFontStyle.entries) { f -> FilterChip(selected = draft.fontStyle == f, onClick = { onUpdateDraft(draft.copy(fontStyle = f)) }, label = { Text(f.label) }) }
                }
                Text("🎨 Color Theme", color = Color.White, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardThemeStyle.entries) { t -> FilterChip(selected = draft.themeStyle == t, onClick = { onUpdateDraft(draft.copy(themeStyle = t)) }, label = { Text("${t.emoji} ${t.title}") }) }
                }
            }
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF271F30)), modifier = Modifier.fillMaxWidth().clickable { audioPicker.launch(arrayOf("audio/*")) }) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, null, tint = Color(0xFFFFD166), modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Customize Music (FREE ✨)", color = Color.White, fontWeight = FontWeight.Bold)
                            Text(draft.musicTitle, color = Color(0xFFBCA9B5), fontSize = 12.sp)
                        }
                        if (draft.musicUri != null) TextButton(onClick = { onUpdateDraft(draft.copy(musicUri = null, musicTitle = "Built-in Sweet Melody")) }) { Text("Reset", color = Color(0xFFFF85A2)) }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD166)), modifier = Modifier.fillMaxWidth().clickable { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PhotoLibrary, null, tint = Color.Black)
                            Spacer(Modifier.width(10.dp))
                            Text("Add upto 5 photos (FREE! ${draft.photoUris.size}/5)", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        if (draft.photoUris.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(draft.photoUris) { AsyncImage(model = Uri.parse(it), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp))) }
                            }
                        }
                    }
                }
            }
        }
        Button(
            onClick = {
                val safePin = if (draft.passcode.length == 4) draft.passcode else "1234"
                onUpdateDraft(draft.copy(passcode = safePin))
                onPreview()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp)
        ) { Text("Preview & Play Card ❤️", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
    }

    when (dialogType) {
        "pin" -> {
            var newPin by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { dialogType = null }, title = { Text("Set Your Own 4-Digit Password 🔒") },
                text = {
                    OutlinedTextField(
                        value = newPin, onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                        placeholder = { Text("Enter any 4 digits (e.g. 1402)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = { Button(enabled = newPin.length == 4, onClick = { onUpdateDraft(draft.copy(passcode = newPin)); dialogType = null }) { Text("Save PIN") } },
                dismissButton = { TextButton(onClick = { dialogType = null }) { Text("Cancel") } })
        }
        "letter" -> {
            var text by remember { mutableStateOf(draft.letterText) }
            AlertDialog(onDismissRequest = { dialogType = null }, title = { Text("Edit Letter") }, text = { OutlinedTextField(value = text, onValueChange = { text = it }, minLines = 5, modifier = Modifier.fillMaxWidth()) },
                confirmButton = { Button(onClick = { onUpdateDraft(draft.copy(letterText = text)); dialogType = null }) { Text("Save") } },
                dismissButton = { TextButton(onClick = { dialogType = null }) { Text("Cancel") } })
        }
        "poetry" -> {
            var gen by remember { mutableStateOf<WishItem?>(null) }
            AlertDialog(onDismissRequest = { dialogType = null }, title = { Text("Romantic & Cute Poetry ✨") }, text = {
                Column {
                    Button(onClick = { gen = PoetryVault.generateUnlimitedPoem(draft.recipientName, "Love & Affection") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = YoPinkPrimary)) {
                        Text("🎲 Generate New Love Poem")
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val list = if (gen != null) listOf(gen!!) + PoetryVault.allItems else PoetryVault.allItems
                        items(list) { wish ->
                            Card(modifier = Modifier.fillMaxWidth().clickable {
                                val combined = if (draft.letterText.isBlank()) wish.text else "${draft.letterText}\n\n${wish.text}"
                                onUpdateDraft(draft.copy(letterText = combined)); dialogType = null
                            }) { Column(modifier = Modifier.padding(10.dp)) { Text("${wish.category}: ${wish.title}", fontWeight = FontWeight.Bold, color = YoPinkPrimary, fontSize = 13.sp); Text(wish.text, fontSize = 12.sp) } }
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { dialogType = null }) { Text("Close") } })
        }
        "cake" -> AlertDialog(onDismissRequest = { dialogType = null }, title = { Text("Choose Cake") }, text = {
            Column { ContentRepository.cakeOptions.forEach { c -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onUpdateDraft(draft.copy(cakeName = c)); dialogType = null }.padding(8.dp)) { RadioButton(selected = draft.cakeName == c, onClick = { onUpdateDraft(draft.copy(cakeName = c)); dialogType = null }); Text(c) } } }
        }, confirmButton = {})
        "mascot" -> AlertDialog(onDismissRequest = { dialogType = null }, title = { Text("Choose Companion") }, text = {
            Column { ContentRepository.mascotOptions.forEach { m -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onUpdateDraft(draft.copy(mascotName = m)); dialogType = null }.padding(8.dp)) { RadioButton(selected = draft.mascotName == m, onClick = { onUpdateDraft(draft.copy(mascotName = m)); dialogType = null }); Text(m) } } }
        }, confirmButton = {})
        "bond" -> {
            val selected = remember { draft.bondTags.toMutableStateList() }
            AlertDialog(onDismissRequest = { dialogType = null }, title = { Text("Select Bond Tags") }, text = {
                Column { ContentRepository.availableBondTags.forEach { t -> val ch = selected.contains(t); Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { if (ch) selected.remove(t) else selected.add(t) }) { Checkbox(checked = ch, onCheckedChange = { if (it) selected.add(t) else selected.remove(t) }); Text(t) } } }
            }, confirmButton = { Button(onClick = { if (selected.isNotEmpty()) onUpdateDraft(draft.copy(bondTags = selected.toList())); dialogType = null }) { Text("Apply") } })
        }
        "notes" -> {
            var raw by remember { mutableStateOf(draft.roseNotes.joinToString("\n")) }
            AlertDialog(onDismissRequest = { dialogType = null }, title = { Text("Edit Rose Notes (1 per line)") }, text = { OutlinedTextField(value = raw, onValueChange = { raw = it }, minLines = 6, modifier = Modifier.fillMaxWidth()) },
                confirmButton = { Button(onClick = { val l = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(6); if (l.isNotEmpty()) onUpdateDraft(draft.copy(roseNotes = l)); dialogType = null }) { Text("Save") } })
        }
    }
}

@Composable
private fun CustomizeRow(title: String, value: String, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF231E29)), modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(value.take(22), color = Color(0xFFBCA9B5), fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Default.ChevronRight, null, tint = Color.White)
            }
        }
    }
}
