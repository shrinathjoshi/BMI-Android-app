package com.example.hp.bmi.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hp.bmi.data.BmiEntry
import com.example.hp.bmi.data.BmiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Empty : HistoryUiState
    data object Error : HistoryUiState
    data class Content(val entries: List<BmiEntry>) : HistoryUiState
}

class HistoryViewModel(
    private val bmiRepository: BmiRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = HistoryUiState.Loading
        viewModelScope.launch {
            bmiRepository.getAll().fold(
                onSuccess = { entries ->
                    _state.value = if (entries.isEmpty()) {
                        HistoryUiState.Empty
                    } else {
                        HistoryUiState.Content(entries)
                    }
                },
                onFailure = {
                    _state.value = HistoryUiState.Error
                },
            )
        }
    }
}
