package com.example.mobileadvappnew.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileadvappnew.utils.NetworkSimulator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DownloadUiState(
    val userProfile: String = "Memuat profil...",
    val progress: Int = 0,
    val statusMessage: String = "Siap Mengunduh"
)

class AsyncViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DownloadUiState())
    val uiState: StateFlow<DownloadUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    fun startDataFetch(simulateError: Boolean = false) {
        fetchJob?.cancel()

        _uiState.value = DownloadUiState(
            userProfile = "Memuat profil...",
            progress = 0,
            statusMessage = "Progres Unduhan: 0%"
        )

        fetchJob = viewModelScope.launch {
            val progressFlow = NetworkSimulator.fetchRealtimeData(simulateError)
            val profileFlow = NetworkSimulator.fetchUserProfile()

            progressFlow.combine(profileFlow) { progress, profile ->
                DownloadUiState(
                    userProfile = profile,
                    progress = progress,
                    statusMessage = "Progres Unduhan: $progress%"
                )
            }
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        statusMessage = "Error: ${exception.message}"
                    )
                }
                .collect { combinedState ->
                    _uiState.value = combinedState
                }
        }
    }

    fun cancelDataFetch() {
        if (fetchJob?.isActive == true) {
            fetchJob?.cancel()
            _uiState.value = _uiState.value.copy(
                statusMessage = "Progres Dihentikan / Dibatalkan oleh Pengguna"
            )
        }
    }
}