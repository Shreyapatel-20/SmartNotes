package com.smartnotes.ai.Screens.profile

import android.content.Intent
import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.smartnotes.ai.R
import com.smartnotes.ai.Screens.common.BottomNavigationBar
import com.smartnotes.ai.db.ScheduledMeetingModel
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
    onBottomNavItemSelected: (Int) -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val dbHelper = remember { if (isPreview) null else UserDatabaseHelper(context) }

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
            dbHelper?.saveUserProfileImage(selectedUri.toString())
            Toast.makeText(context, "Profile picture updated successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    var showRateDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }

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

                Spacer(modifier = Modifier.height(10.dp))

                // USER NAME
                Text(
                    text = displayName,
                    fontFamily = Lufga,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.height(42.dp))

                // MENU OPTIONS CARD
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
                                showNotificationDialog = true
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
                                showPrivacyDialog = true
                                onMenuItemClick("Privacy")
                            }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.6f), thickness = 0.8.dp)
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

        // NOTIFICATION DIALOG
        if (showNotificationDialog) {
            NotificationDialog(
                onDismiss = { showNotificationDialog = false }
            )
        }

        // PRIVACY POLICY DIALOG
        if (showPrivacyDialog) {
            PrivacyPolicyDialog(
                onDismiss = { showPrivacyDialog = false }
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
                onItemSelected = onBottomNavItemSelected
            )
        }
    }
}

@Composable
fun NotificationDialog(
    onDismiss: () -> Unit
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val dbHelper = remember { if (isPreview) null else UserDatabaseHelper(context) }
    var scheduledMeetings by remember { mutableStateOf<List<ScheduledMeetingModel>>(emptyList()) }

    LaunchedEffect(Unit) {
        if (!isPreview && dbHelper != null) {
            scheduledMeetings = dbHelper.getAllScheduledMeetings()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .width(500.dp)
                .fillMaxHeight(0.85f)
                .padding(horizontal = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF7E6))
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.notification_line),
                        contentDescription = "Notification",
                        tint = Color(0xFFFF9500),
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Title
                Text(
                    text = "Upcoming Meeting Reminders",
                    fontFamily = Lufga,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable List of Reminders
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (scheduledMeetings.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No upcoming meeting reminders found.",
                                fontFamily = Lufga,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        scheduledMeetings.forEach { meeting ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = meeting.meetingName,
                                        fontFamily = Lufga,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "📅 ${meeting.dateText}  •  ⏰ ${meeting.timeSlot}",
                                        fontFamily = Lufga,
                                        fontSize = 13.sp,
                                        color = Color(0xFF6B7280)
                                    )
                                    if (meeting.keyHighlights.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Highlights: ${meeting.keyHighlights}",
                                            fontFamily = Lufga,
                                            fontSize = 13.sp,
                                            color = Color(0xFF4B5563)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Close Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Close",
                        fontFamily = Lufga,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun RateUsDialog(
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, feedback: String) -> Unit
) {
    var selectedRating by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    val ratingLabels = listOf(
        "Very Poor",
        "Poor",
        "Good",
        "Very Good",
        "Excellent!"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF7E6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Star",
                        tint = Color(0xFFFFB800),
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Title
                Text(
                    text = "Rate Your Experience",
                    fontFamily = Lufga,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Subtitle
                Text(
                    text = "How would you rate our SmartNotes AI app?",
                    fontFamily = Lufga,
                    fontSize = 13.sp,
                    color = Color(0xFF757575),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 5 Stars Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val isSelected = star <= selectedRating
                        val starColor by animateColorAsState(
                            targetValue = if (isSelected) Color(0xFFFFB800) else Color(0xFFD1D5DB),
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "star_color"
                        )

                        IconButton(
                            onClick = { selectedRating = star },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star star",
                                tint = starColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Rating Label (e.g., "5/5 - Excellent!")
                Text(
                    text = "$selectedRating/5  •  ${ratingLabels.getOrElse(selectedRating - 1) { "" }}",
                    fontFamily = Lufga,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFF9500)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Optional Feedback Field
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = {
                        Text(
                            text = "Write your feedback (optional)...",
                            fontFamily = Lufga,
                            fontSize = 13.sp,
                            color = Color(0xFF9E9E9E)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = TextStyle(
                        fontFamily = Lufga,
                        fontSize = 14.sp,
                        color = DarkText
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFB800),
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedContainerColor = Color(0xFFFAFAFA),
                        unfocusedContainerColor = Color(0xFFFAFAFA)
                    ),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cancel
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DarkText
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontFamily = Lufga,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Submit
                    Button(
                        onClick = { onSubmit(selectedRating, feedbackText) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Submit",
                            fontFamily = Lufga,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .padding(horizontal = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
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

                // Title
                Text(
                    text = "Privacy Policy",
                    fontFamily = Lufga,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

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

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(end = 4.dp)
                ) {
                    PrivacySection(
                        title = "1. Information We Collect",
                        content = "SmartNotes AI collects notes, meeting schedules, audio files, and documents that you explicitly create or upload within the application. User profile details like your name are stored locally on your device."
                    )

                    PrivacySection(
                        title = "2. How Your Data Is Stored",
                        content = "Your privacy is our utmost priority. All personal notes, documents, and meeting records are stored securely in local SQLite database on your device. We do not sell or lease your personal information to any third parties."
                    )

                    PrivacySection(
                        title = "3. AI Features & Processing",
                        content = "When utilizing AI Chat and smart summarization features, only the specific prompts and message contents you send are securely transmitted to the Gemini API for generating intelligent responses."
                    )

                    PrivacySection(
                        title = "4. Device Permissions",
                        content = "The app may request access to storage/audio/camera only when you use corresponding features (e.g., uploading recordings, scanning documents, or attaching images to notes)."
                    )

                    PrivacySection(
                        title = "5. Contact & Support",
                        content = "If you have questions regarding this Privacy Policy or need support, please contact us at support@smartnotesai.com."
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Got It Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Got It",
                        fontFamily = Lufga,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    content: String
) {
    Column(modifier = Modifier.padding(bottom = 14.dp)) {
        Text(
            text = title,
            fontFamily = Lufga,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            fontFamily = Lufga,
            fontSize = 13.sp,
            color = Color(0xFF616161),
            lineHeight = 18.sp
        )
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
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = title,
            tint = DarkText,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            fontFamily = Lufga,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = DarkText
        )
    }
}

@Composable
fun ProfileMenuItemPainter(
    icon: Painter,
    title: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = title,
            tint = DarkText,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            fontFamily = Lufga,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = DarkText
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen()
}
