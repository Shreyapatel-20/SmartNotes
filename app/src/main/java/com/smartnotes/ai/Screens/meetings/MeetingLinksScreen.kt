package com.smartnotes.ai.Screens.meetings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartnotes.ai.R
import com.smartnotes.ai.db.ScheduledMeetingModel
import com.smartnotes.ai.db.UserDatabaseHelper
import com.smartnotes.ai.ui.theme.Lufga
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val DarkText = Color.Black

private fun calculateStartIn(dateText: String, timeSlot: String, nowMillis: Long = System.currentTimeMillis()): String {
    try {
        val trimmedDate = dateText.trim()
        val trimmedTime = timeSlot.trim()

        var targetMillis: Long? = null

        if (trimmedDate.equals("Today", ignoreCase = true)) {
            val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { isLenient = false }
            val timeDate = timeFmt.parse(trimmedTime)
            if (timeDate != null) {
                val calTemp = Calendar.getInstance().apply { time = timeDate }
                val calTarget = Calendar.getInstance().apply {
                    timeInMillis = nowMillis
                    set(Calendar.HOUR_OF_DAY, calTemp.get(Calendar.HOUR_OF_DAY))
                    set(Calendar.MINUTE, calTemp.get(Calendar.MINUTE))
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (calTarget.timeInMillis < nowMillis) {
                    calTarget.add(Calendar.DAY_OF_YEAR, 1)
                }
                targetMillis = calTarget.timeInMillis
            }
        } else if (trimmedDate.equals("Tomorrow", ignoreCase = true)) {
            val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { isLenient = false }
            val timeDate = timeFmt.parse(trimmedTime)
            if (timeDate != null) {
                val calTemp = Calendar.getInstance().apply { time = timeDate }
                val calTarget = Calendar.getInstance().apply {
                    timeInMillis = nowMillis
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, calTemp.get(Calendar.HOUR_OF_DAY))
                    set(Calendar.MINUTE, calTemp.get(Calendar.MINUTE))
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                targetMillis = calTarget.timeInMillis
            }
        } else {
            val fullStr = "$trimmedDate $trimmedTime".replace("•", " ").replace(",", " ").trim()
            val formatters = listOf(
                SimpleDateFormat("d MMMM yyyy h:mm a", Locale.ENGLISH),
                SimpleDateFormat("d MMMM yyyy h:mm a", Locale.getDefault()),
                SimpleDateFormat("d MMM yyyy h:mm a", Locale.ENGLISH),
                SimpleDateFormat("MMMM d yyyy h:mm a", Locale.ENGLISH),
                SimpleDateFormat("MMM d yyyy h:mm a", Locale.ENGLISH),
                SimpleDateFormat("dd/MM/yyyy h:mm a", Locale.ENGLISH),
                SimpleDateFormat("dd/MM/yy h:mm a", Locale.ENGLISH),
                SimpleDateFormat("yyyy-MM-dd h:mm a", Locale.ENGLISH)
            )
            for (fmt in formatters) {
                fmt.isLenient = false
                try {
                    val date = fmt.parse(fullStr)
                    if (date != null) {
                        targetMillis = date.time
                        break
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (targetMillis != null) {
            val diffMs = targetMillis - nowMillis
            if (diffMs <= 0) {
                return "Live now"
            }
            val totalSec = diffMs / 1000
            val days = totalSec / (24 * 3600)
            val hours = (totalSec % (24 * 3600)) / 3600
            val minutes = (totalSec % 3600) / 60
            val seconds = totalSec % 60

            return when {
                days > 0 -> "${days}d ${hours}h"
                hours > 0 -> "${hours}h ${minutes}m"
                minutes > 0 -> "${minutes}m ${seconds}s"
                else -> "${seconds}s"
            }
        }
    } catch (_: Exception) {
    }
    return "2h 15m"
}

@Composable
fun MeetingLinksScreen(
    onBackClick: () -> Unit = {},
    onRecentTabClick: () -> Unit = {},
    onMeetingCardClick: (name: String, date: String, highlights: String) -> Unit = { _, _, _ -> },
    onShowScheduleClick: () -> Unit = {},
    onScheduleMeetingClick: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val dbHelper = remember { if (isPreview) null else UserDatabaseHelper(context) }
    var scheduledMeetingsList by remember { mutableStateOf<List<ScheduledMeetingModel>>(emptyList()) }

    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        if (!isPreview && dbHelper != null) {
            scheduledMeetingsList = dbHelper.getAllScheduledMeetings()
        }
        while (true) {
            kotlinx.coroutines.delay(1000)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Upcoming, 1: Recent

    val filteredList = scheduledMeetingsList.filter { meeting ->
        searchQuery.isBlank() ||
        meeting.meetingName.contains(searchQuery, ignoreCase = true) ||
        meeting.keyHighlights.contains(searchQuery, ignoreCase = true)
    }

    val cardThemeList = listOf(
        Triple(Color(0xFFD1F1EF), Color(0xFFE4F9F6), Color(0xFFB1F0EC)), // Mint
        Triple(Color(0xFFFEDBE3), Color(0xFFFEF1F4), Color(0xFFFFC5D3)), // Pink
        Triple(Color(0xFFFFF3D3), Color(0xFFFFF9E5), Color(0xFFFFE8A8)), // Yellow
        Triple(Color(0xFFEFE9FE), Color(0xFFF7F4FF), Color(0xFFD8C7FF))  // Purple
    )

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
                    .padding(top = 48.dp, bottom = 12.dp)
                    .height(24.dp),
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
                    text = "Meeting Links",
                    fontFamily = Lufga,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.width(36.dp))
            }

            Spacer(modifier = Modifier.height(15.dp))

            // SEARCH BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.search),
                    contentDescription = "Search",
                    tint = Color(0xFF808080),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = Lufga,
                        fontSize = 16.sp,
                        color = DarkText
                    ),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search",
                                fontFamily = Lufga,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF999999)
                            )
                        }
                        innerTextField()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TABS (Upcoming / Recent)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Upcoming Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(30.dp))
                        .then(
                            if (selectedTab == 0) Modifier.background(Color.Black)
                            else Modifier.border(1.dp, Color(0xFFB0B0B0), RoundedCornerShape(30.dp))
                        )
                        .clickable { selectedTab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Upcoming",
                        fontFamily = Lufga,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (selectedTab == 0) Color.White else DarkText
                    )
                }

                // Recent Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(30.dp))
                        .then(
                            if (selectedTab == 1) Modifier.background(Color.Black)
                            else Modifier.border(1.dp, Color(0xFFB0B0B0), RoundedCornerShape(30.dp))
                        )
                        .clickable {
                            selectedTab = 1
                            onRecentTabClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Recent",
                        fontFamily = Lufga,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (selectedTab == 1) Color.White else DarkText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CONTENT AREA
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (filteredList.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (searchQuery.isNotBlank()) "No upcoming meetings found matching '$searchQuery'" else "No upcoming scheduled meetings.\nTap 'Schedule Meeting' below to schedule one!",
                                fontFamily = Lufga,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filteredList,
                        key = { _, meeting -> meeting.id }
                    ) { index, meeting ->
                        val realStartIn = calculateStartIn(meeting.dateText, meeting.timeSlot, currentTimeMillis)
                        val theme = cardThemeList[index % cardThemeList.size]

                        SwipeableMeetingCard(
                            meeting = meeting,
                            backgroundColor = theme.first,
                            innerBoxColor = theme.second,
                            joinButtonColor = theme.third,
                            startInCalculated = realStartIn,
                            onCardClick = onMeetingCardClick,
                            onDelete = {
                                dbHelper?.deleteScheduledMeeting(meeting.id)
                                scheduledMeetingsList = dbHelper?.getAllScheduledMeetings() ?: emptyList()
                            }
                        )
                    }
                }

                // BOTTOM ACTION CARDS
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Left Action Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(160.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color(0xFFEFE9FE))
                                .clickable { onShowScheduleClick() }
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xffFAF4FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painterResource(R.drawable.url),
                                        contentDescription = "Link",
                                        tint = DarkText,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Text(
                                    text = "Show\nSchedule\nmetting",
                                    fontFamily = Lufga,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkText,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        // Right Action Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(160.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color(0xFFFFE4D6))
                                .clickable { onScheduleMeetingClick() }
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xffFFEEE0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painterResource(R.drawable.schedule),
                                        contentDescription = "Schedule",
                                        tint = DarkText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.size(17.dp))
                                Text(
                                    text = "Schedule\nMeeting",
                                    fontFamily = Lufga,
                                    fontSize = 18.sp,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkText,
                                    lineHeight = 23.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableMeetingCard(
    meeting: ScheduledMeetingModel,
    backgroundColor: Color,
    innerBoxColor: Color,
    joinButtonColor: Color,
    startInCalculated: String = "2h 15m",
    onCardClick: (name: String, date: String, highlights: String) -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                showDeleteDialog = true
                false
            } else {
                false
            }
        }
    )

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Meeting", fontFamily = Lufga, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete meeting '${meeting.meetingName}'?", fontFamily = Lufga) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Delete", color = Color.Red, fontFamily = Lufga, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", fontFamily = Lufga)
                }
            }
        )
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFE53935))
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Delete",
                        color = Color.White,
                        fontFamily = Lufga,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        },
        content = {
            val context = LocalContext.current
            MeetingCard(
                backgroundColor = backgroundColor,
                innerBoxColor = innerBoxColor,
                badgeText = "Next Meeting",
                title = meeting.meetingName,
                timeText = "${meeting.dateText} • ${meeting.timeSlot}",
                startInText = startInCalculated,
                joinButtonColor = joinButtonColor,
                onCardClick = { onCardClick(meeting.meetingName, meeting.dateText, meeting.keyHighlights) },
                onJoinClick = {
                    val rawUrl = meeting.meetingUrl.ifBlank { "https://meet.google.com/abc-defg-hij" }
                    val fullUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
                        rawUrl
                    } else {
                        "https://$rawUrl"
                    }
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl))
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        Toast.makeText(context, "Cannot open meeting link: $fullUrl", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        },
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true
    )
}

