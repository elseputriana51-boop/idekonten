package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.ai.ViralIdeaAiService
import com.example.data.local.IdeKontenDatabase
import com.example.data.repository.CreatorRepository
import com.example.data.repository.PreferencesRepository
import com.example.ui.CreatorViewModel
import com.example.ui.CreatorViewModelFactory
import com.example.ui.IdeKontenApp
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {

    private val viewModel: CreatorViewModel by viewModels {
        val db = IdeKontenDatabase.getInstance(applicationContext)
        val repository = CreatorRepository(
            ideaDao = db.contentIdeaDao(),
            presetDao = db.creatorPresetDao()
        )
        val prefsRepository = PreferencesRepository(applicationContext)
        CreatorViewModelFactory(repository, prefsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            IdeKontenApp(
                viewModel = viewModel,
                aiService = ViralIdeaAiService()
            )
        }
    }
}
