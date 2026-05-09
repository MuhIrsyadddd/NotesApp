package com.example.notesapp

import android.app.Application
import androidx.room.Room
import com.example.notesapp.data.local.NoteDatabase
import com.example.notesapp.data.repository.NoteRepositoryImpl
import com.example.notesapp.domain.repository.NoteRepository

class NoteApplication : Application() {
    lateinit var repository: NoteRepository

    override fun onCreate() {
        super.onCreate()
        val database = Room.databaseBuilder(
            applicationContext,
            NoteDatabase::class.java,
            NoteDatabase.DATABASE_NAME
        ).build()
        repository = NoteRepositoryImpl(database.noteDao)
    }
}
