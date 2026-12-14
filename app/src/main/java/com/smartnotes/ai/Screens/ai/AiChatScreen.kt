package com.smartnotes.ai.Screens.ai

import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.smartnotes.ai.R
import com.smartnotes.ai.Screens.common.BottomNavigationBar
import com.smartnotes.ai.ui.theme.Lufga

private val DarkText = Color(0xFF171717)

@Composable
fun AiChatScreen(
    onStartChatClick: () -> Unit = {},
    onBottomNavItemSelected: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val prefs = remember { context.getSharedPreferences("ai_chat_prefs", Context.MODE_PRIVATE) }

    var showRewardAdDialog by remember { mutableStateOf(false) }
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }

    // Preload Rewarded Ad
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
                val currentRemaining = if (prefs.contains("remaining_chat_seconds")) prefs.getInt("remaining_chat_seconds", 60) else 60
                val updatedRemaining = currentRemaining + 300
                prefs.edit().putInt("remaining_chat_seconds", updatedRemaining).apply()
                val totalMins = updatedRemaining / 60
                Toast.makeText(context, "+5 Minutes added! Total chat time: ${totalMins}m", Toast.LENGTH_SHORT).show()

                // Preload next rewarded ad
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TOP BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, bottom = 12.dp)
                    .height(55.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.width(40.dp))

                Text(
                    text = "Ai Chat",
                    fontFamily = Lufga,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.width(40.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // REWARD AD CARD (Adds +5 mins free chatting time)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFF3EDFF))
                    .clickable { showRewardAdDialog = true }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6200EE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Watch Ad",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Get +5 Mins Free Chatting",
                                fontFamily = Lufga,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Text(
                                text = "Watch a short ad to add 5 mins",
                                fontFamily = Lufga,
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF6200EE))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "+5 Mins",
                            fontFamily = Lufga,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CENTRAL GLOWING GRADIENT ORB
            Box(
                modifier = Modifier
                    .size(320.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = CircleShape,
                            spotColor = Color(0xFFC084FC).copy(alpha = 0.35f)
                        )
                        .clip(CircleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0xFF60A5FF),
                                    0.33f to Color(0xFF7AFBFF),
                                    0.59f to Color(0xFFA9C6FF),
                                    1.0f to Color(0xFFE8A2FF)
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // WELCOME TEXT
            Text(
                text = buildAnnotatedString {
                    append("Welcome to ")
                    withStyle(
                        style = SpanStyle(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFD970DE),
                                    Color(0xFF9B86FD)
                                )
                            ),
                            fontWeight = FontWeight.Medium
                        )
                    ) {
                        append("AI Chat")
                    }
                },
                fontFamily = Lufga,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Welcome to AI chat smart, fast, and friendly\nConversations anytime",
                fontFamily = Lufga,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF808080),
                textAlign = TextAlign.Center,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // START CHAT BUTTON
            Button(
                onClick = onStartChatClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black
                )
            ) {
                Text(
                    text = "Start Chat",
                    color = Color.White,
                    fontFamily = Lufga,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(130.dp))
        }

        // REWARDED AD CONFIRMATION DIALOG
        if (showRewardAdDialog) {
            AlertDialog(
                onDismissRequest = { showRewardAdDialog = false },
                title = {
                    Text(
                        text = "Get +5 Minutes AI Chatting",
                        fontFamily = Lufga,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkText
                    )
                },
                text = {
                    Text(
                        text = "Watch a short video ad to add 5 more minutes of free AI chatting time to your timer!",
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
                            onClick = { showRewardAdDialog = false },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray)
                        ) {
                            Text("Cancel", fontFamily = Lufga, color = Color.Gray, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                showRewardAdDialog = false
                                showRewardedAdAction()
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
                        ) {
                            Text("Watch Ad (+5M)", fontFamily = Lufga, color = Color.White, fontSize = 13.sp)
                        }
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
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
                selectedIndex = 2,
                onItemSelected = { index ->
                    onBottomNavItemSelected(index)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AiChatScreenPreview() {
    AiChatScreen()
}
