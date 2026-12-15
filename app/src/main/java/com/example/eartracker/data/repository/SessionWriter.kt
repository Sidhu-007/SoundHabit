package com.example.eartracker.data.repository

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.eartracker.data.database.EarTrackerDatabase
import com.example.eartracker.data.entity.ListeningSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SessionWriter {

    private val scope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun save(context: Context, session: ListeningSession?) {
        if (session == null) return

        val appContext = context.applicationContext

        scope.launch {
            try {
                val repository = ListeningSessionRepository(
                    EarTrackerDatabase
                        .getInstance(appContext)
                        .sessionDao()
                )

                val id = repository.save(session)
                Log.d("EarTracker", "Saved session id=$id")
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("EarTracker", "Session save failed", error)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        appContext,
                        "Could not save this session.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}