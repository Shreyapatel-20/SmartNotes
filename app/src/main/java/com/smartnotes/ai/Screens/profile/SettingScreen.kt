package com.smartnotes.ai.Screens.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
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
import com.smartnotes.ai.NotesNativeVideoAd
import com.smartnotes.ai.R
import com.smartnotes.ai.db.UserDatabaseHelper
import com.smartnotes.ai.ui.theme.Lufga

private val DarkText = Color(0xFF242529)

@Composable
fun SettingScreen(
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val prefs = remember { context.getSharedPreferences("ad_prefs", Context.MODE_PRIVATE) }
    var disabledUntil by remember { mutableLongStateOf(prefs.getLong("ads_disabled_until", 0L)) }

    val currentTime = System.currentTimeMillis()
    val isAdsRemoved = currentTime < disabledUntil
    val remainingMillis = disabledUntil - currentTime
    val remainingHours = if (remainingMillis > 0L) (remainingMillis / (1000 * 60 * 60)).coerceAtLeast(1L) else 0L

    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var showConfirmationDialog by remember { mutableStateOf(false) }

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
                    .putLong("ads_disabled_until", newDisabledUntil)
                    .putLong("last_popup_time", System.currentTimeMillis())
                    .apply()
                disabledUntil = newDisabledUntil
                Toast.makeText(context, "Congratulations! Ads removed for the next 12 hours.", Toast.LENGTH_SHORT).show()

                // Reload rewarded ad for next time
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
        val lastPopupTime = prefs.getLong("last_popup_time", 0L)
        val twentyFourHoursInMillis = 24 * 60 * 60 * 1000L
        val is24hPassed = (System.currentTimeMillis() - lastPopupTime) >= twentyFourHoursInMillis

        if (is24hPassed) {
            showConfirmationDialog = true
        } else {
            showRewardedAdAction()
        }
    }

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
                .fillMaxWidth()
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
                    text = "Settings",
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
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // REMOVE ADS FOR 12H CARD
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
                            onClick = {
                                handleRemoveAdsClick()
                            },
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

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // 24-HOUR POPUP CONFIRMATION DIALOG
        if (showConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmationDialog = false },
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
                    Button(
                        onClick = {
                            showConfirmationDialog = false
                            showRewardedAdAction()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
                    ) {
                        Text("Watch Ad", fontFamily = Lufga, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmationDialog = false }) {
                        Text("Cancel", fontFamily = Lufga, color = Color.Gray)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit = {},
    onSaveSuccess: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val dbHelper = remember { if (isPreview) null else UserDatabaseHelper(context) }

    var nameText by remember {
        mutableStateOf(
            if (isPreview) "Mikal jordan" else dbHelper?.getUserName() ?: ""
        )
    }

    var profileImageUri by remember {
        mutableStateOf(
            if (isPreview) "" else dbHelper?.getUserProfileImage() ?: ""
        )
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    selectedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            profileImageUri = selectedUri.toString()
            errorMessage = null
        }
    }

    val saveProfile = {
        val trimmedName = nameText.trim()
        if (trimmedName.isBlank()) {
            errorMessage = "Please enter a profile name."
        } else {
            dbHelper?.saveUserName(trimmedName)
            if (profileImageUri.isNotBlank()) {
                dbHelper?.saveUserProfileImage(profileImageUri)
            }
            Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
            onSaveSuccess()
            onBackClick()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.home),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, bottom = 12.dp)
                    .height(42.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.Transparent)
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
                    text = "Edit Profile",
                    fontFamily = Lufga,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.width(36.dp))
            }

            Spacer(modifier = Modifier.height(30.dp))

            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier
                    .size(110.dp)
                    .clickable { imagePickerLauncher.launch(arrayOf("image/*")) }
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
                                android.widget.ImageView(ctx).apply {
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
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
                        .clickable { imagePickerLauncher.launch(arrayOf("image/*")) },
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

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "Profile Name",
                fontFamily = Lufga,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = Lufga,
                        fontSize = 16.sp,
                        color = DarkText
                    ),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        if (nameText.isEmpty()) {
                            Text(
                                text = "Enter your name",
                                fontFamily = Lufga,
                                fontSize = 15.sp,
                                color = Color(0xFF808080)
                            )
                        }
                        innerTextField()
                    }
                )
            }

            errorMessage?.let { err ->
                Text(
                    text = err,
                    color = Color(0xFFE53935),
                    fontFamily = Lufga,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            NotesNativeVideoAd(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                notesAdUnitId = "ca-app-pub-3940256099942544/2247696110"
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { saveProfile() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black
                )
            ) {
                Text(
                    text = "Save Changes",
                    color = Color.White,
                    fontFamily = Lufga,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingScreenPreview() {
    SettingScreen()
}
