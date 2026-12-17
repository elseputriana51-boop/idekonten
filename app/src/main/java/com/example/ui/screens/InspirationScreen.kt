package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.GeneratedViralIdea
import com.example.data.catalog.ContentTemplate
import com.example.data.catalog.CreatorInspirationCatalog
import com.example.data.catalog.HookSuggestion
import com.example.data.local.CreatorPresetEntity
import com.example.data.model.PlatformCategory
import com.example.ui.AiGeneratorUiState
import com.example.ui.EditorPrefill
import com.example.ui.components.AiViralGeneratorPanel
import com.example.ui.components.PlatformBadge

@Composable
fun InspirationScreen(
    savedHooks: List<CreatorPresetEntity>,
    aiState: AiGeneratorUiState,
    onGenerateAiIdeas: (niche: String, platform: PlatformCategory?, viralStyle: String) -> Unit,
    onSaveAiIdeaDirectly: (GeneratedViralIdea) -> Unit,
    onCopyAiIdea: (GeneratedViralIdea) -> Unit,
    onDismissAiError: () -> Unit,
    onCopyText: (String) -> Unit,
    onUsePrefill: (EditorPrefill) -> Unit,
    onSaveCustomHook: (title: String, hookText: String, platform: PlatformCategory?) -> Unit,
    onDeleteCustomHook: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedHookCategory by remember { mutableStateOf("Semua") }
    var selectedTemplatePlatform by remember { mutableStateOf<PlatformCategory?>(null) }
    var showAddHookDialog by remember { mutableStateOf(false) }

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
            item(key = "title") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Racik Ide & AI Viral",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Rekomendasi ide AI, bank kalimat pembuka, dan kerangka siap pakai",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "segmented_tabs") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("tab_ai_generator")
                    ) {
                        Text("Ide AI")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("tab_bank_hook")
                    ) {
                        Text("Hook")
                    }
                    SegmentedButton(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.ViewCarousel,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("tab_kerangka_konten")
                    ) {
                        Text("Kerangka")
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item(key = "ai_generator_panel") {
                        AiViralGeneratorPanel(
                            aiState = aiState,
                            onGenerate = onGenerateAiIdeas,
                            onSaveIdeaDirectly = onSaveAiIdeaDirectly,
                            onEditIdeaBeforeSaving = { aiIdea ->
                                onUsePrefill(
                                    EditorPrefill(
                                        platform = aiIdea.platform,
                                        format = aiIdea.format,
                                        pillar = aiIdea.pillar,
                                        title = aiIdea.title,
                                        hook = aiIdea.hook,
                                        body = aiIdea.body,
                                        cta = aiIdea.cta,
                                        hashtags = aiIdea.hashtags,
                                        visualNotes = aiIdea.visualNotes
                                    )
                                )
                            },
                            onCopyIdeaText = onCopyAiIdea,
                            onDismissError = onDismissAiError
                        )
                    }
                }

                1 -> {
                    item(key = "hook_header_action") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pilih kategori pancingan:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { showAddHookDialog = true },
                                modifier = Modifier.testTag("add_custom_hook_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hook Sendiri")
                            }
                        }
                    }

                    item(key = "hook_categories") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CreatorInspirationCatalog.hookCategories) { category ->
                                FilterChip(
                                    selected = selectedHookCategory == category,
                                    onClick = { selectedHookCategory = category },
                                    label = { Text(category) }
                                )
                            }
                        }
                    }

                    if (savedHooks.isNotEmpty() && selectedHookCategory == "Semua") {
                        item(key = "custom_hooks_heading") {
                            Text(
                                text = "Hook Simpanan Kamu (${savedHooks.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(savedHooks, key = { "custom_${it.id}" }) { preset ->
                            CustomHookCard(
                                preset = preset,
                                onCopy = { onCopyText(preset.content) },
                                onUse = {
                                    val platform = preset.platformHint ?: PlatformCategory.INSTAGRAM
                                    onUsePrefill(
                                        EditorPrefill(
                                            platform = platform,
                                            format = platform.formats.first(),
                                            title = preset.title,
                                            hook = preset.content
                                        )
                                    )
                                },
                                onDelete = { onDeleteCustomHook(preset.id) }
                            )
                        }
                    }

                    val filteredHooks = CreatorInspirationCatalog.hooks.filter {
                        selectedHookCategory == "Semua" || it.category == selectedHookCategory
                    }

                    item(key = "catalog_hooks_heading") {
                        Text(
                            text = "Rekomendasi Hook Siap Pakai",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    items(filteredHooks, key = { it.id }) { hook ->
                        CatalogHookCard(
                            hook = hook,
                            onCopy = { onCopyText(hook.hookText) },
                            onUse = {
                                onUsePrefill(
                                    EditorPrefill(
                                        platform = hook.bestFor,
                                        format = hook.bestFor.formats.first(),
                                        hook = hook.hookText
                                    )
                                )
                            }
                        )
                    }
                }

                else -> {
                    item(key = "template_platform_filters") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedTemplatePlatform == null,
                                    onClick = { selectedTemplatePlatform = null },
                                    label = { Text("Semua Platform") }
                                )
                            }
                            items(PlatformCategory.entries) { platform ->
                                FilterChip(
                                    selected = selectedTemplatePlatform == platform,
                                    onClick = {
                                        selectedTemplatePlatform =
                                            if (selectedTemplatePlatform == platform) null else platform
                                    },
                                    label = { Text(platform.label) }
                                )
                            }
                        }
                    }

                    val filteredTemplates = CreatorInspirationCatalog.templates.filter {
                        selectedTemplatePlatform == null || it.platform == selectedTemplatePlatform
                    }

                    items(filteredTemplates, key = { it.id }) { template ->
                        TemplateCard(
                            template = template,
                            onUse = {
                                onUsePrefill(
                                    EditorPrefill(
                                        platform = template.platform,
                                        format = template.format,
                                        pillar = template.pillar,
                                        title = template.name,
                                        hook = template.hookExample,
                                        body = template.bodyOutline,
                                        cta = template.ctaExample,
                                        visualNotes = template.visualTip
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddHookDialog) {
        AddCustomHookDialog(
            onDismiss = { showAddHookDialog = false },
            onSave = { title, text, platform ->
                onSaveCustomHook(title, text, platform)
                showAddHookDialog = false
            }
        )
    }
}

@Composable
private fun CustomHookCard(
    preset: CreatorPresetEntity,
    onCopy: () -> Unit,
    onUse: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus hook",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "“${preset.content}”",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(onClick = onUse) {
                    Text("Pakai Ide Ini")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogHookCard(
    hook: HookSuggestion,
    onCopy: () -> Unit,
    onUse: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = hook.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                PlatformBadge(platform = hook.bestFor)
            }

            Text(
                text = "“${hook.hookText}”",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Tips: ${hook.tip}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("copy_hook_${hook.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = onUse,
                    modifier = Modifier.testTag("use_hook_${hook.id}")
                ) {
                    Text("Pakai Hook")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: ContentTemplate,
    onUse: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlatformBadge(platform = template.platform, format = template.format)
                Text(
                    text = template.pillar.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = template.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Struktur Konten:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = template.bodyOutline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Saran eksekusi: ${template.visualTip}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = onUse,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("use_template_${template.id}")
            ) {
                Text("Gunakan Kerangka Ini")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AddCustomHookDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, PlatformCategory?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var hookText by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf<PlatformCategory?>(PlatformCategory.INSTAGRAM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simpan Hook Sendiri") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama / Kategori (misal: Hook Review)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hookText,
                    onValueChange = { hookText = it },
                    label = { Text("Kalimat Pembuka") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PlatformCategory.entries) { platform ->
                        FilterChip(
                            selected = selectedPlatform == platform,
                            onClick = { selectedPlatform = platform },
                            label = { Text(platform.shortLabel) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title.ifBlank { "Hook Pribadi" }, hookText, selectedPlatform) },
                enabled = hookText.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
