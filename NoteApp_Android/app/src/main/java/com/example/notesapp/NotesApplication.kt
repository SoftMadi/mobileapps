package com.example.notesapp

import android.app.Application
import androidx.room.Room
import com.example.notesapp.data.NoteDatabase
import com.example.notesapp.data.NoteRepository

class NotesApplication : Application() {
    val repository: NoteRepository by lazy {
        val database = Room.databaseBuilder(
            applicationContext,
            NoteDatabase::class.java,
            "notes.db"
        ).build()
        NoteRepository(database.noteDao())
    }
}
