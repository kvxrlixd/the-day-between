package io.github.kvxrlixd.thedaybetween

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.github.kvxrlixd.thedaybetween.ui.AppNavigation
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as DayBetweenApp
        setContent {
            val settings by app.preferences.settings.collectAsState()
            DayBetweenTheme(themeMode = settings.themeMode) {
                AppNavigation()
            }
        }
    }
}
