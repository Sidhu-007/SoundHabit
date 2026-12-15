package com.example.eartracker.ui.history

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eartracker.data.entity.ListeningSession
import com.example.eartracker.data.repository.ListeningSessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val sessions: List<ListeningSession> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class HistoryViewModel(
    repository: ListeningSessionRepository
) : ViewModel() {

    val uiState = repository.sessions
        .map { sessions ->
            HistoryUiState(
                sessions = sessions,
                isLoading = false
            )
        }
        .catch { error ->
            Log.e("EarTracker", "History loading failed", error)

            emit(
                HistoryUiState(
                    isLoading = false,
                    error = "Could not load history. Reopen History to retry."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0),
            initialValue = HistoryUiState()
        )
}