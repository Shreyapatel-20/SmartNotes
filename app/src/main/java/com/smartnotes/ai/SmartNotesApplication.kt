package com.smartnotes.ai

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.smartnotes.ai.utils.AppOpenAdManager

class SmartNotesApplication : Application(), Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {
    private var currentActivity: Activity? = null

    override fun onCreate() {
        super<Application>.onCreate()
        registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        AppOpenAdManager.loadAd(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        val prefs = getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)
        val returnCount = prefs.getInt("app_return_count", 0) + 1
        prefs.edit().putInt("app_return_count", returnCount).apply()

        val activity = currentActivity
        if (returnCount % 3 == 0 && activity != null) {
            AppOpenAdManager.showAdIfAvailable(activity)
        } else {
            AppOpenAdManager.loadAd(this)
        }
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityPaused(activity: Activity) {
        if (currentActivity == activity) {
            currentActivity = null
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        currentActivity = activity
    }

    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
