package com.smartnotes.ai

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.smartnotes.ai.db.UserDatabaseHelper
import kotlin.math.roundToInt

/*
 * Native ad layouts, taken from the football app:
 *
 *  1. NativeVideoAd       -> Home top "hero" card (media on the left; icon, "Ad" badge, headline,
 *                            rating/store and a full-width CTA on the right). Use once, at the top
 *                            of the Home screen.
 *  2. NotesNativeVideoAd  -> Compact native row (the fixtures-list ad: 120dp media thumbnail,
 *                            headline, "Ad" badge + rating, body, CTA pill). Use inside lists and
 *                            on every other screen.
 *
 * Both show nothing until an ad has loaded, so there is never an empty box, and both stay
 * hidden while the user's rewarded ad-free period is active.
 *
 * Policy notes (AdMob native): every asset is inside NativeAdView, AdChoices is drawn by the SDK,
 * each card has a clear "Ad" badge, MediaView is at least 120x120dp and video starts muted.
 */

private const val TEST_NATIVE_UNIT = "ca-app-pub-3940256099942544/2247696110"

/** Home top native ad (hero card). */
@Composable
fun NativeVideoAd(
    modifier: Modifier = Modifier,
    adUnitId: String = TEST_NATIVE_UNIT
) {
    val ad = rememberNativeAd(adUnitId) ?: return
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { HomeHeroNativeAdLayout(it) },
        onReset = { },
        update = { view -> if (view.tag !== ad) { view.bind(ad); view.tag = ad } },
    )
}

/** Compact native row used in lists and on other screens (fixtures-list layout). */
@Composable
fun NotesNativeVideoAd(
    modifier: Modifier = Modifier,
    notesAdUnitId: String = TEST_NATIVE_UNIT
) {
    val ad = rememberNativeAd(notesAdUnitId) ?: return
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { CompactNativeAdLayout(it) },
        onReset = { },
        update = { view -> if (view.tag !== ad) { view.bind(ad); view.tag = ad } },
    )
}

/** Same compact row with the football app's outer spacing (16dp sides, 10dp above/below). */
@Composable
fun CompactNativeAdRow(
    modifier: Modifier = Modifier,
    adUnitId: String = TEST_NATIVE_UNIT
) {
    NotesNativeVideoAd(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        notesAdUnitId = adUnitId
    )
}

/** Loads one native ad for the lifetime of the calling composable; null until it is filled. */
@Composable
private fun rememberNativeAd(adUnitId: String): NativeAd? {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    if (isPreview || isAdsDisabled(context)) return null

    var nativeAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(adUnitId) {
        var disposed = false
        val adLoader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { ad ->
                if (disposed) {
                    ad.destroy()
                } else {
                    nativeAd?.destroy()
                    nativeAd = ad
                }
            }
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_ANY)
                    .setVideoOptions(VideoOptions.Builder().setStartMuted(true).build())
                    .build()
            )
            .build()
        adLoader.loadAd(AdRequest.Builder().build())

        onDispose {
            disposed = true
            nativeAd?.destroy()
            nativeAd = null
        }
    }
    return nativeAd
}

/** True while the signed-in user's rewarded ad-free period is running. */
private fun isAdsDisabled(context: Context): Boolean {
    val username = UserDatabaseHelper(context).getUserName().trim().lowercase()
    if (username.isBlank()) return false
    val prefs = context.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE)
    return System.currentTimeMillis() < prefs.getLong("ads_disabled_until_$username", 0L)
}

/* ───────────────────────── Layout 1: Home top hero ───────────────────────── */

