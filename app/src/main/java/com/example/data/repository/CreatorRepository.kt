package com.example.data.repository

import com.example.data.local.ContentIdeaDao
import com.example.data.local.ContentIdeaEntity
import com.example.data.local.CreatorPresetDao
import com.example.data.local.CreatorPresetEntity
import com.example.data.model.ContentStage
import com.example.data.model.PlatformCategory
import kotlinx.coroutines.flow.Flow

class CreatorRepository(
    private val ideaDao: ContentIdeaDao,
    private val presetDao: CreatorPresetDao
) {
    val allIdeas: Flow<List<ContentIdeaEntity>> = ideaDao.observeAllIdeas()
    val allPresets: Flow<List<CreatorPresetEntity>> = presetDao.observeAllPresets()

    fun observeIdea(id: Long): Flow<ContentIdeaEntity?> = ideaDao.observeIdeaById(id)

    suspend fun getIdeaById(id: Long): ContentIdeaEntity? = ideaDao.getIdeaById(id)

    suspend fun saveIdea(idea: ContentIdeaEntity): Long {
        val now = System.currentTimeMillis()
        val toSave = if (idea.id == 0L) {
            idea.copy(createdAtMillis = now, updatedAtMillis = now)
        } else {
            idea.copy(updatedAtMillis = now)
        }
        return ideaDao.upsertIdea(toSave)
    }

    suspend fun duplicateForPlatform(
        sourceId: Long,
        targetPlatform: PlatformCategory
    ): Long? {
        val source = ideaDao.getIdeaById(sourceId) ?: return null
        val now = System.currentTimeMillis()
        val copy = source.copy(
            id = 0L,
            platform = targetPlatform,
            format = targetPlatform.formats.first(),
            stage = ContentStage.IDEA,
            scheduledAtMillis = null,
            scheduledTimeLabel = "",
            isPinned = false,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        return ideaDao.upsertIdea(copy)
    }

    suspend fun updateStage(id: Long, stage: ContentStage) {
        ideaDao.updateStage(id = id, stage = stage)
    }

    suspend fun togglePinned(id: Long, currentlyPinned: Boolean) {
        ideaDao.updatePinned(id = id, isPinned = !currentlyPinned)
    }

    suspend fun updateChecklist(id: Long, mask: Int) {
        ideaDao.updateChecklist(id = id, mask = mask)
    }

    suspend fun deleteIdea(id: Long) {
        ideaDao.deleteIdeaById(id)
    }

    suspend fun savePreset(preset: CreatorPresetEntity): Long {
        return presetDao.insertPreset(preset)
    }

    suspend fun deletePreset(id: Long) {
        presetDao.deletePresetById(id)
    }
}
