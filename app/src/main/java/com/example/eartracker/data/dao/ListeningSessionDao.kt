package com.example.eartracker.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.eartracker.data.entity.ListeningSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ListeningSessionDao {

    @Insert
    suspend fun insert(session: ListeningSession): Long

    @Query(
        """
        SELECT * FROM listening_sessions
        ORDER BY startedAtEpochMs DESC, id DESC
        """
    )
    fun observeSessions(): Flow<List<ListeningSession>>
}