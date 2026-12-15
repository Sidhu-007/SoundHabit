package com.example.eartracker.data.database

import androidx.room.Database
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.eartracker.data.dao.ListeningSessionDao
import com.example.eartracker.data.entity.ListeningSession

@Database(
    entities = [ListeningSession::class],
    version = 1,
    exportSchema = true
)
abstract class EarTrackerDatabase : RoomDatabase() {

    abstract fun sessionDao(): ListeningSessionDao
    companion object {

        private var instance: EarTrackerDatabase? = null

        @Synchronized
        fun getInstance(context: Context): EarTrackerDatabase {
            val existing = instance
            if (existing != null) {
                return existing
            }

            val created = Room.databaseBuilder(
                context.applicationContext,
                EarTrackerDatabase::class.java,
                "eartracker.db"
            ).build()

            instance = created
            return created
        }
    }
}