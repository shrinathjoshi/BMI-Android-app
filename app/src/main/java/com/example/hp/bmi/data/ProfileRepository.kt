package com.example.hp.bmi.data

import android.content.Context
import com.example.hp.bmi.domain.Profile

class ProfileRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun isRegistered(): Boolean = preferences.getBoolean(KEY_REGISTERED, false)

    fun getProfile(): Profile? {
        if (!isRegistered()) return null

        return Profile(
            name = preferences.getString(KEY_NAME, "").orEmpty(),
            age = preferences.getInt(KEY_AGE, 0),
            phone = preferences.getString(KEY_PHONE, "").orEmpty(),
            gender = preferences.getString(KEY_GENDER, "").orEmpty(),
        )
    }

    fun saveProfile(profile: Profile) {
        preferences.edit()
            .putString(KEY_NAME, profile.name)
            .putInt(KEY_AGE, profile.age)
            .putString(KEY_GENDER, profile.gender)
            .putString(KEY_PHONE, profile.phone)
            .putBoolean(KEY_REGISTERED, true)
            .apply()
    }

    companion object {
        const val PREFERENCES_NAME = "userDetails"
        const val KEY_NAME = "name"
        const val KEY_AGE = "age"
        const val KEY_GENDER = "gender"
        const val KEY_PHONE = "phone"
        const val KEY_REGISTERED = "ne"
    }
}
