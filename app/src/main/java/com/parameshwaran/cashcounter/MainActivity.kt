package com.parameshwaran.cashcounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.parameshwaran.cashcounter.ui.CashCounterScreen
import com.parameshwaran.cashcounter.ui.theme.CashCounterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CashCounterTheme {
                CashCounterScreen(onBack = { finish() })
            }
        }
    }
}
