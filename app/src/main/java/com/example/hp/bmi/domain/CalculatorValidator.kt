package com.example.hp.bmi.domain

enum class CalculatorFieldError {
    HEIGHT_REQUIRED,
    WEIGHT_REQUIRED,
    WEIGHT_INVALID,
}

data class CalculatorValidation(
    val heightError: CalculatorFieldError? = null,
    val weightError: CalculatorFieldError? = null,
    val weightKg: Double? = null,
) {
    val isValid: Boolean
        get() = weightKg != null
}

object CalculatorValidator {
    const val MAX_WEIGHT_KG = 500.0

    fun validate(feet: Int, inches: Int, weightText: String): CalculatorValidation {
        val heightError = if (feet == 0 && inches == 0) {
            CalculatorFieldError.HEIGHT_REQUIRED
        } else {
            null
        }

        val trimmedWeight = weightText.trim()
        val parsedWeight = trimmedWeight.toDoubleOrNull()
        val weightError = when {
            trimmedWeight.isEmpty() -> CalculatorFieldError.WEIGHT_REQUIRED
            parsedWeight == null || !parsedWeight.isFinite() || parsedWeight <= 0.0 ||
                parsedWeight > MAX_WEIGHT_KG -> CalculatorFieldError.WEIGHT_INVALID
            else -> null
        }

        return CalculatorValidation(
            heightError = heightError,
            weightError = weightError,
            weightKg = if (heightError == null && weightError == null) parsedWeight else null,
        )
    }
}
