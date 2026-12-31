package com.example.hp.bmi.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class BmiCalculatorTest {
    @Test
    fun `calculates BMI from kilograms and feet and inches`() {
        // 5'9" = 69 inches = 1.7526 m; 70 / 1.7526^2 = 22.789...
        val bmi = BmiCalculator.calculate(weightKg = 70.0, totalInches = 69)

        assertEquals(22.789, bmi, 0.001)
    }

    @Test
    fun `supports decimal weight`() {
        val withDecimal = BmiCalculator.calculate(weightKg = 70.5, totalInches = 69)
        val truncated = BmiCalculator.calculate(weightKg = 70.0, totalInches = 69)

        assertEquals(true, withDecimal > truncated)
    }

    @Test
    fun `uses standard category boundaries`() {
        assertEquals(BmiCategory.UNDERWEIGHT, BmiCalculator.categoryFor(18.49))
        assertEquals(BmiCategory.NORMAL, BmiCalculator.categoryFor(18.5))
        assertEquals(BmiCategory.NORMAL, BmiCalculator.categoryFor(24.99))
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.categoryFor(25.0))
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.categoryFor(29.99))
        assertEquals(BmiCategory.OBESE, BmiCalculator.categoryFor(30.0))
    }

    @Test
    fun `formats BMI to two decimal places`() {
        assertEquals("22.79", BmiCalculator.formatBmi(22.785))
        assertEquals("25.00", BmiCalculator.formatBmi(25.0))
    }

    @Test
    fun `builds share text from formatted BMI and category`() {
        assertEquals(
            "My BMI is 22.79 (Normal).",
            BmiCalculator.shareText(22.785, "Normal"),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects zero weight`() {
        BmiCalculator.calculate(weightKg = 0.0, totalInches = 69)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects zero height`() {
        BmiCalculator.calculate(weightKg = 70.0, totalInches = 0)
    }
}
