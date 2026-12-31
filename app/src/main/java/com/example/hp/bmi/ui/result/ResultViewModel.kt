package com.example.hp.bmi.ui.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hp.bmi.data.BmiRepository
import com.example.hp.bmi.domain.BmiCalculator
import com.example.hp.bmi.domain.BmiCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SaveState {
    IDLE,
    SAVING,
    SAVED,
    ERROR,
}

class ResultViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val bmiRepository: BmiRepository,
) : ViewModel() {
    val bmi: Double = requireNotNull(savedStateHandle.get<String>(KEY_BMI)?.toDoubleOrNull()) {
        "Missing BMI result"
    }
    val category: BmiCategory = BmiCalculator.categoryFor(bmi)

    private val _saveState = MutableStateFlow(
        if (savedStateHandle.get<Boolean>(KEY_SAVED) == true) SaveState.SAVED else SaveState.IDLE,
    )
    val saveState = _saveState.asStateFlow()

    fun save() {
        if (_saveState.value == SaveState.SAVING || _saveState.value == SaveState.SAVED) return

        _saveState.value = SaveState.SAVING
        viewModelScope.launch {
            bmiRepository.save(bmi).fold(
                onSuccess = {
                    savedStateHandle[KEY_SAVED] = true
                    _saveState.value = SaveState.SAVED
                },
                onFailure = {
                    _saveState.value = SaveState.ERROR
                },
            )
        }
    }

    fun errorShown() {
        if (_saveState.value == SaveState.ERROR) {
            _saveState.value = SaveState.IDLE
        }
    }

    companion object {
        const val KEY_BMI = "bmi"
        private const val KEY_SAVED = "saved"
    }
}
