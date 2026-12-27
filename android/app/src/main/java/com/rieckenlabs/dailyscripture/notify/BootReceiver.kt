package com.rieckenlabs.dailyscripture.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rieckenlabs.dailyscripture.data.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = AppRepository(context.applicationContext).currentSettings()
                if (settings.reminderEnabled) {
                    ReminderWorker.schedule(context.applicationContext, settings.reminderHour, settings.reminderMinute)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
