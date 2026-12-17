package com.example

import com.example.data.catalog.CreatorInspirationCatalog
import com.example.data.local.ContentIdeaDao
import com.example.data.local.ContentIdeaEntity
import com.example.data.local.CreatorPresetDao
import com.example.data.local.CreatorPresetEntity
import com.example.data.local.RoomConverters
import com.example.data.model.ContentPillar
import com.example.data.model.ContentStage
import com.example.data.model.PlatformCategory
import com.example.data.model.PresetType
import com.example.data.repository.CreatorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatorRepositoryTest {

    private class FakeIdeaDao : ContentIdeaDao {
        private val items = MutableStateFlow<List<ContentIdeaEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAllIdeas(): Flow<List<ContentIdeaEntity>> = items

        override fun observeIdeaById(id: Long): Flow<ContentIdeaEntity?> =
            items.map { list -> list.firstOrNull { it.id == id } }

        override suspend fun getIdeaById(id: Long): ContentIdeaEntity? =
            items.value.firstOrNull { it.id == id }

        override suspend fun upsertIdea(idea: ContentIdeaEntity): Long {
            val id = if (idea.id == 0L) nextId++ else idea.id
            val updated = idea.copy(id = id)
            items.value = items.value.filterNot { it.id == id } + updated
            return id
        }

        override suspend fun updateStage(id: Long, stage: ContentStage, updatedAt: Long) {
            items.value = items.value.map {
                if (it.id == id) it.copy(stage = stage, updatedAtMillis = updatedAt) else it
            }
        }

        override suspend fun updatePinned(id: Long, isPinned: Boolean, updatedAt: Long) {
            items.value = items.value.map {
                if (it.id == id) it.copy(isPinned = isPinned, updatedAtMillis = updatedAt) else it
            }
        }

        override suspend fun updateChecklist(id: Long, mask: Int, updatedAt: Long) {
            items.value = items.value.map {
                if (it.id == id) it.copy(checklistMask = mask, updatedAtMillis = updatedAt) else it
            }
        }

        override suspend fun deleteIdeaById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
    }

    private class FakePresetDao : CreatorPresetDao {
        private val presets = MutableStateFlow<List<CreatorPresetEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAllPresets(): Flow<List<CreatorPresetEntity>> = presets

        override suspend fun insertPreset(preset: CreatorPresetEntity): Long {
            val id = if (preset.id == 0L) nextId++ else preset.id
            val updated = preset.copy(id = id)
            presets.value = presets.value.filterNot { it.id == id } + updated
            return id
        }

        override suspend fun deletePresetById(id: Long) {
            presets.value = presets.value.filterNot { it.id == id }
        }
    }

    @Test
    fun `repository saves ideas across all three platforms and repurposes cleanly`() = runTest {
        val repo = CreatorRepository(FakeIdeaDao(), FakePresetDao())
        val igId = repo.saveIdea(
            ContentIdeaEntity(
                title = "Carousel Tips Konten",
                platform = PlatformCategory.INSTAGRAM,
                format = "Carousel",
                pillar = ContentPillar.EDUKASI,
                stage = ContentStage.READY,
                hook = "Jangan post sebelum cek ini!"
            )
        )
        repo.saveIdea(
            ContentIdeaEntity(
                title = "Status WA Cerita Pagi",
                platform = PlatformCategory.WHATSAPP,
                format = "Status WA"
            )
        )

        val duplicatedId = repo.duplicateForPlatform(igId, PlatformCategory.THREADS)
        assertNotNull(duplicatedId)

        val copied = repo.getIdeaById(duplicatedId!!)
        assertNotNull(copied)
        assertEquals(PlatformCategory.THREADS, copied!!.platform)
        assertEquals("Utas Tunggal", copied.format)
        assertEquals(ContentStage.IDEA, copied.stage)
        assertEquals(3, repo.allIdeas.first().size)
    }

    @Test
    fun `repository saves and deletes presets and converters roundtrip safely`() = runTest {
        val repo = CreatorRepository(FakeIdeaDao(), FakePresetDao())
        val id = repo.savePreset(
            CreatorPresetEntity(
                type = PresetType.HASHTAG,
                title = "Tagar Harian",
                content = "#TipsKonten #KreatorLokal"
            )
        )
        assertEquals(1, repo.allPresets.first().size)

        repo.deletePreset(id)
        assertTrue(repo.allPresets.first().isEmpty())

        val converters = RoomConverters()
        PlatformCategory.entries.forEach { platform ->
            assertEquals(platform, converters.toPlatform(converters.fromPlatform(platform)))
        }
        assertTrue(CreatorInspirationCatalog.templates.isNotEmpty())
        assertTrue(CreatorInspirationCatalog.hooks.isNotEmpty())
    }
}
