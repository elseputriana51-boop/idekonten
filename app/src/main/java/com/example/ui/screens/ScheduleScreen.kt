package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.local.ContentIdeaEntity
import com.example.data.model.ContentStage
import com.example.data.model.CreatorProductionSteps
import com.example.ui.components.ChecklistCounterPill
import com.example.ui.components.PlatformBadge
import com.example.ui.components.StagePill
import com.example.ui.components.formatScheduleDateIndonesian
import com.example.ui.components.startOfTodayMillis

@Composable
fun ScheduleScreen(
    ideas: List<ContentIdeaEntity>,
    onOpenIdea: (Long) -> Unit,
    onToggleChecklistStep: (ContentIdeaEntity, Int) -> Unit,
    onMarkPublished: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val scheduledIdeas = remember(ideas) {
        ideas.filter { it.scheduledAtMillis != null && it.stage != ContentStage.PUBLISHED }
            .sortedBy { it.scheduledAtMillis }
    }
    val unscheduledIdeas = remember(ideas) {
        ideas.filter { it.scheduledAtMillis == null && it.stage != ContentStage.PUBLISHED }
    }

    val todayStart = remember { startOfTodayMillis() }
    val tomorrowStart = todayStart + 86_400_000L
    val dayAfterTomorrowStart = tomorrowStart + 86_400_000L

    val todayOrOverdue = scheduledIdeas.filter { (it.scheduledAtMillis ?: 0L) < tomorrowStart }
    val tomorrowList = scheduledIdeas.filter {
        val t = it.scheduledAtMillis ?: 0L
        t in tomorrowStart until dayAfterTomorrowStart
    }
    val upcomingList = scheduledIdeas.filter { (it.scheduledAtMillis ?: 0L) >= dayAfterTomorrowStart }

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
            item(key = "schedule_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Jadwal & Produksi",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Pantau antrean tayang dan centang langkah produksi biar nggak keteteran",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "schedule_tabs") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_scheduled")
                    ) {
                        Text("Terjadwal (${scheduledIdeas.size})")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_unscheduled")
                    ) {
                        Text("Belum Dijadwal (${unscheduledIdeas.size})")
                    }
                }
            }

            if (selectedTab == 0) {
                if (scheduledIdeas.isEmpty()) {
                    item(key = "empty_scheduled") {
                        ScheduleEmptyCard(
                            title = "Belum ada konten yang dijadwalkan",
                            subtitle = "Buka ide yang sudah kamu tulis lalu pilih tanggal dan jam tayangnya."
                        )
                    }
                } else {
                    if (todayOrOverdue.isNotEmpty()) {
                        item(key = "group_today") {
                            GroupHeading("Hari Ini & Perlu Segera Tayang")
                        }
                        items(todayOrOverdue, key = { "sch_${it.id}" }) { idea ->
                            ScheduleIdeaCard(
                                idea = idea,
                                onOpen = { onOpenIdea(idea.id) },
                                onToggleStep = { bit -> onToggleChecklistStep(idea, bit) },
                                onMarkPublished = { onMarkPublished(idea.id) }
                            )
                        }
                    }

                    if (tomorrowList.isNotEmpty()) {
                        item(key = "group_tomorrow") {
                            GroupHeading("Besok")
                        }
                        items(tomorrowList, key = { "tmr_${it.id}" }) { idea ->
                            ScheduleIdeaCard(
                                idea = idea,
                                onOpen = { onOpenIdea(idea.id) },
                                onToggleStep = { bit -> onToggleChecklistStep(idea, bit) },
                                onMarkPublished = { onMarkPublished(idea.id) }
                            )
                        }
                    }

                    if (upcomingList.isNotEmpty()) {
                        item(key = "group_upcoming") {
                            GroupHeading("Mendatang")
                        }
                        items(upcomingList, key = { "up_${it.id}" }) { idea ->
                            ScheduleIdeaCard(
                                idea = idea,
                                onOpen = { onOpenIdea(idea.id) },
                                onToggleStep = { bit -> onToggleChecklistStep(idea, bit) },
                                onMarkPublished = { onMarkPublished(idea.id) }
                            )
                        }
                    }
                }
            } else {
                if (unscheduledIdeas.isEmpty()) {
                    item(key = "empty_unscheduled") {
                        ScheduleEmptyCard(
                            title = "Semua ide aktif sudah punya jadwal!",
                            subtitle = "Keren! Kamu tinggal fokus eksekusi sesuai urutan tanggalnya."
                        )
                    }
                } else {
                    items(unscheduledIdeas, key = { "unsch_${it.id}" }) { idea ->
                        Card(
                            onClick = { onOpenIdea(idea.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PlatformBadge(platform = idea.platform, format = idea.format)
                                    Text(
                                        text = idea.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    StagePill(stage = idea.stage)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(onClick = { onOpenIdea(idea.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Atur")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun ScheduleEmptyCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScheduleIdeaCard(
    idea: ContentIdeaEntity,
    onOpen: () -> Unit,
    onToggleStep: (Int) -> Unit,
    onMarkPublished: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = onOpen,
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
                PlatformBadge(platform = idea.platform, format = idea.format)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = formatScheduleDateIndonesian(
                            idea.scheduledAtMillis ?: 0L,
                            idea.scheduledTimeLabel
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = idea.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StagePill(stage = idea.stage)
                    ChecklistCounterPill(checklistMask = idea.checklistMask)
                }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Tutup checklist" else "Buka checklist"
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    CreatorProductionSteps.forEach { step ->
                        val checked = (idea.checklistMask and step.bit) != 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleStep(step.bit) }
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

                    Button(
                        onClick = onMarkPublished,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tandai Sudah Tayang")
                    }
                }
            }
        }
    }
}