private class HomeHeroNativeAdLayout(context: Context) : FrameLayout(context) {
    private val nativeAdView = NativeAdView(context)
    private val mediaView = MediaView(context)
    private val iconView = ImageView(context)
    private val headline = TextView(context)
    private val rating = RatingBar(context, null, android.R.attr.ratingBarStyleSmall)
    private val store = TextView(context)
    private val advertiser = TextView(context)
    private val cta = Button(context)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        nativeAdView.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        addView(nativeAdView)

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, context.dp(176))
            setPadding(context.dp(8), context.dp(8), context.dp(8), context.dp(8))
            background = context.rounded(0xFFF2F4F8.toInt(), 18, null)
        }
        nativeAdView.addView(card)

        mediaView.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.15f)
        mediaView.setImageScaleType(ImageView.ScaleType.CENTER_CROP)
        mediaView.background = context.rounded(0xFF1C2230.toInt(), 12, null)
        mediaView.clipToOutline = true
        card.addView(mediaView)

        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                leftMargin = context.dp(10)
            }
        }
        card.addView(column)

        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        iconView.layoutParams = LinearLayout.LayoutParams(context.dp(40), context.dp(40))
        iconView.scaleType = ImageView.ScaleType.FIT_CENTER
        topRow.addView(iconView)
        val badge = TextView(context).apply {
            text = "Ad"
            textSize = 10f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFF1F4FA8.toInt())
            background = context.rounded(0x263D8BFD, 8, null)
            setPadding(context.dp(7), context.dp(2), context.dp(7), context.dp(2))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { leftMargin = context.dp(8) }
        }
        topRow.addView(badge)
        column.addView(topRow)

        headline.apply {
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFF0F111A.toInt())
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, context.dp(6), context.dp(14), 0)
        }
        column.addView(headline)

        val metaRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, context.dp(4), 0, 0)
        }
        rating.apply {
            numStars = 5
            stepSize = 0.1f
            setIsIndicator(true)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = context.dp(6) }
        }
        metaRow.addView(rating)
        store.apply {
            textSize = 10f
            setTextColor(0xFF5D6779.toInt())
            maxLines = 1
        }
        metaRow.addView(store)
        column.addView(metaRow)

        advertiser.apply {
            textSize = 10f
            setTextColor(0xFF5D6779.toInt())
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        column.addView(advertiser)

        cta.apply {
            textSize = 13f
            isAllCaps = false
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
            background = context.rounded(0xFF1F4FA8.toInt(), 20, null)
            minHeight = 0
            minimumHeight = 0
            setPadding(context.dp(12), context.dp(9), context.dp(12), context.dp(9))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = context.dp(10) }
        }
        column.addView(cta)

        nativeAdView.mediaView = mediaView
        nativeAdView.iconView = iconView
        nativeAdView.headlineView = headline
        nativeAdView.starRatingView = rating
        nativeAdView.storeView = store
        nativeAdView.advertiserView = advertiser
        nativeAdView.callToActionView = cta
    }

    fun bind(ad: NativeAd) {
        headline.text = ad.headline
        iconView.visibility = if (ad.icon != null) View.VISIBLE else View.GONE
        ad.icon?.drawable?.let { iconView.setImageDrawable(it) }
        val stars = ad.starRating
        rating.visibility = if (stars != null && stars > 0) View.VISIBLE else View.GONE
        stars?.let { rating.rating = it.toFloat() }
        store.text = ad.store ?: ""
        store.visibility = if (ad.store.isNullOrBlank()) View.GONE else View.VISIBLE
        advertiser.text = ad.advertiser ?: ""
        advertiser.visibility =
            if (ad.advertiser.isNullOrBlank() || !ad.store.isNullOrBlank()) View.GONE else View.VISIBLE
        cta.text = ad.callToAction ?: "Learn more"
        cta.visibility = if (ad.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE
        mediaView.visibility = if (ad.mediaContent != null) View.VISIBLE else View.GONE
        nativeAdView.setNativeAd(ad)
    }
}

/* ─────────────────────── Layout 2: compact native row ─────────────────────── */

