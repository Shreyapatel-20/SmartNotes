package com.smartnotes.ai.Screens.ai

import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.smartnotes.ai.BuildConfig
import com.smartnotes.ai.R
import com.smartnotes.ai.ui.theme.Lufga
import com.smartnotes.ai.viewmodel.AiChatViewModel
import com.smartnotes.ai.viewmodel.ChatMessageItem
import java.util.Locale

private val DarkText = Color(0xFF171717)

private fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}

@Composable
fun ChattingScreen(
    onBackClick: () -> Unit = {},
    viewModel: AiChatViewModel = remember { AiChatViewModel(BuildConfig.GEMINI_API_KEY) }
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    val prefs = remember { context.getSharedPreferences("ai_chat_prefs", Context.MODE_PRIVATE) }
    val initialTime = remember {
        if (isPreview) 60
        else if (prefs.contains("remaining_chat_seconds")) prefs.getInt("remaining_chat_seconds", 60)
        else 60
    }

    var messageText by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    var remainingTimeSeconds by remember { mutableIntStateOf(initialTime) }
    var isTimerRunning by remember { mutableStateOf(true) }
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

    // Countdown Timer Loop
    LaunchedEffect(isTimerRunning, remainingTimeSeconds) {
        if (isTimerRunning && remainingTimeSeconds > 0) {
            kotlinx.coroutines.delay(1000L)
            remainingTimeSeconds -= 1
            if (!isPreview) {
                prefs.edit().putInt("remaining_chat_seconds", remainingTimeSeconds).apply()
            }
            if (remainingTimeSeconds == 0) {
                isTimerRunning = false
                showRewardAdDialog = true
            }
        }
    }

    // Auto-scroll to bottom
    LaunchedEffect(uiState.messages.size, uiState.isLoading) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    val showRewardedAdAction = {
        val activity = context as? Activity
        val ad = rewardedAd
        if (ad != null && activity != null) {
            ad.show(activity) { _ ->
                val newTime = remainingTimeSeconds + 300
                remainingTimeSeconds = newTime
                if (!isPreview) {
                    prefs.edit().putInt("remaining_chat_seconds", newTime).apply()
                }
                isTimerRunning = true
                showRewardAdDialog = false
                Toast.makeText(context, "+5 Minutes free chatting added!", Toast.LENGTH_SHORT).show()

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

    val onSendClick = {
        if (remainingTimeSeconds == 0) {
            showRewardAdDialog = true
        } else {
            val prompt = messageText.trim()
            if (prompt.isNotBlank() && !uiState.isLoading) {
                viewModel.sendMessage(prompt)
                messageText = ""
            }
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
                .padding(horizontal = 16.dp)
        ) {
            // TOP BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, bottom = 16.dp)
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
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkText,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Ai Chat",
                    fontFamily = Lufga,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )

                // TIMER BADGE IN TOP BAR
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (remainingTimeSeconds > 0) Color(0xFFE5E1FE) else Color(0xFFFFEBEE))
                        .clickable {
                            if (remainingTimeSeconds == 0) {
                                showRewardAdDialog = true
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = if (remainingTimeSeconds > 0) Color(0xFF6200EE) else Color(0xFFD32F2F),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatTime(remainingTimeSeconds),
                            fontFamily = Lufga,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingTimeSeconds > 0) Color(0xFF6200EE) else Color(0xFFD32F2F)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // CHAT MESSAGES LIST
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(items = uiState.messages, key = { it.id }) { msg ->
                    ChatMessageBubble(msg = msg)
                }

                // TYPING / LOADING INDICATOR
                if (uiState.isLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 24.dp,
                                            topEnd = 24.dp,
                                            bottomStart = 4.dp,
                                            bottomEnd = 24.dp
                                        )
                                    )
                                    .background(Color.White)
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color(0xFF0084FF),
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "Gemini is typing...",
                                        fontFamily = Lufga,
                                        fontSize = 14.sp,
                                        color = Color(0xFF808080)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // BOTTOM CHAT INPUT BAR
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.url),
                        contentDescription = "Attach",
                        tint = Color(0xFF808080),
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { }
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    BasicTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(
                            fontFamily = Lufga,
                            fontSize = 16.sp,
                            color = DarkText
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = { onSendClick() }
                        ),
                        decorationBox = { innerTextField ->
                            if (messageText.isEmpty()) {
                                Text(
                                    text = "Ask anything..",
                                    fontFamily = Lufga,
                                    fontSize = 16.sp,
                                    color = Color(0xFF999999)
                                )
                            }
                            innerTextField()
                        }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (uiState.isLoading || remainingTimeSeconds == 0) Color(0xFFA0C3FF) else Color(0xFF0084FF))
                            .clickable { onSendClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // REWARDED AD DIALOG WHEN TIMER RUNS OUT
        if (showRewardAdDialog) {
            AlertDialog(
                onDismissRequest = { showRewardAdDialog = false },
                title = {
                    Text(
                        text = "Free Time Expired",
                        fontFamily = Lufga,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkText
                    )
                },
                text = {
                    Text(
                        text = "Your free chatting time has ended. Watch a short video ad to get 5 more minutes of AI chatting for free!",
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
    }
}

@Composable
fun ChatMessageBubble(msg: ChatMessageItem) {
    val isUser = msg.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 24.dp,
                        topEnd = 24.dp,
                        bottomStart = if (isUser) 24.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 24.dp
                    )
                )
                .background(if (isUser) Color(0xFF0084FF) else Color.White)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = msg.text,
                fontFamily = Lufga,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = if (isUser) Color.White else DarkText,
                lineHeight = 22.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChattingScreenPreview() {
    ChattingScreen()
}
