package com.parameshwaran.cashcounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.parameshwaran.cashcounter.ui.AboutScreen
import com.parameshwaran.cashcounter.ui.Backdrop
import com.parameshwaran.cashcounter.ui.CashCounterScreen
import com.parameshwaran.cashcounter.ui.CashCounterViewModel
import com.parameshwaran.cashcounter.ui.SettingsScreen
import com.parameshwaran.cashcounter.ui.theme.CashCounterTheme

private enum class Screen { Counter, Settings, About }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CashCounterTheme {
                val vm: CashCounterViewModel = viewModel()
                var screen by rememberSaveable { mutableStateOf(Screen.Counter) }
                val goBack = { screen = if (screen == Screen.About) Screen.Settings else Screen.Counter }
                BackHandler(enabled = screen != Screen.Counter, onBack = goBack)
                // On tablets and in landscape, keep the content in a centred column of
                // phone-like width so rows and the total bar don't stretch edge to edge.
                Box(Modifier.fillMaxSize()) {
                    Backdrop()
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                    ) {
                        when (screen) {
                            Screen.Counter -> CashCounterScreen(onOpenSettings = { screen = Screen.Settings }, vm = vm)
                            Screen.Settings -> SettingsScreen(vm, onBack = goBack, onOpenAbout = { screen = Screen.About })
                            Screen.About -> AboutScreen(onBack = goBack)
                        }
                    }
                }
            }
        }
    }
}
