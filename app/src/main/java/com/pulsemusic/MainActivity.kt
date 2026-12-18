package com.pulsemusic

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.pulsemusic.player.MusicPlayerController
import com.pulsemusic.ui.navigation.PulseMusicAppRoot
import com.pulsemusic.ui.theme.PulseMusicTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var playerController: MusicPlayerController

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* Handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        playerController.connect()

        setContent {
            PulseMusicTheme {
                PulseMusicAppRoot()
            }
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            playerController.release()
        }
        super.onDestroy()
    }
}
