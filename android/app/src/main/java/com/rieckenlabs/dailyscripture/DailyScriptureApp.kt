package com.rieckenlabs.dailyscripture

import android.app.Application
import com.rieckenlabs.dailyscripture.notify.ReminderWorker

class DailyScriptureApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ReminderWorker.ensureChannel(this)
    }
}
