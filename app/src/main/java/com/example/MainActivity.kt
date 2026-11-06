package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.screens.CameraMainScreen
import com.example.ui.theme.CamaraKdfTheme
import com.example.ui.viewmodel.CameraViewModel

class MainActivity : ComponentActivity() {
    private val cameraViewModel: CameraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CamaraKdfTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CameraMainScreen(viewModel = cameraViewModel)
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        return when (keyCode) {
            android.view.KeyEvent.KEYCODE_VOLUME_UP -> {
                cameraViewModel.zoomIn()
                true
            }
            android.view.KeyEvent.KEYCODE_VOLUME_DOWN -> {
                cameraViewModel.zoomOut()
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
