package com.smartnotes.ai

import android.content.Context
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.smartnotes.ai.R
import com.smartnotes.ai.db.UserDatabaseHelper

@Composable
fun NativeVideoAd(
    modifier: Modifier = Modifier,
    adUnitId: String = "ca-app-pub-3940256099942544/2247696110"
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

    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(Unit) {
        if (!isPreview) {
            val adLoader = AdLoader.Builder(context, adUnitId)
                .forNativeAd { ad ->
                    nativeAd?.destroy()
                    nativeAd = ad
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                    }
                })
                .build()

            adLoader.loadAd(AdRequest.Builder().build())
        }

        onDispose {
            nativeAd?.destroy()
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        factory = { ctx ->
            val inflater = LayoutInflater.from(ctx)
            val adView = inflater.inflate(R.layout.ad_layout, null) as NativeAdView
            adView
        },
        update = { adView ->
            val currentAd = nativeAd
            if (currentAd != null) {
                populateNativeAdView(currentAd, adView)
            }
        }
    )
}

@Composable
fun NotesNativeVideoAd(
    modifier: Modifier = Modifier,
    notesAdUnitId: String = "ca-app-pub-3940256099942544/2247696110"
) {
    NativeVideoAd(
        modifier = modifier,
        adUnitId = notesAdUnitId
    )
}

private fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    adView.headlineView = adView.findViewById(R.id.ad_headline)
    adView.bodyView = adView.findViewById(R.id.ad_body)
    adView.callToActionView = adView.findViewById(R.id.ad_cta)
    adView.iconView = adView.findViewById(R.id.ad_icon)
    adView.mediaView = adView.findViewById(R.id.ad_media)

    (adView.headlineView as? TextView)?.text = nativeAd.headline
    if (nativeAd.body == null) {
        adView.bodyView?.visibility = android.view.View.GONE
    } else {
        adView.bodyView?.visibility = android.view.View.VISIBLE
        (adView.bodyView as? TextView)?.text = nativeAd.body
    }

    if (nativeAd.callToAction == null) {
        adView.callToActionView?.visibility = android.view.View.GONE
    } else {
        adView.callToActionView?.visibility = android.view.View.VISIBLE
        (adView.callToActionView as? Button)?.text = nativeAd.callToAction
    }

    if (nativeAd.icon == null) {
        adView.iconView?.visibility = android.view.View.GONE
    } else {
        adView.iconView?.visibility = android.view.View.VISIBLE
        (adView.iconView as? ImageView)?.setImageDrawable(nativeAd.icon?.drawable)
    }

    adView.setNativeAd(nativeAd)
}
