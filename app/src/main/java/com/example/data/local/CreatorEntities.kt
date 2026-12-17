package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.ContentPillar
import com.example.data.model.ContentStage
import com.example.data.model.PlatformCategory
import com.example.data.model.PresetType

@Entity(tableName = "content_ideas")
data class ContentIdeaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val platform: PlatformCategory,
    val format: String,
    val pillar: ContentPillar = ContentPillar.EDUKASI,
    val stage: ContentStage = ContentStage.IDEA,
    val hook: String = "",
    val body: String = "",
    val cta: String = "",
    val hashtags: String = "",
    val visualNotes: String = "",
    val scheduledAtMillis: Long? = null,
    val scheduledTimeLabel: String = "",
    val checklistMask: Int = 0,
    val isPinned: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_presets")
data class CreatorPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: PresetType,
    val title: String,
    val content: String,
    val platformHint: PlatformCategory? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

class RoomConverters {
    @TypeConverter
    fun fromPlatform(value: PlatformCategory): String = value.name

    @TypeConverter
    fun toPlatform(value: String): PlatformCategory =
        runCatching { PlatformCategory.valueOf(value) }.getDefault(PlatformCategory.INSTAGRAM)

    @TypeConverter
    fun fromStage(value: ContentStage): String = value.name

    @TypeConverter
    fun toStage(value: String): ContentStage =
        runCatching { ContentStage.valueOf(value) }.getDefault(ContentStage.IDEA)

    @TypeConverter
    fun fromPillar(value: ContentPillar): String = value.name

    @TypeConverter
    fun toPillar(value: String): ContentPillar =
        runCatching { ContentPillar.valueOf(value) }.getDefault(ContentPillar.EDUKASI)

    @TypeConverter
    fun fromPresetType(value: PresetType): String = value.name

    @TypeConverter
    fun toPresetType(value: String): PresetType =
        runCatching { PresetType.valueOf(value) }.getDefault(PresetType.HOOK)

    private fun <T> Result<T>.getDefault(defaultValue: T): T = getOrElse { defaultValue }
}
