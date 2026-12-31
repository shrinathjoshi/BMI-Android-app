package com.example.hp.bmi.data

import android.content.ContentValues
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LegacyDataCompatibilityTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun resetStorage() {
        context.getSharedPreferences(ProfileRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        val helper = BmiDatabase(context)
        helper.writableDatabase.execSQL("DROP TABLE IF EXISTS ${BmiDatabase.TABLE_NAME}")
        helper.writableDatabase.execSQL(LEGACY_CREATE_TABLE_SQL)
        helper.close()
    }

    @After
    fun cleanStorage() {
        context.getSharedPreferences(ProfileRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        val helper = BmiDatabase(context)
        helper.writableDatabase.execSQL("DELETE FROM ${BmiDatabase.TABLE_NAME}")
        helper.close()
    }

    @Test
    fun readsTheOriginalProfilePreferenceKeys() {
        context.getSharedPreferences(ProfileRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("name", "Legacy User")
            .putInt("age", 41)
            .putString("gender", "Female")
            .putString("phone", "9876543210")
            .putBoolean("ne", true)
            .commit()

        val repository = ProfileRepository(context)

        assertTrue(repository.isRegistered())
        val profile = repository.getProfile()
        assertNotNull(profile)
        assertEquals("Legacy User", profile?.name)
        assertEquals(41, profile?.age)
        assertEquals("Female", profile?.gender)
        assertEquals("9876543210", profile?.phone)
    }

    @Test
    fun readsLegacyBmiRowsNewestFirstAndAppendsWithoutChangingSchema() = runBlocking {
        val legacyDatabase = BmiDatabase(context)
        val database = legacyDatabase.writableDatabase
        database.insert(
            BmiDatabase.TABLE_NAME,
            null,
            ContentValues().apply {
                put(BmiDatabase.COLUMN_BMI, 22.5)
                put(BmiDatabase.COLUMN_CREATED_AT, "2020-01-02 03:04:05")
            },
        )
        database.insert(
            BmiDatabase.TABLE_NAME,
            null,
            ContentValues().apply {
                put(BmiDatabase.COLUMN_BMI, 27.1)
                put(BmiDatabase.COLUMN_CREATED_AT, "2021-02-03 04:05:06")
            },
        )
        legacyDatabase.close()

        val repository = BmiRepository(BmiDatabase(context))
        val existing = repository.getAll().getOrThrow()

        assertEquals(2, existing.size)
        assertEquals(27.1, existing[0].bmi, 0.001)
        assertEquals(22.5, existing[1].bmi, 0.001)
        assertEquals("2021-02-03 04:05:06", existing[0].createdAt)

        val insertedId = repository.save(30.25).getOrThrow()
        assertTrue(insertedId > 0)

        val updated = repository.getAll().getOrThrow()
        assertEquals(3, updated.size)
        assertEquals(30.25, updated[0].bmi, 0.001)
        assertTrue(updated[0].createdAt.isNotBlank())
    }

    private companion object {
        const val LEGACY_CREATE_TABLE_SQL =
            "create table Bmi(id integer primary key AUTOINCREMENT," +
                "bmi real,created_at datetime default  current_timestamp)"
    }
}
