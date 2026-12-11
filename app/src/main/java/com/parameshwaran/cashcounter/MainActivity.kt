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
import com.parameshwaran.cashcounter.ui.AboutScreen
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
                when (screen) {
                    Screen.Counter -> CashCounterScreen(onOpenSettings = { screen = Screen.Settings }, vm = vm)
                    Screen.Settings -> SettingsScreen(vm, onBack = goBack, onOpenAbout = { screen = Screen.About })
                    Screen.About -> AboutScreen(onBack = goBack)
                }
            }
        }
    }
}
