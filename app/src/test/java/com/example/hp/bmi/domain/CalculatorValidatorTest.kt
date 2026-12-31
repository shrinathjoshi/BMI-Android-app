package com.example.hp.bmi.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorValidatorTest {
    @Test
    fun `accepts a valid height and decimal weight`() {
        val result = CalculatorValidator.validate(feet = 5, inches = 9, weightText = "70.5")

        assertTrue(result.isValid)
        assertNull(result.heightError)
        assertNull(result.weightError)
        assertEquals(70.5, result.weightKg ?: 0.0, 0.0)
    }

    @Test
    fun `rejects zero total height`() {
        val result = CalculatorValidator.validate(feet = 0, inches = 0, weightText = "70")

        assertEquals(CalculatorFieldError.HEIGHT_REQUIRED, result.heightError)
        assertTrue(!result.isValid)
    }

    @Test
    fun `rejects missing weight`() {
        val result = CalculatorValidator.validate(feet = 5, inches = 9, weightText = "   ")

        assertEquals(CalculatorFieldError.WEIGHT_REQUIRED, result.weightError)
        assertTrue(!result.isValid)
    }

    @Test
    fun `rejects non numeric zero negative and excessive weight`() {
        listOf("abc", "0", "-1", "NaN", "Infinity", "501").forEach { weight ->
            val result = CalculatorValidator.validate(feet = 5, inches = 9, weightText = weight)
            assertEquals("weight=$weight", CalculatorFieldError.WEIGHT_INVALID, result.weightError)
            assertTrue(!result.isValid)
        }
    }

    @Test
    fun `accepts maximum supported weight`() {
        val result = CalculatorValidator.validate(feet = 6, inches = 0, weightText = "500")

        assertTrue(result.isValid)
    }
}
