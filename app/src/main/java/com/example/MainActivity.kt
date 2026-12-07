package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.NoteViewModel
import com.example.ui.Screen
import com.example.ui.screens.NoteEditScreen
import com.example.ui.screens.NoteListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: NoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    NoteApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun NoteApp(viewModel: NoteViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val notes by viewModel.allNotes.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val designPreferences by viewModel.designPreferences.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            if (targetState is Screen.List) {
                // Smooth slide & fade returning to list
                (fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                    slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy)) { -it / 6 })
                    .togetherWith(
                        fadeOut(animationSpec = tween(180)) +
                            slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy)) { it / 6 }
                    )
            } else {
                // Smooth slide & fade entering detail or settings
                (fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                    slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy)) { it / 6 })
                    .togetherWith(
                        fadeOut(animationSpec = tween(180)) +
                            slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy)) { -it / 6 }
                    )
            }
        },
        label = "SmoothScreenTransition"
    ) { screen ->
        when (screen) {
            is Screen.List -> {
                NoteListScreen(
                    notes = notes,
                    searchQuery = searchQuery,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    categories = viewModel.categories,
                    selectedCategory = selectedCategory,
                    onCategorySelect = viewModel::selectCategory,
                    preferences = designPreferences,
                    onOpenSettings = viewModel::navigateToSettings,
                    onToggleViewMode = {
                        viewModel.updatePreferences { it.copy(isGridView = !it.isGridView) }
                    },
                    onCreateNote = viewModel::navigateToCreateNote,
                    onNoteClick = viewModel::navigateToEditNote,
                    onTogglePin = viewModel::togglePin,
                    onDeleteNote = viewModel::deleteNote,
                    onPreferencesChange = viewModel::updatePreferences
                )
            }
            is Screen.Edit -> {
                NoteEditScreen(
                    noteId = screen.noteId,
                    onFetchNote = { id -> viewModel.getNoteById(id) },
                    categories = viewModel.categories,
                    preferences = designPreferences,
                    onSaveNote = { id, title, content, cat, pin, isLocked, password, color, imagePaths, leadingText, mediaBlocks, stayInEdit ->
                        viewModel.saveNote(
                            id = id,
                            title = title,
                            content = content,
                            category = cat,
                            isPinned = pin,
                            isLocked = isLocked,
                            password = password,
                            colorHex = color,
                            imagePaths = imagePaths,
                            leadingText = leadingText,
                            mediaBlocks = mediaBlocks,
                            stayInEdit = stayInEdit
                        )
                    },
                    onDeleteNote = { id ->
                        val note = notes.find { it.id == id }
                        if (note != null) {
                            viewModel.deleteNote(note)
                        }
                    },
                    onNavigateBack = viewModel::navigateBackToList
                )
            }
            is Screen.Settings -> {
                SettingsScreen(
                    preferences = designPreferences,
                    notes = notes,
                    onPreferencesChange = viewModel::updatePreferences,
                    onNavigateBack = viewModel::navigateBackToList
                )
            }
        }
    }
}
