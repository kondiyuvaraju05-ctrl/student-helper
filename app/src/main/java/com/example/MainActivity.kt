package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.notifications.AcademicNotificationScheduler
import com.example.ui.navigation.StudentHelperApp
import com.example.ui.theme.StudentHelperTheme

class MainActivity : ComponentActivity() {
    private val pendingNotificationRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AcademicNotificationScheduler.createNotificationChannels(this)
        pendingNotificationRoute.value = intent?.getStringExtra(
            AcademicNotificationScheduler.EXTRA_TARGET_ROUTE
        )
        setContent {
            StudentHelperTheme {
                StudentHelperApp(initialTargetRoute = pendingNotificationRoute.value)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNotificationRoute.value = intent.getStringExtra(
            AcademicNotificationScheduler.EXTRA_TARGET_ROUTE
        )
    }
}
