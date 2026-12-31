package com.example.hp.bmi.domain

import java.util.Locale

object BmiCalculator {
    const val UNDERWEIGHT_LIMIT = 18.5
    const val NORMAL_LIMIT = 25.0
    const val OVERWEIGHT_LIMIT = 30.0

    fun calculate(weightKg: Double, totalInches: Int): Double {
        require(weightKg.isFinite() && weightKg > 0.0) { "Weight must be a positive number" }
        require(totalInches > 0) { "Height must be a positive number" }

        val heightMeters = totalInches * 0.0254
        return weightKg / (heightMeters * heightMeters)
    }

    fun categoryFor(bmi: Double): BmiCategory = when {
        bmi < UNDERWEIGHT_LIMIT -> BmiCategory.UNDERWEIGHT
        bmi < NORMAL_LIMIT -> BmiCategory.NORMAL
        bmi < OVERWEIGHT_LIMIT -> BmiCategory.OVERWEIGHT
        else -> BmiCategory.OBESE
    }

    fun formatBmi(bmi: Double): String = String.format(Locale.US, "%.2f", bmi)

    fun shareText(bmi: Double, categoryLabel: String): String =
        "My BMI is ${formatBmi(bmi)} ($categoryLabel)."
}
