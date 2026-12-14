package com.smartnotes.ai.utils

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd

object AppOpenAdManager {
    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false
    private var isShowingAd = false
    private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/3419835254"

    fun loadAd(context: Context, onLoaded: (() -> Unit)? = null) {
        if (isLoadingAd || isAdAvailable()) {
            onLoaded?.invoke()
            return
        }
        isLoadingAd = true
        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            context,
            AD_UNIT_ID,
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    isLoadingAd = false
                    onLoaded?.invoke()
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingAd = false
                    appOpenAd = null
                }
            }
        )
    }

    fun isAdAvailable(): Boolean {
        return appOpenAd != null
    }

    fun showAdIfAvailable(activity: Activity, onAdDismissed: () -> Unit = {}) {
        if (isShowingAd) {
            onAdDismissed()
            return
        }
        if (!isAdAvailable()) {
            onAdDismissed()
            loadAd(activity) {
                showLoadedAd(activity, onAdDismissed)
            }
            return
        }
        showLoadedAd(activity, onAdDismissed)
    }

    private fun showLoadedAd(activity: Activity, onAdDismissed: () -> Unit) {
        val ad = appOpenAd
        if (ad == null) {
            onAdDismissed()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingAd = false
                onAdDismissed()
                loadAd(activity)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                isShowingAd = false
                onAdDismissed()
                loadAd(activity)
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
            }
        }
        isShowingAd = true
        ad.show(activity)
    }
}
