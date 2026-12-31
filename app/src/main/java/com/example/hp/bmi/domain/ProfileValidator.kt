package com.example.hp.bmi.domain

enum class ProfileFieldError {
    NAME_REQUIRED,
    AGE_INVALID,
    PHONE_INVALID,
    GENDER_REQUIRED,
}

data class ProfileValidation(
    val nameError: ProfileFieldError? = null,
    val ageError: ProfileFieldError? = null,
    val phoneError: ProfileFieldError? = null,
    val genderError: ProfileFieldError? = null,
    val profile: Profile? = null,
) {
    val isValid: Boolean
        get() = profile != null
}

object ProfileValidator {
    const val MIN_AGE = 1
    const val MAX_AGE = 120
    const val PHONE_LENGTH = 10
    const val GENDER_MALE = "Male"
    const val GENDER_FEMALE = "Female"

    private val phonePattern = Regex("^\\d{$PHONE_LENGTH}$")

    fun validate(
        name: String,
        ageText: String,
        phone: String,
        gender: String,
    ): ProfileValidation {
        val trimmedName = name.trim()
        val nameError = if (trimmedName.isEmpty()) ProfileFieldError.NAME_REQUIRED else null

        val age = ageText.trim().toIntOrNull()?.takeIf { it in MIN_AGE..MAX_AGE }
        val ageError = if (age == null) ProfileFieldError.AGE_INVALID else null

        val phoneError = if (phonePattern.matches(phone)) null else ProfileFieldError.PHONE_INVALID

        val genderError = if (gender == GENDER_MALE || gender == GENDER_FEMALE) {
            null
        } else {
            ProfileFieldError.GENDER_REQUIRED
        }

        val profile = if (nameError == null && age != null && phoneError == null && genderError == null) {
            Profile(
                name = trimmedName,
                age = age,
                phone = phone,
                gender = gender,
            )
        } else {
            null
        }

        return ProfileValidation(
            nameError = nameError,
            ageError = ageError,
            phoneError = phoneError,
            genderError = genderError,
            profile = profile,
        )
    }
}
