package com.smartnotes.ai.Screens.meetings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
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
import java.util.Date
import java.util.Locale

private val DarkText = Color(0xFF000000)

data class TimelineMeetingData(
    val startTime: String,
    val endTime: String,
    val title: String,
    val subtitle: String = "To Start a project align goals clarity roles and set expectations.........",
    val cardBackgroundColor: Color,
    val accentStripeColor: Color
)

data class TimelineDayData(
    val dayName: String,
    val dayNum: String,
    val monthYearStr: String
)

@Composable
fun ScheduleTimelineScreen(
    onBackClick: () -> Unit = {},
    onScheduleTabClick: () -> Unit = {},
    onMeetingCardClick: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val dbHelper = remember { if (isPreview) null else UserDatabaseHelper(context) }
    var scheduledMeetingsList by remember { mutableStateOf<List<ScheduledMeetingModel>>(emptyList()) }

    LaunchedEffect(Unit) {
        if (!isPreview && dbHelper != null) {
            scheduledMeetingsList = dbHelper.getAllScheduledMeetings()
        }
    }

    var weekOffset by remember { mutableIntStateOf(0) }

    val daysList = remember(weekOffset) {
        val list = mutableListOf<TimelineDayData>()
        val dayOfWeekFormat = SimpleDateFormat("E", Locale.ENGLISH)
        val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
        val tempCal = Calendar.getInstance().apply {
            add(Calendar.WEEK_OF_YEAR, weekOffset)
        }
        repeat(7) {
            val dayName = dayOfWeekFormat.format(tempCal.time).take(3)
            val dayNum = tempCal.get(Calendar.DAY_OF_MONTH).toString()
            val monthYear = monthYearFormat.format(tempCal.time)
            list.add(TimelineDayData(dayName, dayNum, monthYear))
            tempCal.add(Calendar.DATE, 1)
        }
        list
    }

    var selectedDayIndex by remember { mutableIntStateOf(0) } // Default to today (index 0)
    var selectedSegmentTab by remember { mutableIntStateOf(0) } // 0: Meeting, 1: Schedule

    val selectedDayData = daysList.getOrNull(selectedDayIndex) ?: daysList.firstOrNull()
    val selectedDayNum = selectedDayData?.dayNum ?: "14"
    val currentDisplayMonthYear = selectedDayData?.monthYearStr ?: remember { SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(Date()) }

    val activeMeetings = scheduledMeetingsList.filter { meeting ->
        isMeetingOnDate(meeting.dateText, selectedDayNum, currentDisplayMonthYear)
    }

    val pastelColors = remember {
        listOf(
            Color(0xFFE2D8FD) to Color(0xFF8B5CF6),
            Color(0xFFD0F2EF) to Color(0xFF14B8A6),
            Color(0xFFFFD8D8) to Color(0xFFF43F5E),
            Color(0xFFFFF3C4) to Color(0xFFEAB308),
            Color(0xFFF3E8FF) to Color(0xFFA855F7)
        )
    }

    val timelineMeetings = activeMeetings.mapIndexed { index, meeting ->
        val colorPair = pastelColors[index % pastelColors.size]
        TimelineMeetingData(
            startTime = meeting.timeSlot.takeIf { it.isNotBlank() } ?: "09 AM",
            endTime = "10 AM",
            title = meeting.meetingName,
            subtitle = meeting.keyHighlights.ifBlank { "No key highlights provided." },
            cardBackgroundColor = colorPair.first,
            accentStripeColor = colorPair.second
        )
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
                    .padding(top = 48.dp, bottom = 12.dp)
                    .height(25.dp),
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
                    text = "Schedule Meeting",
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

            // SEGMENTED TOGGLE (Meeting / Schedule)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(276.2.dp)
                        .background(Color.White.copy(alpha = 0.09f))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(Color.White)
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Meeting Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .background(if (selectedSegmentTab == 0) Color.Black else Color.Transparent)
                            .clickable { selectedSegmentTab = 0 },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Meeting",
                            fontFamily = Lufga,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selectedSegmentTab == 0) Color.White else DarkText
                        )
                    }

                    // Schedule Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .background(if (selectedSegmentTab == 1) Color.Black else Color.Transparent)
                            .clickable {
                                selectedSegmentTab = 1
                                onScheduleTabClick()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Schedule",
                            fontFamily = Lufga,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selectedSegmentTab == 1) Color.White else DarkText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // CALENDAR WEEK PICKER BOX
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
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
                        .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(28.dp))
                        .padding(16.dp)
                ) {
                    // Month Header (< December 2026 >)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous Week",
                            tint = DarkText,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { weekOffset-- }
                        )

                        Text(
                            text = currentDisplayMonthYear,
                            fontFamily = Lufga,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = DarkText
                        )

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Week",
                            tint = DarkText,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { weekOffset++ }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Days Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysList.forEachIndexed { index, dayData ->
                            val isSelected = (index == selectedDayIndex)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(70.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        brush = if (isSelected) {
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color(0xFFC084FC),
                                                    Color(0xff9B86FD)
                                                )
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.Transparent
                                                )
                                            )
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color(0xff808080) else Color(0xFFC0C0C0),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedDayIndex = index }
                                    .padding(vertical = 6.dp)
                            ) {
                                Text(
                                    text = dayData.dayName,
                                    fontFamily = Lufga,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (isSelected) Color.White else Color(0xFF808080)
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = dayData.dayNum,
                                    fontFamily = Lufga,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color(0xFF808080)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TIMELINE LIST
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (timelineMeetings.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No meetings scheduled for $selectedDayNum $currentDisplayMonthYear.",
                                fontFamily = Lufga,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(timelineMeetings) { item ->
                        TimelineMeetingCardRow(
                            data = item,
                            onClick = onMeetingCardClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineMeetingCardRow(
    data: TimelineMeetingData,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .height(88.dp)
                    .width(67.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = data.startTime,
                        fontFamily = Lufga,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF808080),
                        modifier = Modifier.width(48.dp)
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = Color(0xFFC8C8C8),
                        modifier = Modifier.width(21.dp)
                    )
                }
                Spacer(modifier = Modifier.height(50.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = data.endTime,
                        fontFamily = Lufga,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF808080),
                        modifier = Modifier.width(48.dp)
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = Color(0xFFC8C8C8),
                        modifier = Modifier.width(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // OUTER BOX
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(88.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(data.accentStripeColor)
            ) {
                // INNER BOX
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 8.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(data.cardBackgroundColor)
                        .clickable { onClick() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = data.title,
                            fontFamily = Lufga,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = DarkText
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = data.subtitle,
                            fontFamily = Lufga,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF242529),
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.size(15.dp))
}

@Preview(showBackground = true)
@Composable
fun ScheduleTimelineScreenPreview() {
    ScheduleTimelineScreen()
}

private fun isMeetingOnDate(meetingDateText: String, dayNumStr: String, monthYearStr: String): Boolean {
    try {
        val trimmed = meetingDateText.trim()
        val formatters = listOf(
            SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("MMMM d yyyy", Locale.ENGLISH),
            SimpleDateFormat("d MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("MMM d yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd/MM/yy", Locale.ENGLISH)
        )
        var parsedCal: Calendar? = null
        for (fmt in formatters) {
            fmt.isLenient = false
            try {
                val d = fmt.parse(trimmed.replace(",", ""))
                if (d != null) {
                    parsedCal = Calendar.getInstance().apply { time = d }
                    break
                }
            } catch (_: Exception) {
            }
        }

        if (parsedCal != null) {
            val meetingDay = parsedCal.get(Calendar.DAY_OF_MONTH).toString()
            val meetingMonthYear = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(parsedCal.time)
            return meetingDay == dayNumStr && meetingMonthYear.equals(monthYearStr, ignoreCase = true)
        }
    } catch (_: Exception) {
    }

    return false
}
