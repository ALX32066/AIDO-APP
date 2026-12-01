package com.aido.app

import android.app.Application
import com.aido.app.data.AidoRepository
import com.aido.app.data.DemoAidoRepository
import com.aido.app.data.UserPrefs

object ServiceLocator {
    lateinit var prefs: UserPrefs
        private set
    lateinit var appContext: Application
        private set

    val mqttManager: AidoMqttManager by lazy { AidoMqttManager(appContext) }

    /** Replace with a Firebase-backed repository when the backend is wired in. */
    val repo: AidoRepository by lazy { DemoAidoRepository() }

    fun init(app: Application) {
        appContext = app
        prefs = UserPrefs(app)
    }
}

class AidoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
