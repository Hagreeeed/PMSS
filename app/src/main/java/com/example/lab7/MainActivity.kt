package com.example.lab7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lab7.domain.device.BleHub
import com.example.lab7.domain.system.SmartSystem
import com.example.lab7.presentation.navigation.AppRoot
import com.example.lab7.presentation.theme.LightTrackerTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val system: SmartSystem by inject()
    private val hub: BleHub by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LightTrackerTheme { AppRoot() } }
    }

    // Activity лише передає події життєвого циклу. Коли екран не видно,
    // датчики, inference, запис і опитування зупиняються.
    override fun onStart() {
        super.onStart()
        system.start()
    }

    override fun onStop() {
        // Поворот екрана перестворює Activity: моніторинг і BLE-з'єднання при цьому не перериваються.
        if (!isChangingConfigurations) {
            system.stop()
            hub.disconnect()
        }
        super.onStop()
    }
}
