package com.rotarylauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.ui.theme.RotaryLauncherTheme
import com.rotarylauncher.feature.settings.SettingsFullScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsActivity : ComponentActivity() {

    @Inject
    lateinit var homeCoordinator: HomeCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaunchedEffect(homeCoordinator) {
                homeCoordinator.openWidgetsPageEvents.collect {
                    startActivity(
                        Intent(this@SettingsActivity, LauncherActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    )
                    finish()
                }
            }
            RotaryLauncherTheme(dynamicColor = true) {
                SettingsFullScreen(onClose = { finish() })
            }
        }
    }
}
