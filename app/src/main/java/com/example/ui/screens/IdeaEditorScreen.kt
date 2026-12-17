package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.catalog.CreatorInspirationCatalog
import com.example.data.local.ContentIdeaEntity
import com.example.data.local.CreatorPresetEntity
import com.example.data.model.ContentPillar
import com.example.data.model.ContentStage
import com.example.data.model.CreatorProductionSteps
import com.example.data.model.PlatformCategory
import com.example.data.model.PresetType
import com.example.ui.EditorPrefill
import com.example.ui.components.formatScheduleDateIndonesian
import com.example.ui.components.platformIcon
import com.example.ui.theme.LocalCreatorColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IdeaEditorScreen(
    ideaId: Long?,
    prefill: EditorPrefill?,
    presets: List<CreatorPresetEntity>,
    loadIdea: suspend (Long) -> ContentIdeaEntity?,
    onBack: () -> Unit,
    onSave: (ContentIdeaEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onCopyCaption: (ContentIdeaEntity) -> Unit,
    onRepurpose: (ContentIdeaEntity, PlatformCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var existingIdea by remember { mutableStateOf<ContentIdeaEntity?>(null) }
    var isLoaded by remember { mutableStateOf(ideaId == null) }

    var platform by remember { mutableStateOf(prefill?.platform ?: PlatformCategory.INSTAGRAM) }
    var format by remember { mutableStateOf(prefill?.format ?: PlatformCategory.INSTAGRAM.formats.first()) }
    var pillar by remember { mutableStateOf(prefill?.pillar ?: ContentPillar.EDUKASI) }
    var stage by remember { mutableStateOf(ContentStage.IDEA) }
    var title by remember { mutableStateOf(prefill?.title ?: "") }
    var hook by remember { mutableStateOf(prefill?.hook ?: "") }
    var body by remember { mutableStateOf(prefill?.body ?: "") }
    var cta by remember { mutableStateOf(prefill?.cta ?: "") }
    var hashtags by remember { mutableStateOf(prefill?.hashtags ?: "") }
    var visualNotes by remember { mutableStateOf(prefill?.visualNotes ?: "") }
    var scheduledAtMillis by remember { mutableStateOf<Long?>(null) }
    var scheduledTimeLabel by remember { mutableStateOf("") }
    var checklistMask by remember { mutableIntStateOf(0) }
    var isPinned by remember { mutableStateOf(false) }

    var showHookSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showRepurposeSheet by remember { mutableStateOf(false) }
    var showTitleError by remember { mutableStateOf(false) }

    LaunchedEffect(ideaId) {
        if (ideaId != null && ideaId > 0L) {
            val loaded = loadIdea(ideaId)
            if (loaded != null) {
                existingIdea = loaded
                platform = loaded.platform
                format = loaded.format
                pillar = loaded.pillar
                stage = loaded.stage
                title = loaded.title
                hook = loaded.hook
                body = loaded.body
                cta = loaded.cta
                hashtags = loaded.hashtags
                visualNotes = loaded.visualNotes
                scheduledAtMillis = loaded.scheduledAtMillis
                scheduledTimeLabel = loaded.scheduledTimeLabel
                checklistMask = loaded.checklistMask
                isPinned = loaded.isPinned
            }
            isLoaded = true
        }
    }

    fun buildCurrentEntity(): ContentIdeaEntity {
        val base = existingIdea
        return ContentIdeaEntity(
            id = base?.id ?: 0L,
            title = title.trim().ifBlank { hook.trim().take(42).ifBlank { "Ide Konten ${platform.label}" } },
            platform = platform,
            format = format,
            pillar = pillar,
            stage = stage,
            hook = hook.trim(),
            body = body.trim(),
            cta = cta.trim(),
            hashtags = hashtags.trim(),
            visualNotes = visualNotes.trim(),
            scheduledAtMillis = scheduledAtMillis,
            scheduledTimeLabel = scheduledTimeLabel.trim(),
            checklistMask = checklistMask,
            isPinned = isPinned,
            createdAtMillis = base?.createdAtMillis ?: System.currentTimeMillis(),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    val creatorColors = LocalCreatorColors.current
    val savedCtas = remember(presets) { presets.filter { it.type == PresetType.CTA } }
    val savedTags = remember(presets) { presets.filter { it.type == PresetType.HASHTAG } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingIdea != null) "Edit Ide Konten" else "Tulis Ide Baru",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onCopyCaption(buildCurrentEntity()) },
                        modifier = Modifier.testTag("copy_editor_idea_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Salin naskah lengkap"
                        )
                    }
                    if (existingIdea != null) {
                        IconButton(
                            onClick = { showRepurposeSheet = true },
                            modifier = Modifier.testTag("repurpose_editor_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Olak ulang ke platform lain"
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_idea_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus ide"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (!isLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Memuat ide...", style = MaterialTheme.typography.bodyMedium)
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "platform_section") {
                    EditorSectionCard(title = "1. Mau tayang di mana?") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlatformCategory.entries.forEach { item ->
                                val selected = platform == item
                                val accent = creatorColors.accentFor(item)
                                val container = creatorColors.containerFor(item)

                                Surface(
                                    onClick = {
                                        platform = item
                                        if (format !in item.formats) {
                                            format = item.formats.first()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("editor_platform_${item.name.lowercase()}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) container else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = platformIcon(item),
                                            contentDescription = null,
                                            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = platform.helperHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "Pilih format konten:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            platform.formats.forEach { fmt ->
                                FilterChip(
                                    selected = format == fmt,
                                    onClick = { format = fmt },
                                    label = { Text(fmt) }
                                )
                            }
                        }
                    }
                }

                item(key = "topic_stage_section") {
                    EditorSectionCard(title = "2. Topik, Pilar & Tahap") {
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                showTitleError = false
                            },
                            label = { Text("Judul atau topik utama") },
                            placeholder = { Text("Misal: 3 cara cepat bikin Reels yang bikin betah nonton") },
                            isError = showTitleError,
                            supportingText = if (showTitleError) {
                                { Text("Isi judul atau kalimat hook supaya mudah dicari nanti.") }
                            } else null,
                            singleLine = false,
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("idea_title_input")
                        )

                        Text(
                            text = "Jenis konten (Pilar):",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ContentPillar.entries) { p ->
                                FilterChip(
                                    selected = pillar == p,
                                    onClick = { pillar = p },
                                    label = { Text(p.label) }
                                )
                            }
                        }

                        Text(
                            text = "Tahap saat ini:",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ContentStage.entries.forEach { s ->
                                val stageColor = creatorColors.colorFor(s)
                                FilterChip(
                                    selected = stage == s,
                                    onClick = { stage = s },
                                    label = { Text(s.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = stageColor.copy(alpha = 0.16f),
                                        selectedLabelColor = stageColor
                                    )
                                )
                            }
                        }
                    }
                }

                item(key = "script_section") {
                    EditorSectionCard(title = "3. Hook & Isi Naskah") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kalimat Pembuka (Hook)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            TextButton(
                                onClick = { showHookSheet = true },
                                modifier = Modifier.testTag("pick_hook_sheet_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ambil dari Bank Hook")
                            }
                        }

                        OutlinedTextField(
                            value = hook,
                            onValueChange = { hook = it },
                            placeholder = { Text("Kalimat pertama untuk menahan perhatian di 3 detik awal...") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("idea_hook_input")
                        )

                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            label = { Text("Isi naskah / poin utama / caption") },
                            placeholder = { Text("Tulis poin-poin inti, alur slide, atau isi utas di sini...") },
                            minLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("idea_body_input")
                        )

                        val charCount = body.length
                        val limit = platform.recommendedLimit
                        val overLimit = charCount > limit
                        Text(
                            text = if (overLimit) {
                                "$charCount / $limit karakter — Melebihi batas ${platform.label}, pertimbangkan memecah menjadi utas bersambung atau slide."
                            } else {
                                "$charCount / $limit karakter (batas nyaman ${platform.label})"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (overLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = visualNotes,
                            onValueChange = { visualNotes = it },
                            label = { Text("Catatan visual / audio / properti (opsional)") },
                            placeholder = { Text("Misal: Pakai BGM santai, shoot meja kerja, font tebal") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("idea_visual_notes_input")
                        )
                    }
                }

                item(key = "cta_hashtags_section") {
                    EditorSectionCard(title = "4. Ajakan (CTA) & Tagar") {
                        OutlinedTextField(
                            value = cta,
                            onValueChange = { cta = it },
                            label = { Text("Ajakan bertindak (CTA)") },
                            placeholder = { Text("Misal: Simpan postingan ini atau balas status WA ya!") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("idea_cta_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(savedCtas) { preset ->
                                AssistChip(
                                    onClick = { cta = preset.content },
                                    label = { Text("+ ${preset.title}") }
                                )
                            }
                            items(CreatorInspirationCatalog.starterCtas) { starter ->
                                AssistChip(
                                    onClick = { cta = starter.text },
                                    label = { Text("+ ${starter.label}") }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = hashtags,
                            onValueChange = { hashtags = it },
                            label = { Text("Tagar / Kata kunci") },
                            placeholder = { Text("#TipsKonten #KreatorIndonesia") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("idea_hashtags_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(savedTags) { preset ->
                                AssistChip(
                                    onClick = {
                                        hashtags = if (hashtags.isBlank()) preset.content else "$hashtags ${preset.content}"
                                    },
                                    label = { Text("+ ${preset.title}") }
                                )
                            }
                            items(CreatorInspirationCatalog.starterHashtags) { starter ->
                                AssistChip(
                                    onClick = {
                                        hashtags = if (hashtags.isBlank()) starter.text else "$hashtags ${starter.text}"
                                    },
                                    label = { Text("+ ${starter.label}") }
                                )
                            }
                        }
                    }
                }

                item(key = "checklist_schedule_section") {
                    EditorSectionCard(title = "5. Checklist Produksi & Jadwal Tayang") {
                        CreatorProductionSteps.forEach { step ->
                            val checked = (checklistMask and step.bit) != 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { checklistMask = checklistMask xor step.bit }
                                )
                                Text(
                                    text = step.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (checked) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_schedule_date_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = scheduledAtMillis?.let {
                                        formatScheduleDateIndonesian(it, scheduledTimeLabel)
                                    } ?: "Pilih Tanggal Tayang"
                                )
                            }

                            if (scheduledAtMillis != null) {
                                IconButton(
                                    onClick = {
                                        scheduledAtMillis = null
                                        scheduledTimeLabel = ""
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Hapus jadwal"
                                    )
                                }
                            }
                        }

                        if (scheduledAtMillis != null) {
                            Text(
                                text = "Rekomendasi jam ramai ${platform.label}:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(platform.bestTimes) { time ->
                                    FilterChip(
                                        selected = scheduledTimeLabel == time,
                                        onClick = { scheduledTimeLabel = time },
                                        label = { Text(time) }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "save_footer") {
                    Button(
                        onClick = {
                            if (title.isBlank() && hook.isBlank()) {
                                showTitleError = true
                            } else {
                                onSave(buildCurrentEntity())
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_idea_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (existingIdea != null) "Simpan Perubahan" else "Simpan ke Bank Ide",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showHookSheet) {
        ModalBottomSheet(onDismissRequest = { showHookSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pilih Kalimat Pembuka (Hook)",
                    style = MaterialTheme.typography.titleLarge
                )
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val customHooks = presets.filter { it.type == PresetType.HOOK }
                    items(customHooks) { custom ->
                        Surface(
                            onClick = {
                                hook = custom.content
                                showHookSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = custom.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = custom.content,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    items(CreatorInspirationCatalog.hooks) { suggestion ->
                        Surface(
                            onClick = {
                                hook = suggestion.hookText
                                showHookSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${suggestion.category} • Cocok untuk ${suggestion.bestFor.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = suggestion.hookText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = scheduledAtMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        scheduledAtMillis = datePickerState.selectedDateMillis
                        if (scheduledTimeLabel.isBlank()) {
                            scheduledTimeLabel = platform.bestTimes.first()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && existingIdea != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Ide Ini?") },
            text = { Text("Catatan ide \"${title.ifBlank { existingIdea?.title ?: "" }}\" akan dihapus dari penyimpanan lokal.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingIdea!!.id)
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showRepurposeSheet && existingIdea != null) {
        ModalBottomSheet(onDismissRequest = { showRepurposeSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Olak Ulang ke Platform Lain",
                    style = MaterialTheme.typography.titleLarge
                )
                PlatformCategory.entries
                    .filter { it != platform }
                    .forEach { target ->
                        Surface(
                            onClick = {
                                showRepurposeSheet = false
                                onRepurpose(buildCurrentEntity(), target)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = platformIcon(target),
                                    contentDescription = null,
                                    tint = creatorColors.accentFor(target)
                                )
                                Column {
                                    Text(
                                        text = "Salin sebagai Ide ${target.label}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = target.helperHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun EditorSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}
