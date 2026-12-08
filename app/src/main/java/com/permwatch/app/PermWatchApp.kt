package com.permwatch.app

import android.app.Application
import com.permwatch.app.service.NotificationHelper

class PermWatchApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
    }
}
