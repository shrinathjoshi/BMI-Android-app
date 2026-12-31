package com.example.hp.bmi.data

import android.content.ContentValues
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BmiRepository(private val database: BmiDatabase) {
    suspend fun save(bmi: Double): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val values = ContentValues().apply {
                put(BmiDatabase.COLUMN_BMI, bmi)
            }
            val rowId = database.writableDatabase.insert(BmiDatabase.TABLE_NAME, null, values)
            check(rowId >= 0) { "Could not save BMI" }
            rowId
        }
    }

    suspend fun getAll(): Result<List<BmiEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val entries = mutableListOf<BmiEntry>()
            val columns = arrayOf(
                BmiDatabase.COLUMN_ID,
                BmiDatabase.COLUMN_BMI,
                BmiDatabase.COLUMN_CREATED_AT,
            )

            database.readableDatabase.query(
                BmiDatabase.TABLE_NAME,
                columns,
                null,
                null,
                null,
                null,
                "datetime(${BmiDatabase.COLUMN_CREATED_AT}) DESC, ${BmiDatabase.COLUMN_ID} DESC",
            ).use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(BmiDatabase.COLUMN_ID)
                val bmiIndex = cursor.getColumnIndexOrThrow(BmiDatabase.COLUMN_BMI)
                val createdAtIndex = cursor.getColumnIndexOrThrow(BmiDatabase.COLUMN_CREATED_AT)

                while (cursor.moveToNext()) {
                    entries += BmiEntry(
                        id = cursor.getLong(idIndex),
                        bmi = cursor.getDouble(bmiIndex),
                        createdAt = cursor.getString(createdAtIndex).orEmpty(),
                    )
                }
            }
            entries
        }
    }
}
