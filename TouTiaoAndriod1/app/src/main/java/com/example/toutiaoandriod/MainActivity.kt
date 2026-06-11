package com.example.toutiaoandriod

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.toutiaoandriod.ui.screens.main.MainScreen
import com.example.toutiaoandriod.ui.theme.TouTiaoAndriodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TouTiaoAndriodTheme {
                MainScreen()
            }
        }
    }
}
