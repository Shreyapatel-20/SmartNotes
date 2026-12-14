package com.smartnotes.ai.Screens.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.smartnotes.ai.R
import com.smartnotes.ai.Screens.common.BottomNavigationBar
import com.smartnotes.ai.db.UserDatabaseHelper
import com.smartnotes.ai.ui.theme.Lufga
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DarkText = Color(0xFF242529)

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onMenuItemClick: (String) -> Unit = {},
    onBottomNavItemSelected: (Int) -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val dbHelper = remember { if (isPreview) null else UserDatabaseHelper(context) }
    val username = if (isPreview) "preview" else dbHelper?.getUserName()?.trim()?.lowercase() ?: "default"
    val prefs = remember { context.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE) }
    var disabledUntil by remember(username) { mutableLongStateOf(prefs.getLong("ads_disabled_until_$username", 0L)) }

    val currentTime = System.currentTimeMillis()
    val isAdsRemoved = currentTime < disabledUntil
    val remainingMillis = disabledUntil - currentTime
    val remainingHours = if (remainingMillis > 0L) (remainingMillis / (1000 * 60 * 60)).coerceAtLeast(1L) else 0L

    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var showRemoveAdsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            RewardedAd.load(
                context,
                "ca-app-pub-3940256099942544/5224354917",
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                    }
                }
            )
        }
    }

    val showRewardedAdAction = {
        val activity = context as? Activity
        val ad = rewardedAd
        if (ad != null && activity != null) {
            ad.show(activity) { _ ->
                val twelveHoursInMillis = 12 * 60 * 60 * 1000L
                val newDisabledUntil = System.currentTimeMillis() + twelveHoursInMillis
                prefs.edit()
                    .putLong("ads_disabled_until_$username", newDisabledUntil)
                    .putLong("last_popup_time_$username", System.currentTimeMillis())
                    .apply()
                disabledUntil = newDisabledUntil
                Toast.makeText(context, "Congratulations! Ads removed for the next 12 hours.", Toast.LENGTH_SHORT).show()

                RewardedAd.load(
                    context,
                    "ca-app-pub-3940256099942544/5224354917",
                    AdRequest.Builder().build(),
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(loadedAd: RewardedAd) {
                            rewardedAd = loadedAd
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            rewardedAd = null
                        }
                    }
                )
            }
        } else {
            Toast.makeText(context, "Loading ad, please try again in a moment.", Toast.LENGTH_SHORT).show()
            RewardedAd.load(
                context,
                "ca-app-pub-3940256099942544/5224354917",
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(loadedAd: RewardedAd) {
                        rewardedAd = loadedAd
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                    }
                }
            )
        }
    }

    val handleRemoveAdsClick = {
        val lastPopupTime = prefs.getLong("last_popup_time_$username", 0L)
        val twentyFourHoursInMillis = 24 * 60 * 60 * 1000L
        val is24hPassed = (System.currentTimeMillis() - lastPopupTime) >= twentyFourHoursInMillis

        if (is24hPassed) {
            showRemoveAdsDialog = true
        } else {
            showRewardedAdAction()
        }
    }

    var savedUserName by remember {
        mutableStateOf(
            if (isPreview) "" else dbHelper?.getUserName() ?: ""
        )
    }
    val displayName = savedUserName.ifBlank { "Mikal jordan" }

    var profileImageUri by remember {
        mutableStateOf(
            if (isPreview) "" else dbHelper?.getUserProfileImage() ?: ""
        )
    }

    var showRateDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // BACKGROUND IMAGE
        Image(
            painter = painterResource(R.drawable.home),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {

            // TOP BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 58.dp, bottom = 12.dp)
                    .height(22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkText,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Profile",
                    fontFamily = Lufga,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.width(36.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // AVATAR WITH EDIT BADGE
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier.size(110.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileImageUri.isNotBlank()) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    ImageView(ctx).apply {
                                        scaleType = ImageView.ScaleType.CENTER_CROP
                                        try {
                                            setImageURI(Uri.parse(profileImageUri))
                                        } catch (_: Exception) {
                                            setImageResource(R.drawable.profile)
                                        }
                                    }
                                },
                                update = { view ->
                                    try {
                                        view.setImageURI(Uri.parse(profileImageUri))
                                    } catch (_: Exception) {
                                        view.setImageResource(R.drawable.profile)
                                    }
                                }
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.profile),
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { onEditProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.edit_thin),
                            contentDescription = "Edit Profile",
                            tint = DarkText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // USER NAME
                Text(
                    text = displayName,
                    fontFamily = Lufga,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.height(30.dp))

                // MENU OPTIONS CARD (Original UI with Settings row included)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .blur(276.2.dp)
                            .background(Color.White.copy(alpha = 0.09f))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(1.dp, Color.White, RoundedCornerShape(26.dp))
                            .padding(vertical = 6.dp)
                    ) {
                        // 1. Like us, Rate us
                        ProfileMenuItemVector(
                            icon = painterResource(R.drawable.star_line),
                            title = "Like us, Rate us",
                            onClick = {
                                showRateDialog = true
                                onMenuItemClick("Rate")
                            }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.6f), thickness = 0.8.dp)

                        // 2. Notification
                        ProfileMenuItemPainter(
                            icon = painterResource(R.drawable.notification_line),
                            title = "Notification",
                            onClick = {
                                onMenuItemClick("Notification")
                            }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.6f), thickness = 0.8.dp)

                        // 3. Share App
                        ProfileMenuItemVector(
                            icon = painterResource(R.drawable.share),
                            title = "Share App",
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Hey! Check out SmartNotes AI - the all-in-one AI note-taking and meeting assistant app: https://play.google.com/store/apps/details?id=${context.packageName}"
                                    )
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share SmartNotes AI via")
                                context.startActivity(shareIntent)
                                onMenuItemClick("Share")
                            }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.6f), thickness = 0.8.dp)

                        // 4. Privacy Policy
                        ProfileMenuItemVector(
                            icon = painterResource(R.drawable.privacy_tip_outline),
                            title = "Privacy Policy",
                            onClick = {
                                onMenuItemClick("Privacy")
                            }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.6f), thickness = 0.8.dp)




                        // 6. Logout
                        ProfileMenuItemVector(
                            icon = painterResource(R.drawable.logout),
                            title = "Logout",
                            onClick = {
                                showLogoutDialog = true
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // REMOVE ADS FOR 12H CARD (Placed below Logout / Menu options card)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .blur(200.dp)
                            .background(Color.White.copy(alpha = 0.15f))
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.4f))
                            .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE5E1FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = "Remove Ads",
                                    tint = Color(0xFF6200EE),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Remove Ads for 12h",
                                    fontFamily = Lufga,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isAdsRemoved) "Active: Ads disabled (~${remainingHours}h remaining)" else "Watch a rewarded ad to disable all ads for 12 hours",
                                    fontFamily = Lufga,
                                    fontSize = 13.sp,
                                    color = Color(0xFF666666)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { handleRemoveAdsClick() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAdsRemoved) Color(0xFF2E7D32) else Color(0xFF6200EE)
                            )
                        ) {
                            Icon(
                                imageVector = if (isAdsRemoved) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAdsRemoved) "Ads Removed (${remainingHours}h Left)" else "Watch Ad to Remove Ads (12h)",
                                fontFamily = Lufga,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        // RATE US DIALOG
        if (showRateDialog) {
            RateUsDialog(
                onDismiss = { showRateDialog = false },
                onSubmit = { rating, feedback ->
                    val timestamp = SimpleDateFormat("dd/MM/yy • hh:mm a", Locale.getDefault()).format(Date())
                    val id = dbHelper?.insertAppRating(
                        rating = rating,
                        feedback = feedback,
                        timestamp = timestamp
                    ) ?: -1L
                    if (id > 0) {
                        Toast.makeText(context, "Thank you for rating $rating/5 stars!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Rating submitted: $rating/5 stars", Toast.LENGTH_SHORT).show()
                    }
                    showRateDialog = false
                }
            )
        }

        // 24-HOUR POPUP CONFIRMATION DIALOG FOR REMOVE ADS
        if (showRemoveAdsDialog) {
            AlertDialog(
                onDismissRequest = { showRemoveAdsDialog = false },
                title = {
                    Text(
                        text = "Remove Ads for 12 Hours",
                        fontFamily = Lufga,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkText
                    )
                },
                text = {
                    Text(
                        text = "Watch a short video ad to enjoy a 12-hour ad-free experience across all features!",
                        fontFamily = Lufga,
                        fontSize = 14.sp,
                        color = Color(0xFF555555)
                    )
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showRemoveAdsDialog = false },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray)
                        ) {
                            Text("Cancel", fontFamily = Lufga, color = Color.Gray, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                showRemoveAdsDialog = false
                                showRewardedAdAction()
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
                        ) {
                            Text("Watch Ad (12h)", fontFamily = Lufga, color = Color.White, fontSize = 13.sp)
                        }
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }

        // LOGOUT CONFIRMATION DIALOG
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = {
                    Text(
                        text = "Logout",
                        fontFamily = Lufga,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to log out?",
                        fontFamily = Lufga
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                            dbHelper?.saveUserName("")
                            dbHelper?.saveUserProfileImage("")
                            onLogoutClick()
                        }
                    ) {
                        Text(
                            text = "Logout",
                            color = Color(0xFFE53935),
                            fontFamily = Lufga,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text(
                            text = "Cancel",
                            fontFamily = Lufga
                        )
                    }
                }
            )
        }

        // BOTTOM NAVIGATION BAR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            BottomNavigationBar(
                selectedIndex = 3,
                onItemSelected = { index ->
                    onBottomNavItemSelected(index)
                }
            )
        }
    }
}

@Composable
fun ProfileMenuItemVector(
    icon: Painter,
    title: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = title,
            tint = DarkText,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontFamily = Lufga,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = DarkText,
            modifier = Modifier.weight(1f)
        )

    }
}

@Composable
fun ProfileMenuItemPainter(
    icon: Painter,
    title: String,
    onClick: () -> Unit = {}
) {
    ProfileMenuItemVector(icon = icon, title = title, onClick = onClick)
}

@Composable
fun RateUsDialog(
    onDismiss: () -> Unit = {},
    onSubmit: (Int, String) -> Unit = { _, _ -> }
) {
    var rating by remember { mutableIntStateOf(5) }
    var feedback by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Rate Us",
                fontFamily = Lufga,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i }) {
                            Icon(
                                imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$i Star",
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    placeholder = { Text("Write your feedback...", fontFamily = Lufga) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(rating, feedback) }) {
                Text(
                    text = "Submit",
                    color = Color(0xFF6200EE),
                    fontFamily = Lufga,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    fontFamily = Lufga
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen()
}
