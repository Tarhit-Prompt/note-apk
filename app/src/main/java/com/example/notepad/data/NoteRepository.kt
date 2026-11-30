package com.example.notepad.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    fun searchNotes(query: String): Flow<List<NoteEntity>> =
        if (query.isBlank()) allNotes else noteDao.searchNotes(query.trim())

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getNoteById(id)

    suspend fun saveNote(
        id: Long?,
        title: String,
        content: String,
        isPinned: Boolean,
        colorIndex: Int
    ) {
        val cleanTitle = title.trim()
        val cleanContent = content.trimEnd()
        if (cleanTitle.isEmpty() && cleanContent.isBlank()) {
            if (id != null && id != 0L) {
                noteDao.getNoteById(id)?.let { noteDao.deleteNote(it) }
            }
            return
        }

        val now = System.currentTimeMillis()
        if (id == null || id == 0L) {
            noteDao.insertNote(
                NoteEntity(
                    title = cleanTitle.ifEmpty { "Untitled Note" },
                    content = cleanContent,
                    isPinned = isPinned,
                    colorIndex = colorIndex,
                    updatedAt = now
                )
            )
        } else {
            noteDao.updateNote(
                NoteEntity(
                    id = id,
                    title = cleanTitle.ifEmpty { "Untitled Note" },
                    content = cleanContent,
                    isPinned = isPinned,
                    colorIndex = colorIndex,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun togglePin(note: NoteEntity) {
        noteDao.updateNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }
}
