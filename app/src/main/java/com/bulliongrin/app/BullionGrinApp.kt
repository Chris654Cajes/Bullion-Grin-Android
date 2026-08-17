package com.bulliongrin.app

import android.app.Application
import com.bulliongrin.app.utils.NotificationHelper

class BullionGrinApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Bullion Grin is dark-theme only — no day/night switching needed.
        NotificationHelper.createNotificationChannels(this)
    }
}
