package com.example.lull

import android.app.Application
import com.example.lull.data.AppDatabase
import com.example.lull.data.RuleRepository

class LullApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(private val context: Application) {

    val ruleRepository: RuleRepository by lazy {
        RuleRepository(AppDatabase.get(context).ruleDao())
    }
}
