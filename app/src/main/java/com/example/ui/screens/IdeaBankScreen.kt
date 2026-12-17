package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ContentIdeaEntity
import com.example.data.model.ContentStage
import com.example.data.model.PlatformCategory
import com.example.ui.CreatorUiState
import com.example.ui.components.ChecklistCounterPill
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StagePill
import com.example.ui.components.formatScheduleDateIndonesian
import com.example.ui.components.platformIcon
import com.example.ui.theme.LocalCreatorColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaBankScreen(
    uiState: CreatorUiState,
    isDarkActive: Boolean,
    onToggleDarkMode: () -> Unit,
    onSelectPlatform: (PlatformCategory?) -> Unit,
    onSelectStage: (ContentStage?) -> Unit,
    onSearchChange: (String) -> Unit,
    onCreateNewIdea: () -> Unit,
    onOpenInspiration: () -> Unit,
    onOpenIdea: (Long) -> Unit,
    onCopyIdea: (ContentIdeaEntity) -> Unit,
    onTogglePin: (ContentIdeaEntity) -> Unit,
    onChangeStage: (Long, ContentStage) -> Unit,
    onRepurposeIdea: (ContentIdeaEntity, PlatformCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var stageSheetIdea by remember { mutableStateOf<ContentIdeaEntity?>(null) }
    var repurposeSheetIdea by remember { mutableStateOf<ContentIdeaEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val greeting = if (uiState.creatorName.isNotBlank()) {
                            "Halo, ${uiState.creatorName}"
                        } else {
                            "Bank Ide Konten"
                        }
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Simpan ide IG, WA & Threads di satu tempat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier.testTag("toggle_dark_mode_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkActive) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkActive) "Aktifkan mode terang" else "Aktifkan mode gelap",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item(key = "stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickStatCard(
                        value = uiState.stats.totalIdeas.toString(),
                        label = "Total Ide",
                        modifier = Modifier.weight(1f)
                    )
                    QuickStatCard(
                        value = uiState.stats.readyCount.toString(),
                        label = "Siap Posting",
                        highlight = uiState.stats.readyCount > 0,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStatCard(
                        value = uiState.stats.scheduledCount.toString(),
                        label = "Terjadwal",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_ideas_input"),
                    placeholder = {
                        Text("Cari topik, hook, atau tagar...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus pencarian"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            item(key = "platform_filters") {
                val creatorColors = LocalCreatorColors.current
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedPlatform == null,
                            onClick = { onSelectPlatform(null) },
                            label = { Text("Semua (${uiState.allIdeas.size})") },
                            modifier = Modifier.testTag("filter_platform_all")
                        )
                    }
                    items(PlatformCategory.entries) { platform ->
                        val count = when (platform) {
                            PlatformCategory.INSTAGRAM -> uiState.stats.instagramCount
                            PlatformCategory.WHATSAPP -> uiState.stats.whatsappCount
                            PlatformCategory.THREADS -> uiState.stats.threadsCount
                        }
                        val accent = creatorColors.accentFor(platform)
                        val container = creatorColors.containerFor(platform)
                        FilterChip(
                            selected = uiState.selectedPlatform == platform,
                            onClick = {
                                onSelectPlatform(if (uiState.selectedPlatform == platform) null else platform)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = platformIcon(platform),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("${platform.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = container,
                                selectedLabelColor = accent,
                                selectedLeadingIconColor = accent
                            ),
                            modifier = Modifier.testTag("filter_platform_${platform.name.lowercase()}")
                        )
                    }
                }
            }

            item(key = "stage_filters") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedStage == null,
                            onClick = { onSelectStage(null) },
                            label = { Text("Semua Tahap") },
                            modifier = Modifier.testTag("filter_stage_all")
                        )
                    }
                    items(ContentStage.entries) { stage ->
                        FilterChip(
                            selected = uiState.selectedStage == stage,
                            onClick = {
                                onSelectStage(if (uiState.selectedStage == stage) null else stage)
                            },
                            label = { Text(stage.label) },
                            modifier = Modifier.testTag("filter_stage_${stage.name.lowercase()}")
                        )
                    }
                }
            }

            if (uiState.allIdeas.isEmpty()) {
                item(key = "empty_bank") {
                    EmptyIdeaBankCard(
                        onCreateNewIdea = onCreateNewIdea,
                        onOpenInspiration = onOpenInspiration
                    )
                }
            } else if (uiState.filteredIdeas.isEmpty()) {
                item(key = "empty_filtered") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Belum ada ide yang cocok dengan filter ini",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Coba ubah kata kunci atau pilih kategori platform lain.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    onSelectPlatform(null)
                                    onSelectStage(null)
                                    onSearchChange("")
                                },
                                modifier = Modifier.testTag("reset_filters_button")
                            ) {
                                Text("Tampilkan Semua Ide")
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.filteredIdeas,
                    key = { it.id }
                ) { idea ->
                    IdeaCard(
                        idea = idea,
                        onClick = { onOpenIdea(idea.id) },
                        onCopy = { onCopyIdea(idea) },
                        onTogglePin = { onTogglePin(idea) },
                        onStageClick = { stageSheetIdea = idea },
                        onRepurposeClick = { repurposeSheetIdea = idea }
                    )
                }
            }
        }
    }

    stageSheetIdea?.let { targetIdea ->
        ModalBottomSheet(
            onDismissRequest = { stageSheetIdea = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ubah Tahap Konten",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = targetIdea.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                ContentStage.entries.forEach { stage ->
                    val selected = targetIdea.stage == stage
                    Surface(
                        onClick = {
                            onChangeStage(targetIdea.id, stage)
                            stageSheetIdea = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stage.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stage.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Text(
                                    text = "Aktif",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    repurposeSheetIdea?.let { sourceIdea ->
        ModalBottomSheet(
            onDismissRequest = { repurposeSheetIdea = null }
        ) {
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
                Text(
                    text = "Salin ide \"${sourceIdea.title}\" supaya bisa tayang juga di platform lain tanpa menulis dari nol.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                PlatformCategory.entries
                    .filter { it != sourceIdea.platform }
                    .forEach { targetPlatform ->
                        Surface(
                            onClick = {
                                onRepurposeIdea(sourceIdea, targetPlatform)
                                repurposeSheetIdea = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = platformIcon(targetPlatform),
                                    contentDescription = null,
                                    tint = LocalCreatorColors.current.accentFor(targetPlatform)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Buat Versi ${targetPlatform.label}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = targetPlatform.helperHint,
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
private fun QuickStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (highlight) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (highlight) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = if (highlight) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (highlight) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyIdeaBankCard(
    onCreateNewIdea: () -> Unit,
    onOpenInspiration: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_creator_banner_1797506811263),
                contentDescription = "Ilustrasi meja kerja kreator konten",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "Tangkap ide sebelum keburu hilang",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Semua catatan naskah Instagram, Status WA, dan Utas Threads tersimpan aman di HP kamu—bahkan tanpa internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCreateNewIdea,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("empty_create_idea_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tulis Ide")
                }
                OutlinedButton(
                    onClick = onOpenInspiration,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("empty_open_inspiration_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ide AI Viral")
                }
            }
        }
    }
}

@Composable
private fun IdeaCard(
    idea: ContentIdeaEntity,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    onTogglePin: () -> Unit,
    onStageClick: () -> Unit,
    onRepurposeClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("idea_card_${idea.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (idea.isPinned) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlatformBadge(
                    platform = idea.platform,
                    format = idea.format
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    StagePill(
                        stage = idea.stage,
                        onClick = onStageClick
                    )
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.testTag("pin_idea_${idea.id}")
                    ) {
                        Icon(
                            imageVector = if (idea.isPinned) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (idea.isPinned) "Lepas pin ide" else "Sematkan ide",
                            tint = if (idea.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = idea.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                AnimatedVisibility(visible = idea.hook.isNotBlank()) {
                    Text(
                        text = "“${idea.hook.trim()}”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (idea.body.isNotBlank()) {
                    Text(
                        text = idea.body.trim(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChecklistCounterPill(checklistMask = idea.checklistMask)

                    if (idea.scheduledAtMillis != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatScheduleDateIndonesian(
                                        idea.scheduledAtMillis,
                                        idea.scheduledTimeLabel
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRepurposeClick,
                        modifier = Modifier.testTag("repurpose_idea_${idea.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Duplikat ke platform lain",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_idea_${idea.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Salin naskah",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
