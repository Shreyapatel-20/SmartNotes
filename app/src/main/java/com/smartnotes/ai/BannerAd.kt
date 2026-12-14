package com.smartnotes.ai

import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import androidx.compose.ui.tooling.preview.Preview
import com.smartnotes.ai.db.UserDatabaseHelper

@Composable
fun BannerAd(
    modifier: Modifier = Modifier.fillMaxWidth(),
    adUnitId: String = "ca-app-pub-3940256099942544/9214589741"
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val isAdsDisabled = if (!isPreview) {
        val dbHelper = UserDatabaseHelper(context)
        val username = dbHelper.getUserName().trim().lowercase()
        if (username.isBlank()) {
            false
        } else {
            val prefs = context.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)
            System.currentTimeMillis() < prefs.getLong("ads_disabled_until_$username", 0L)
        }
    } else false

    if (isAdsDisabled) {
        return
    }

    if (isPreview) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Banner Ad (320x50)", color = Color.DarkGray)
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(50.dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                factory = { ctx ->
                    AdView(ctx).apply {
                        setAdSize(AdSize.BANNER)
                        this.adUnitId = adUnitId
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                        loadAd(AdRequest.Builder().build())
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BannerAdPreview() {
    BannerAd(modifier = Modifier.fillMaxWidth().height(50.dp))
}
