package com.smartnotes.ai.utils

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.smartnotes.ai.db.UserDatabaseHelper

class InterstitialAdManager(context: Context) {
    init {
        val appContext = context.applicationContext
        if (interstitialAd == null && !isLoading) {
            loadAd(appContext)
        }
    }

    fun onNoteSaved() {
        savedNotesCount++
    }

    private fun isAdsDisabled(context: Context): Boolean {
        val dbHelper = UserDatabaseHelper(context)
        val username = dbHelper.getUserName().trim().lowercase()
        if (username.isBlank()) return false
        val prefs = context.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)
        val disabledUntil = prefs.getLong("ads_disabled_until_$username", 0L)
        return System.currentTimeMillis() < disabledUntil
    }

    fun onNewNoteClick(activity: Activity, onNavigate: () -> Unit) {
        if (isAdsDisabled(activity)) {
            onNavigate()
            return
        }
        if (savedNotesCount > 0 && savedNotesCount % 3 == 0) {
            val ad = interstitialAd
            if (ad != null) {
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        interstitialAd = null
                        loadAd(activity.applicationContext)
                        onNavigate()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        interstitialAd = null
                        loadAd(activity.applicationContext)
                        onNavigate()
                    }
                }
                ad.show(activity)
            } else {
                loadAd(activity.applicationContext)
                onNavigate()
            }
        } else {
            onNavigate()
        }
    }

    companion object {
        private var interstitialAd: InterstitialAd? = null
        private var savedNotesCount = 0
        private var isLoading = false
        private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

        fun loadAd(context: Context) {
            if (isLoading || interstitialAd != null) return
            isLoading = true
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                context,
                AD_UNIT_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoading = false
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        interstitialAd = null
                        isLoading = false
                    }
                }
            )
        }
    }
}
