package com.smartnotes.ai.Screens.profile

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartnotes.ai.BannerAd
import com.smartnotes.ai.R
import com.smartnotes.ai.Screens.common.BottomNavigationBar
import com.smartnotes.ai.ui.theme.Lufga

private val DarkText = Color(0xFF242529)

@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit = {},
    onBottomNavItemSelected: (Int) -> Unit = {}
) {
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
        BannerAd()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))



            // TOP BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(42.dp),
                verticalAlignment = Alignment.CenterVertically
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
                    text = "Privacy Policy",
                    fontFamily = Lufga,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.width(36.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // PRIVACY CONTENT CARD
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(276.2.dp)
                        .background(Color.White.copy(alpha = 0.09f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()

                        .border(1.dp, Color.White, RoundedCornerShape(28.dp))
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Icon
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F1FF))
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.privacy_tip_outline),
                            contentDescription = "Privacy Policy",
                            tint = Color(0xFF007AFF),
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "SmartNotes AI Privacy Policy",
                        fontFamily = Lufga,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Last updated: November 2026",
                        fontFamily = Lufga,
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    PrivacySection(
                        title = "1. Information We Collect",
                        content = "SmartNotes AI collects notes, meeting schedules, audio files, and documents that you explicitly create or upload within the application. User profile details like your name and profile photo are stored locally on your device."
                    )

                    PrivacySection(
                        title = "2. How Your Data Is Stored",
                        content = "Your privacy is our utmost priority. All personal notes, documents, and meeting records are stored securely in local SQLite database on your device. We do not sell, rent, or lease your personal information to any third parties."
                    )

                    PrivacySection(
                        title = "3. AI Features & Processing",
                        content = "When utilizing AI Chat and smart summarization features, only the specific prompts and message contents you send are securely transmitted to the Gemini API for generating intelligent responses."
                    )

                    PrivacySection(
                        title = "4. Device Permissions",
                        content = "The app may request access to storage, microphone, or camera only when you use corresponding features (e.g., uploading recordings, scanning documents, or attaching images to notes)."
                    )

                    PrivacySection(
                        title = "5. Security & Protection",
                        content = "We use industry-standard security measures to safeguard your stored data against unauthorized access, alteration, or disclosure."
                    )

                    PrivacySection(
                        title = "6. Contact & Support",
                        content = "If you have questions regarding this Privacy Policy or need support, please contact us at support@smartnotesai.com."
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(90.dp))
        }

        // BOTTOM NAVIGATION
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
                onItemSelected = onBottomNavItemSelected
            )
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    content: String
) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(
            text = title,
            fontFamily = Lufga,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            fontFamily = Lufga,
            fontSize = 13.sp,
            color = Color(0xFF616161),
            lineHeight = 19.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PrivacyPolicyScreenPreview() {
    PrivacyPolicyScreen()
}
