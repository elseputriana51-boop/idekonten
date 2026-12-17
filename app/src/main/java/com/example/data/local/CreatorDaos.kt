package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ContentStage
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentIdeaDao {
    @Query("SELECT * FROM content_ideas ORDER BY isPinned DESC, updatedAtMillis DESC")
    fun observeAllIdeas(): Flow<List<ContentIdeaEntity>>

    @Query("SELECT * FROM content_ideas WHERE id = :id LIMIT 1")
    fun observeIdeaById(id: Long): Flow<ContentIdeaEntity?>

    @Query("SELECT * FROM content_ideas WHERE id = :id LIMIT 1")
    suspend fun getIdeaById(id: Long): ContentIdeaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIdea(idea: ContentIdeaEntity): Long

    @Query("UPDATE content_ideas SET stage = :stage, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateStage(id: Long, stage: ContentStage, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE content_ideas SET isPinned = :isPinned, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updatePinned(id: Long, isPinned: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE content_ideas SET checklistMask = :mask, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateChecklist(id: Long, mask: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM content_ideas WHERE id = :id")
    suspend fun deleteIdeaById(id: Long)
}

@Dao
interface CreatorPresetDao {
    @Query("SELECT * FROM creator_presets ORDER BY createdAtMillis DESC")
    fun observeAllPresets(): Flow<List<CreatorPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: CreatorPresetEntity): Long

    @Query("DELETE FROM creator_presets WHERE id = :id")
    suspend fun deletePresetById(id: Long)
}
