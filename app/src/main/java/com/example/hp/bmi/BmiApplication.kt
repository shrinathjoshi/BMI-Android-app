package com.example.hp.bmi

import android.app.Application

class BmiApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
