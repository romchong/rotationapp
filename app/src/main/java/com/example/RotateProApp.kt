package com.example

import android.app.Application
import com.example.data.InstalledAppsRepository
import com.example.data.PreferencesRepository
import com.example.data.RotateProDatabase
import com.example.data.RotationRuleRepository

class RotateProApp : Application() {
    val database: RotateProDatabase by lazy {
        RotateProDatabase.getInstance(this)
    }

    val ruleRepository: RotationRuleRepository by lazy {
        RotationRuleRepository(database.appRotationRuleDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(this)
    }

    val installedAppsRepository: InstalledAppsRepository by lazy {
        InstalledAppsRepository(this)
    }
}
