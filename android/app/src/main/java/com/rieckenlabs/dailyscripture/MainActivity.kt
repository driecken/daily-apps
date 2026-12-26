package com.rieckenlabs.dailyscripture

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import com.rieckenlabs.dailyscripture.ui.AppViewModel
import com.rieckenlabs.dailyscripture.ui.DailyScriptureRoot
import com.rieckenlabs.dailyscripture.ui.theme.DailyScriptureTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 33 &&
            !NotificationManagerCompat.from(this).areNotificationsEnabled()
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1001,
            )
        }
        setContent {
            DailyScriptureTheme {
                LaunchedEffect(Unit) {
                    NotificationManagerCompat.from(this@MainActivity).cancel(1001)
                }
                DailyScriptureRoot(viewModel)
            }
        }
    }
}
