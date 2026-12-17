package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ContentIdeaEntity
import com.example.data.local.CreatorPresetEntity
import com.example.data.model.ContentPillar
import com.example.data.model.ContentStage
import com.example.data.model.PlatformCategory
import com.example.data.model.PresetType
import com.example.data.model.ThemeMode
import com.example.data.repository.CreatorRepository
import com.example.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class IdeaBankStats(
    val totalIdeas: Int = 0,
    val readyCount: Int = 0,
    val scheduledCount: Int = 0,
    val publishedCount: Int = 0,
    val instagramCount: Int = 0,
    val whatsappCount: Int = 0,
    val threadsCount: Int = 0
)

data class CreatorUiState(
    val allIdeas: List<ContentIdeaEntity> = emptyList(),
    val filteredIdeas: List<ContentIdeaEntity> = emptyList(),
    val presets: List<CreatorPresetEntity> = emptyList(),
    val selectedPlatform: PlatformCategory? = null,
    val selectedStage: ContentStage? = null,
    val searchQuery: String = "",
    val stats: IdeaBankStats = IdeaBankStats(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val creatorName: String = ""
)

data class EditorPrefill(
    val platform: PlatformCategory = PlatformCategory.INSTAGRAM,
    val format: String = PlatformCategory.INSTAGRAM.formats.first(),
    val pillar: ContentPillar = ContentPillar.EDUKASI,
    val title: String = "",
    val hook: String = "",
    val body: String = "",
    val cta: String = "",
    val hashtags: String = "",
    val visualNotes: String = ""
)

class CreatorViewModel(
    private val repository: CreatorRepository,
    private val prefsRepository: PreferencesRepository
) : ViewModel() {

    private val selectedPlatformFlow = MutableStateFlow<PlatformCategory?>(null)
    private val selectedStageFlow = MutableStateFlow<ContentStage?>(null)
    private val searchQueryFlow = MutableStateFlow("")

    private val filterFlow = combine(
        selectedPlatformFlow,
        selectedStageFlow,
        searchQueryFlow
    ) { platform, stage, query ->
        Triple(platform, stage, query)
    }

    val uiState: StateFlow<CreatorUiState> = combine(
        repository.allIdeas,
        repository.allPresets,
        filterFlow,
        prefsRepository.themeModeFlow,
        prefsRepository.creatorNameFlow
    ) { ideas, presets, filters, themeMode, creatorName ->
        val (platformFilter, stageFilter, query) = filters
        val trimmedQuery = query.trim().lowercase()

        val filtered = ideas.filter { idea ->
            val matchPlatform = platformFilter == null || idea.platform == platformFilter
            val matchStage = stageFilter == null || idea.stage == stageFilter
            val matchQuery = trimmedQuery.isEmpty() ||
                idea.title.lowercase().contains(trimmedQuery) ||
                idea.hook.lowercase().contains(trimmedQuery) ||
                idea.body.lowercase().contains(trimmedQuery) ||
                idea.hashtags.lowercase().contains(trimmedQuery) ||
                idea.format.lowercase().contains(trimmedQuery)
            matchPlatform && matchStage && matchQuery
        }

        val stats = IdeaBankStats(
            totalIdeas = ideas.size,
            readyCount = ideas.count { it.stage == ContentStage.READY },
            scheduledCount = ideas.count { it.scheduledAtMillis != null && it.stage != ContentStage.PUBLISHED },
            publishedCount = ideas.count { it.stage == ContentStage.PUBLISHED },
            instagramCount = ideas.count { it.platform == PlatformCategory.INSTAGRAM },
            whatsappCount = ideas.count { it.platform == PlatformCategory.WHATSAPP },
            threadsCount = ideas.count { it.platform == PlatformCategory.THREADS }
        )

        CreatorUiState(
            allIdeas = ideas,
            filteredIdeas = filtered,
            presets = presets,
            selectedPlatform = platformFilter,
            selectedStage = stageFilter,
            searchQuery = query,
            stats = stats,
            themeMode = themeMode,
            creatorName = creatorName
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CreatorUiState()
    )

    fun setPlatformFilter(platform: PlatformCategory?) {
        selectedPlatformFlow.value = platform
    }

    fun setStageFilter(stage: ContentStage?) {
        selectedStageFlow.value = stage
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun toggleQuickDarkMode(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun setCreatorName(name: String) {
        viewModelScope.launch {
            prefsRepository.setCreatorName(name)
        }
    }

    fun saveIdea(idea: ContentIdeaEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repository.saveIdea(idea)
            onSaved(savedId)
        }
    }

    fun deleteIdea(id: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteIdea(id)
            onDeleted()
        }
    }

    fun updateIdeaStage(id: Long, stage: ContentStage) {
        viewModelScope.launch {
            repository.updateStage(id, stage)
        }
    }

    fun togglePin(idea: ContentIdeaEntity) {
        viewModelScope.launch {
            repository.togglePinned(idea.id, idea.isPinned)
        }
    }

    fun toggleChecklistStep(idea: ContentIdeaEntity, stepBit: Int) {
        val nextMask = idea.checklistMask xor stepBit
        viewModelScope.launch {
            repository.updateChecklist(idea.id, nextMask)
        }
    }

    fun duplicateToPlatform(
        sourceId: Long,
        targetPlatform: PlatformCategory,
        onDuplicated: (Long?) -> Unit = {}
    ) {
        viewModelScope.launch {
            val newId = repository.duplicateForPlatform(sourceId, targetPlatform)
            onDuplicated(newId)
        }
    }

    fun savePreset(
        type: PresetType,
        title: String,
        content: String,
        platformHint: PlatformCategory? = null
    ) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.savePreset(
                CreatorPresetEntity(
                    type = type,
                    title = title.trim(),
                    content = content.trim(),
                    platformHint = platformHint
                )
            )
        }
    }

    fun deletePreset(id: Long) {
        viewModelScope.launch {
            repository.deletePreset(id)
        }
    }

    suspend fun loadIdeaById(id: Long): ContentIdeaEntity? = repository.getIdeaById(id)

    fun buildCopyableCaption(idea: ContentIdeaEntity): String {
        return buildString {
            if (idea.hook.isNotBlank()) {
                appendLine(idea.hook.trim())
                appendLine()
            }
            if (idea.body.isNotBlank()) {
                appendLine(idea.body.trim())
                appendLine()
            }
            if (idea.cta.isNotBlank()) {
                appendLine(idea.cta.trim())
                appendLine()
            }
            if (idea.hashtags.isNotBlank()) {
                append(idea.hashtags.trim())
            }
        }.trim()
    }
}

class CreatorViewModelFactory(
    private val repository: CreatorRepository,
    private val prefsRepository: PreferencesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreatorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CreatorViewModel(repository, prefsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
