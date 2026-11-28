package com.example.notesapp

import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {
    val allNotes: Flow<List<Note>> = noteDao.observeAllNotes()

    suspend fun addNote(note: Note) {
        noteDao.insert(note)
    }
}