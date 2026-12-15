package com.example.eartracker.data.repository

import com.example.eartracker.data.dao.ListeningSessionDao
import com.example.eartracker.data.entity.ListeningSession
import kotlinx.coroutines.flow.Flow

class ListeningSessionRepository(
    private val dao: ListeningSessionDao
) {

    val sessions: Flow<List<ListeningSession>> =
        dao.observeSessions()

    suspend fun save(session: ListeningSession): Long {
        return dao.insert(session)
    }
}