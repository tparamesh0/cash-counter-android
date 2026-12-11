package com.parameshwaran.cashcounter.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parameshwaran.cashcounter.BuildConfig
import com.parameshwaran.cashcounter.R
import com.parameshwaran.cashcounter.ui.theme.CC

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Backdrop()
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { ScreenTopBar("About", onBack) },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = "Cash Counter logo",
                    modifier = Modifier
                        .size(128.dp)
                        .shadow(8.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp)),
                )
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = CC.Navy)) { append("Cash ") }
                        withStyle(SpanStyle(color = CC.Purple)) { append("Counter") }
                    },
                    fontSize = 32.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic,
                )
                Text(
                    "Version ${BuildConfig.VERSION_NAME}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(CC.Blue, CC.PurpleLight)))
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                )

                SettingsCard("App details") {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                        InfoRow("Developer", "Parameshwaran")
                        InfoRow("Version", BuildConfig.VERSION_NAME)
                        InfoRow("Build", BuildConfig.VERSION_CODE.toString())
                        InfoRow("Package", BuildConfig.APPLICATION_ID)
                    }
                }

                SettingsCard("About this app") {
                    Text(
                        "Cash Counter helps you count Indian currency notes and coins quickly. " +
                            "Enter how many of each note you have and the app shows the total in " +
                            "numbers and in words. Save counts to the 24-hour history, add your own " +
                            "notes and set your own note photos in Settings.",
                        fontSize = 15.sp, color = CC.Navy, lineHeight = 21.sp,
                        modifier = Modifier.padding(18.dp),
                    )
                }

                SettingsCard("Privacy") {
                    Text(
                        "Works fully offline. There are no ads and no tracking. Your counts, history " +
                            "and photos stay on this phone and are never uploaded.",
                        fontSize = 15.sp, color = CC.Navy, lineHeight = 21.sp,
                        modifier = Modifier.padding(18.dp),
                    )
                }

                Text(
                    "Developed by Parameshwaran\n© 2026 Parameshwaran. All rights reserved.",
                    fontSize = 13.sp, color = CC.Muted, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 15.sp, color = CC.Muted, modifier = Modifier.width(96.dp))
        Text(value, fontSize = 16.sp, color = CC.Navy, fontWeight = FontWeight.Bold)
    }
}