@Composable
fun MeetingCard(
    backgroundColor: Color,
    innerBoxColor: Color = Color.White.copy(alpha = 0.65f),
    badgeText: String,
    title: String,
    timeText: String,
    startInText: String,
    joinButtonColor: Color,
    onCardClick: () -> Unit = {},
    onJoinClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(backgroundColor)
            .clickable { onCardClick() }
            .padding(18.dp)
    ) {
        // TOP BADGE
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = badgeText,
                fontFamily = Lufga,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF666666)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TITLE AND SUBTITLE WITH ARROW BUTTON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontFamily = Lufga,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                // TIME SUBTITLE
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = Color(0xFF777780),
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = timeText,
                        fontFamily = Lufga,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF777780),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { onCardClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Meeting Notes",
                    tint = DarkText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // INNER COUNTDOWN AND JOIN BOX
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(innerBoxColor)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Start in",
                    fontFamily = Lufga,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF000000)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = startInText,
                    fontFamily = Lufga,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // JOIN BUTTON
            Row(
                modifier = Modifier
                    .height(50.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(joinButtonColor)
                    .clickable { onJoinClick() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.video),
                    contentDescription = "Join",
                    tint = Color(0xff000000),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "Join",
                    fontFamily = Lufga,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkText
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MeetingLinksScreenPreview() {
    MeetingLinksScreen()
}
