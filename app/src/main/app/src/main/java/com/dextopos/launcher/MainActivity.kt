package com.dextopos.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dextopos.launcher.ui.DextopScreen
import com.dextopos.launcher.ui.DextopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DextopTheme {
                DextopScreen()
            }
        }
    }
}
