package com.example.hp.bmi.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BmiDatabase(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION,
) {
    override fun onCreate(database: SQLiteDatabase) {
        database.execSQL(CREATE_TABLE_SQL)
    }

    override fun onUpgrade(database: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Version 1 is shared with the original app. Do not alter the schema.
    }

    companion object {
        const val DATABASE_NAME = "Bmidb"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME = "Bmi"
        const val COLUMN_ID = "id"
        const val COLUMN_BMI = "bmi"
        const val COLUMN_CREATED_AT = "created_at"

        private const val CREATE_TABLE_SQL =
            "create table Bmi(id integer primary key AUTOINCREMENT," +
                "bmi real,created_at datetime default  current_timestamp)"
    }
}
