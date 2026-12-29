package io.github.kvxrlixd.thedaybetween

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.github.kvxrlixd.thedaybetween.ui.AppNavigation
import io.github.kvxrlixd.thedaybetween.ui.lock.LockScreen
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme

class MainActivity : ComponentActivity() {
    private val app by lazy { application as DayBetweenApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by app.preferences.settings.collectAsState()
            val lockEnabled by app.lockManager.isLockEnabled.collectAsState()
            val unlocked by app.lockManager.isUnlocked.collectAsState()

            LaunchedEffect(settings.blockScreenshots) {
                if (settings.blockScreenshots) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            DayBetweenTheme(
                themeMode = settings.themeMode,
                fontScale = settings.fontScale,
            ) {
                if (lockEnabled && !unlocked) {
                    LockScreen(lockManager = app.lockManager)
                } else {
                    AppNavigation()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        app.lockManager.onForegrounded(app.preferences.current.autoLockTimeoutSec)
    }

    override fun onStop() {
        super.onStop()
        app.lockManager.onBackgrounded()
    }
}
