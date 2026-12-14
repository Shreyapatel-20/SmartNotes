package com.smartnotes.ai.Screens.meetings

import androidx.compose.runtime.Composable

@Composable
fun RecentMeetingLinksScreen(
    onBackClick: () -> Unit = {},
    onUpcomingTabClick: () -> Unit = {},
    onMeetingCardClick: (String, String) -> Unit = { _, _ -> },
    onShowScheduleClick: () -> Unit = {},
    onScheduleMeetingClick: () -> Unit = {}
) {}
