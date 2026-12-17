package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeneratedViralIdea
import com.example.data.ai.ViralIdeaAiService
import com.example.data.ai.ViralIdeaPack
import com.example.data.model.PlatformCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "AiIdeaViewModel"

sealed interface AiGeneratorUiState {
    data object Idle : AiGeneratorUiState
    data object Loading : AiGeneratorUiState
    data class Streaming(val receivedChars: Int) : AiGeneratorUiState
    data class Success(val pack: ViralIdeaPack, val savedIds: Set<String> = emptySet()) : AiGeneratorUiState
    data class Error(val message: String) : AiGeneratorUiState
}

class AiIdeaViewModel(
    private val aiService: ViralIdeaAiService
) : ViewModel() {

    private val _uiState = MutableStateFlow<AiGeneratorUiState>(AiGeneratorUiState.Idle)
    val uiState: StateFlow<AiGeneratorUiState> = _uiState.asStateFlow()

    fun generateViralIdeas(
        niche: String,
        targetPlatform: PlatformCategory?,
        viralStyle: String
    ) {
        if (niche.isBlank()) {
            _uiState.value = AiGeneratorUiState.Error("Tulis dulu topik atau niche kontenmu ya.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AiGeneratorUiState.Loading
            try {
                val pack = aiService.generateViralIdeas(
                    niche = niche,
                    targetPlatform = targetPlatform,
                    viralStyle = viralStyle,
                    onStreamChunkChars = { count ->
                        _uiState.value = AiGeneratorUiState.Streaming(receivedChars = count)
                    }
                )
                _uiState.value = AiGeneratorUiState.Success(pack = pack)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI idea generation timed out after fallback attempt", e)
                _uiState.value = AiGeneratorUiState.Error(
                    "Permintaan AI melebihi batas waktu. Coba lagi sebentar ya."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate viral ideas", e)
                _uiState.value = AiGeneratorUiState.Error(
                    e.localizedMessage ?: "Gagal meracik ide AI. Pastikan koneksi internet aktif."
                )
            }
        }
    }

    fun markIdeaSaved(idea: GeneratedViralIdea) {
        val current = _uiState.value
        if (current is AiGeneratorUiState.Success) {
            _uiState.value = current.copy(savedIds = current.savedIds + idea.id)
        }
    }

    fun resetError() {
        if (_uiState.value is AiGeneratorUiState.Error) {
            _uiState.value = AiGeneratorUiState.Idle
        }
    }
}

class AiIdeaViewModelFactory(
    private val aiService: ViralIdeaAiService
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AiIdeaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AiIdeaViewModel(aiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
