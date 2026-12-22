package com.aliyarvadin.esmayihafizet

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun QuranReaderScreen(back: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111714))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            "‹  ANA SAYFA",
            color = Color(0xFFC5A46D),
            modifier = Modifier.clickable { back() }.padding(vertical = 8.dp)
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF202923)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("KUR’AN-I KERİM", color = Color(0xFFC5A46D), fontSize = 11.sp)
                Text("114 sure • Arapça metin ve Türkçe meal", color = Color(0xFFF1EBDD), fontSize = 17.sp)
                Text("Diyanet Kur’an Platformu", color = Color(0xFFB5B4A9), fontSize = 11.sp)
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    loadUrl("https://kuran.diyanet.gov.tr/kuran?mode=kuran-meal")
                }
            }
        )
    }
}
