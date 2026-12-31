package com.example.hp.bmi.ui.registration

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.hp.bmi.data.ProfileRepository
import com.example.hp.bmi.domain.ProfileValidation
import com.example.hp.bmi.domain.ProfileValidator

data class RegistrationUiState(
    val name: String = "",
    val age: String = "",
    val phone: String = "",
    val gender: String = "",
    val validation: ProfileValidation? = null,
)

class RegistrationViewModel(
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    var uiState by mutableStateOf(RegistrationUiState())
        private set

    fun onNameChange(value: String) {
        uiState = uiState.copy(
            name = value,
            validation = uiState.validation?.copy(nameError = null),
        )
    }

    fun onAgeChange(value: String) {
        uiState = uiState.copy(
            age = value.filter(Char::isDigit).take(MAX_AGE_DIGITS),
            validation = uiState.validation?.copy(ageError = null),
        )
    }

    fun onPhoneChange(value: String) {
        uiState = uiState.copy(
            phone = value.filter(Char::isDigit).take(ProfileValidator.PHONE_LENGTH),
            validation = uiState.validation?.copy(phoneError = null),
        )
    }

    fun onGenderChange(value: String) {
        uiState = uiState.copy(
            gender = value,
            validation = uiState.validation?.copy(genderError = null),
        )
    }

    fun submit(onRegistered: () -> Unit) {
        val validation = ProfileValidator.validate(
            name = uiState.name,
            ageText = uiState.age,
            phone = uiState.phone,
            gender = uiState.gender,
        )

        if (!validation.isValid) {
            uiState = uiState.copy(validation = validation)
            return
        }

        // Persist only after every field has passed validation.
        profileRepository.saveProfile(requireNotNull(validation.profile))
        onRegistered()
    }

    private companion object {
        const val MAX_AGE_DIGITS = 3
    }
}
