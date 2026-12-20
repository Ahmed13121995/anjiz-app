package com.anjiz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anjiz.app.ui.screens.TodayScreen
import com.anjiz.app.ui.theme.AnjizTheme
import com.anjiz.app.ui.theme.BgWarmLight
import com.anjiz.app.ui.viewmodel.TodayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnjizTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(modifier = Modifier.fillMaxSize(), color = BgWarmLight) {
                        val vm: TodayViewModel = viewModel()
                        TodayScreen(viewModel = vm)
                    }
                }
            }
        }
    }
}