private class CompactNativeAdLayout(context: Context) : FrameLayout(context) {
    private val nativeAdView = NativeAdView(context)
    private val iconFrame: FrameLayout
    private val iconImageView: ImageView
    private val thumbFrame: FrameLayout
    private val mediaView: MediaView
    private val headlineTextView: TextView
    private val ratingBar: RatingBar
    private val bodyTextView: TextView
    private val callToActionButton: Button

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        nativeAdView.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        addView(nativeAdView)

        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            background = context.rounded(0xFF171C25.toInt(), 16, 0xFF2A3242.toInt())
            clipToOutline = true
        }
        nativeAdView.addView(column)

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            minimumHeight = context.dp(74)
            setPadding(context.dp(8), context.dp(8), context.dp(8), context.dp(8))
        }
        column.addView(card)

        // 120x120dp media thumbnail (AdMob's minimum for video) for images and videos alike
        mediaView = MediaView(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            setImageScaleType(ImageView.ScaleType.FIT_CENTER)
        }
        thumbFrame = FrameLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(context.dp(120), context.dp(120)).apply {
                rightMargin = context.dp(4)
            }
            addView(mediaView)
        }
        card.addView(thumbFrame)

        iconFrame = FrameLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(context.dp(60), context.dp(60))
        }
        iconImageView = ImageView(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }
        iconFrame.addView(iconImageView)
        card.addView(iconFrame)

        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                leftMargin = context.dp(8)
                rightMargin = context.dp(8)
            }
        }
        card.addView(textColumn)

        headlineTextView = TextView(context).apply {
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(typeface, Typeface.BOLD)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        textColumn.addView(headlineTextView)

        val ratingRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        textColumn.addView(ratingRow)

        val badge = TextView(context).apply {
            text = "Ad"
            textSize = 8f
            setTextColor(0xFFF5B83D.toInt())
            setTypeface(typeface, Typeface.BOLD)
            background = context.rounded(0x29F5B83D, 6, null)
            setPadding(context.dp(3), context.dp(1), context.dp(3), context.dp(1))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = context.dp(4) }
        }
        ratingRow.addView(badge)

        ratingBar = RatingBar(context, null, android.R.attr.ratingBarStyleSmall).apply {
            numStars = 5
            stepSize = 0.5f
            setIsIndicator(true)
        }
        ratingRow.addView(ratingBar)

        bodyTextView = TextView(context).apply {
            textSize = 11f
            setTextColor(0xFF8B949E.toInt())
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        textColumn.addView(bodyTextView)

        callToActionButton = Button(context).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, context.dp(32))
            textSize = 11f
            setTextColor(0xFFFFFFFF.toInt())
            background = context.rounded(0xFF3D8BFD.toInt(), 18, null)
            minimumWidth = 0
            minWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(context.dp(10), 0, context.dp(10), 0)
        }
        card.addView(callToActionButton)

        nativeAdView.headlineView = headlineTextView
        nativeAdView.bodyView = bodyTextView
        nativeAdView.callToActionView = callToActionButton
        nativeAdView.iconView = iconImageView
        nativeAdView.mediaView = mediaView
        nativeAdView.starRatingView = ratingBar
    }

    fun bind(ad: NativeAd) {
        headlineTextView.text = ad.headline
        bodyTextView.text = ad.body
        bodyTextView.visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
        callToActionButton.text = ad.callToAction
        callToActionButton.visibility = if (ad.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE

        val media = ad.mediaContent
        val hasMedia = media != null && (media.hasVideoContent() || media.mainImage != null)
        thumbFrame.visibility = if (hasMedia) View.VISIBLE else View.GONE
        if (hasMedia) mediaView.mediaContent = media

        // With a media thumbnail the icon is skipped so the row stays short and clean
        val showIcon = ad.icon != null && !hasMedia
        iconFrame.visibility = if (showIcon) View.VISIBLE else View.GONE
        if (showIcon) iconImageView.setImageDrawable(ad.icon?.drawable)

        val stars = ad.starRating
        ratingBar.visibility = if (stars != null && stars > 0) View.VISIBLE else View.GONE
        stars?.let { ratingBar.rating = it.toFloat() }

        nativeAdView.setNativeAd(ad)
    }
}

/* ───────────────────────────────── helpers ───────────────────────────────── */

private fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).roundToInt()

private fun Context.rounded(fill: Int, radiusDp: Int, stroke: Int?): GradientDrawable =
    GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = radiusDp * resources.displayMetrics.density
        setColor(fill)
        if (stroke != null) setStroke(dp(1), stroke)
    }
