package com.example.data

import kotlinx.coroutines.flow.Flow

class DiaryRepository(private val diaryDao: DiaryDao) {
    val allEntries: Flow<List<DiaryEntry>> = diaryDao.getAllEntries()

    suspend fun getEntryById(id: Int): DiaryEntry? {
        return diaryDao.getEntryById(id)
    }

    suspend fun insert(entry: DiaryEntry) {
        diaryDao.insertEntry(entry)
    }

    suspend fun update(entry: DiaryEntry) {
        diaryDao.updateEntry(entry)
    }

    suspend fun delete(entry: DiaryEntry) {
        diaryDao.deleteEntry(entry)
    }

    suspend fun deleteById(id: Int) {
        diaryDao.deleteEntryById(id)
    }
}
