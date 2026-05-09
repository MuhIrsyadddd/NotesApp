package com.example.notesapp.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.notesapp.domain.model.Note
import com.example.notesapp.domain.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    val notes: StateFlow<List<Note>> = repository.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentNote = mutableStateOf<Note?>(null)
    val currentNote: State<Note?> = _currentNote

    fun onEvent(event: NoteEvent) {
        when (event) {
            is NoteEvent.InsertNote -> {
                viewModelScope.launch {
                    repository.insertNote(event.note)
                }
            }
            is NoteEvent.DeleteNote -> {
                viewModelScope.launch {
                    repository.deleteNote(event.note)
                }
            }
            is NoteEvent.GetNote -> {
                viewModelScope.launch {
                    _currentNote.value = repository.getNoteById(event.id)
                }
            }
            is NoteEvent.ClearCurrentNote -> {
                _currentNote.value = null
            }
        }
    }
}

sealed class NoteEvent {
    data class InsertNote(val note: Note) : NoteEvent()
    data class DeleteNote(val note: Note) : NoteEvent()
    data class GetNote(val id: Int) : NoteEvent()
    object ClearCurrentNote : NoteEvent()
}

class NoteViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NoteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
