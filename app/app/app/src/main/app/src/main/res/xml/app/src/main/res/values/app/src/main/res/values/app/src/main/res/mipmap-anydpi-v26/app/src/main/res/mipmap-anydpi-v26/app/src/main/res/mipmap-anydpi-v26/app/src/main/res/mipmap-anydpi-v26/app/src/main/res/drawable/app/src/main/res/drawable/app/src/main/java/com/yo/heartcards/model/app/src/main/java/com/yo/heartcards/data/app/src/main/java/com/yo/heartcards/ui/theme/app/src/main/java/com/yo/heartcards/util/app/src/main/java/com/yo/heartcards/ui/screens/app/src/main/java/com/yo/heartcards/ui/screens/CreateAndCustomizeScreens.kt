package com.yo.heartcards.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.yo.heartcards.data.ContentRepository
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141118))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
            }
            Text("Add Details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                Text("FREE ✨", color = YoPinkPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Surface(color = Color(0xFFFFD166), shape = RoundedCornerShape(8.dp)) {
                Text("CREATE A ${type.title.uppercase()}", fontWeight = FontWeight.ExtraBold, color = Color.Black, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
            Surface(color = YoSoftRed, shape = RoundedCornerShape(8.dp), modifier = Modifier.offset(y = (-4).dp)) {
                Text("CARD IN YO ❤️!", fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF211C26)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Who is this surprise for?", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Recipient Name (e.g. Meri Pyari Chipkali)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = YoSoftRed, unfocusedBorderColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sender,
                    onValueChange = { sender = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = YoSoftRed, unfocusedBorderColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { showDayMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Day: $day ▾", color = Color.White)
                        }
                        DropdownMenu(expanded = showDayMenu, onDismissRequest = { showDayMenu = false }) {
                            (1..31).forEach { d ->
                                DropdownMenuItem(text = { Text("$d") }, onClick = { day = d; showDayMenu = false })
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1.4f)) {
                        OutlinedButton(
                            onClick = { showMonthMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Month: $month ▾", color = Color.White)
                        }
                        DropdownMenu(expanded = showMonthMenu, onDismissRequest = { showMonthMenu = false }) {
                            ContentRepository.months.forEach { m ->
                                DropdownMenuItem(text = { Text(m) }, onClick = { month = m; showMonthMenu = false })
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                onUpdateDraft(
                    draft.copy(
                        recipientName = name.ifBlank { "Special Someone" },
                        senderName = sender.ifBlank { "Your Secret Admirer" },
                        day = day,
                        month = month,
                        experienceType = type
                    )
                )
                onNext()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Next →", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(18.dp))
        Text("Explore more experiences", color = Color(0xFFBCA9B5), fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ExperienceType.entries) { exp ->
                FilterChip(
                    selected = type == exp,
                    onClick = { type = exp },
                    label = { Text("${exp.emoji} ${exp.title}") }
                )
            }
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
    var showLetterDialog by remember { mutableStateOf(false) }
    var showPoetryPicker by remember { mutableStateOf(false) }
    var showCakeDialog by remember { mutableStateOf(false) }
    var showBondDialog by remember { mutableStateOf(false) }
    var showMascotDialog by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            onUpdateDraft(draft.copy(photoUris = uris.map { it.toString() }))
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val title = uri.lastPathSegment?.substringAfterLast('/') ?: "Custom Song"
            onUpdateDraft(draft.copy(musicUri = uri.toString(), musicTitle = title))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141118))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(14.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
            }
            Text("Customize (100% Free)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Surface(color = YoPinkPrimary, shape = RoundedCornerShape(50)) {
                Text("ALL UNLOCKED", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Text("Make it personal", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Choose music, photos, poetry, passcode & more — sab bilkul free!", color = Color(0xFFBCA9B5), fontSize = 13.sp)
            }

            item { CustomizeRow("🎂 Cake", draft.cakeName) { showCakeDialog = true } }
            item { CustomizeRow("🤝 Bond", draft.bondTags.joinToString(", ")) { showBondDialog = true } }
            item { CustomizeRow("🐰 Companion", draft.mascotName) { showMascotDialog = true } }
            item { CustomizeRow("🌹 Rose Bouquet Notes", "${draft.roseNotes.size} cute bubbles (Tap to edit)") { showNotesDialog = true } }

            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF231E29))) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("⏰ Birthday/Event Countdown", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Switch(checked = draft.showCountdown, onCheckedChange = { onUpdateDraft(draft.copy(showCountdown = it)) })
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF231E29))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🔒 4-Digit Heart Passcode", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Switch(checked = draft.usePasscode, onCheckedChange = { onUpdateDraft(draft.copy(usePasscode = it)) })
                        }
                        if (draft.usePasscode) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.passcode,
                                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) onUpdateDraft(draft.copy(passcode = it)) },
                                label = { Text("Passcode (4 digits)") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF231E29)),
                    modifier = Modifier.fillMaxWidth().clickable { showLetterDialog = true }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("✉️ Letter & Poetry Text (Free Edit)", color = Color.White, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { showPoetryPicker = true }) {
                                Text("✨ Add Poetry", color = Color(0xFFFF85A2))
                            }
                        }
                        Text(draft.letterText, color = Color(0xFFD8C9D2), maxLines = 3, fontSize = 13.sp)
                    }
                }
            }

            item {
                Text("✍️ Letter Font Style", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardFontStyle.entries) { font ->
                        FilterChip(
                            selected = draft.fontStyle == font,
                            onClick = { onUpdateDraft(draft.copy(fontStyle = font)) },
                            label = { Text(font.label) }
                        )
                    }
                }
            }

            item {
                Text("🎨 Card Color & Theme", color = Color.White, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardThemeStyle.entries) { theme ->
                        FilterChip(
                            selected = draft.themeStyle == theme,
                            onClick = { onUpdateDraft(draft.copy(themeStyle = theme)) },
                            label = { Text("${theme.emoji} ${theme.title}") }
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF271F30)),
                    modifier = Modifier.fillMaxWidth().clickable { audioPicker.launch(arrayOf("audio/*")) }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, null, tint = Color(0xFFFFD166), modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Customize Music (FREE ✨)", color = Color.White, fontWeight = FontWeight.Bold)
                            Text(draft.musicTitle, color = Color(0xFFBCA9B5), fontSize = 12.sp)
                        }
                        if (draft.musicUri != null) {
                            TextButton(onClick = { onUpdateDraft(draft.copy(musicUri = null, musicTitle = "Built-in Sweet Melody")) }) {
                                Text("Reset", color = Color(0xFFFF85A2))
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD166)),
                    modifier = Modifier.fillMaxWidth().clickable {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PhotoLibrary, null, tint = Color.Black)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Add upto 5 photos (FREE! Selected: ${draft.photoUris.size}/5)",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (draft.photoUris.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(draft.photoUris) { uriStr ->
                                    AsyncImage(
                                        model = Uri.parse(uriStr),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onPreview,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp)
        ) {
            Text("Preview & Play Card ❤️", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (showLetterDialog) {
        var text by remember { mutableStateOf(draft.letterText) }
        AlertDialog(
            onDismissRequest = { showLetterDialog = false },
            title = { Text("Edit Letter & Message") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onUpdateDraft(draft.copy(letterText = text)); showLetterDialog = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showLetterDialog = false }) { Text("Cancel") } }
        )
    }

    if (showPoetryPicker) {
        AlertDialog(
            onDismissRequest = { showPoetryPicker = false },
            title = { Text("Pick Cute Poetry / Wish ✨") },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ContentRepository.wishesAndPoetry) { wish ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                val combined = if (draft.letterText.isBlank()) wish.text else "${draft.letterText}\n\n${wish.text}"
                                onUpdateDraft(draft.copy(letterText = combined))
                                showPoetryPicker = false
                            }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${wish.category}: ${wish.title}", fontWeight = FontWeight.Bold, color = YoPinkPrimary, fontSize = 13.sp)
                                Tex
