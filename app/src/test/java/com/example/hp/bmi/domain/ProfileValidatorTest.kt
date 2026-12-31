package com.example.hp.bmi.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileValidatorTest {
    @Test
    fun `accepts a complete valid profile`() {
        val result = ProfileValidator.validate(
            name = "  Shrinath  ",
            ageText = "32",
            phone = "9876543210",
            gender = "Male",
        )

        assertTrue(result.isValid)
        assertEquals("Shrinath", result.profile?.name)
        assertEquals(32, result.profile?.age)
        assertEquals("9876543210", result.profile?.phone)
        assertEquals("Male", result.profile?.gender)
    }

    @Test
    fun `rejects blank name`() {
        val result = ProfileValidator.validate("   ", "32", "9876543210", "Male")

        assertEquals(ProfileFieldError.NAME_REQUIRED, result.nameError)
        assertNull(result.profile)
        assertFalse(result.isValid)
    }

    @Test
    fun `rejects non numeric and out of range ages`() {
        listOf("", "abc", "0", "121", "12.5").forEach { age ->
            val result = ProfileValidator.validate("Shrinath", age, "9876543210", "Male")
            assertEquals("age=$age", ProfileFieldError.AGE_INVALID, result.ageError)
            assertNull(result.profile)
        }
    }

    @Test
    fun `accepts age range boundaries`() {
        assertTrue(ProfileValidator.validate("A", "1", "9876543210", "Male").isValid)
        assertTrue(ProfileValidator.validate("A", "120", "9876543210", "Female").isValid)
    }

    @Test
    fun `rejects phone numbers that are not exactly ten digits`() {
        listOf("", "123456789", "12345678901", "98765abcde", "98765 43210").forEach { phone ->
            val result = ProfileValidator.validate("Shrinath", "32", phone, "Male")
            assertEquals("phone=$phone", ProfileFieldError.PHONE_INVALID, result.phoneError)
            assertNull(result.profile)
        }
    }

    @Test
    fun `rejects missing or unknown gender`() {
        listOf("", "Other").forEach { gender ->
            val result = ProfileValidator.validate("Shrinath", "32", "9876543210", gender)
            assertEquals(ProfileFieldError.GENDER_REQUIRED, result.genderError)
            assertNull(result.profile)
        }
    }

    @Test
    fun `does not produce a profile unless every field is valid`() {
        val result = ProfileValidator.validate("", "abc", "123", "")

        assertNotNull(result.nameError)
        assertNotNull(result.ageError)
        assertNotNull(result.phoneError)
        assertNotNull(result.genderError)
        assertNull(result.profile)
    }
}
