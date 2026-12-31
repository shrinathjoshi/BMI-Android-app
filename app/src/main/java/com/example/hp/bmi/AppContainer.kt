package com.example.hp.bmi

import android.content.Context
import com.example.hp.bmi.data.BmiDatabase
import com.example.hp.bmi.data.BmiRepository
import com.example.hp.bmi.data.ProfileRepository

class AppContainer(context: Context) {
    val profileRepository = ProfileRepository(context)
    val bmiRepository = BmiRepository(BmiDatabase(context))
}
