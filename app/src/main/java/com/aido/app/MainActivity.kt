package com.aido.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aido.app.ui.theme.AidoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            val appVm: AppViewModel = viewModel(factory = AppViewModel.Factory)
            val reduce by appVm.reduceMotion.collectAsStateWithLifecycle()
            val larger by appVm.largerText.collectAsStateWithLifecycle()
            AidoTheme(reduceMotionSetting = reduce, largerText = larger) {
                AidoApp(appVm)
            }
        }
    }
}
