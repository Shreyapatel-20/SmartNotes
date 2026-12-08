package com.smartnotes.ai.Screens.meetings

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Link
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartnotes.ai.R
import com.smartnotes.ai.db.UserDatabaseHelper
import com.smartnotes.ai.ui.theme.Lufga
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DarkText = Color(0xFF242529)

private fun annotatedStringToHtml(annotatedString: AnnotatedString): String {
    val text = annotatedString.text
    val spans = annotatedString.spanStyles.sortedByDescending { it.start }
    var html = text
    for (span in spans) {
        val start = span.start
        val end = minOf(span.end, html.length)
        if (start >= 0 && start < end && end <= html.length) {
            val sub = html.substring(start, end)
            var tagged = sub
            val style = span.item
            if (style.fontWeight == FontWeight.Bold) tagged = "<b>$tagged</b>"
            if (style.fontStyle == FontStyle.Italic) tagged = "<i>$tagged</i>"
            if (style.textDecoration == TextDecoration.Underline) tagged = "<u>$tagged</u>"
            if (style.textDecoration == TextDecoration.LineThrough) tagged = "<s>$tagged</s>"
            if (style.color == Color.Blue) tagged = "<a href=''>$tagged</a>"
            html = html.substring(0, start) + tagged + html.substring(end)
        }
    }
    return html
}

private fun parseHtmlToAnnotatedString(html: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    var i = 0
    val text = html
    while (i < text.length) {
        val tagStart = text.indexOf('<', i)
        if (tagStart == -1) {
            builder.append(text.substring(i))
            break
        }
        if (tagStart > i) {
            builder.append(text.substring(i, tagStart))
        }
        val tagEnd = text.indexOf('>', tagStart)
        if (tagEnd == -1) {
            builder.append(text.substring(tagStart))
            break
        }
        val tag = text.substring(tagStart + 1, tagEnd).lowercase()
        i = tagEnd + 1
        val closeTag = "</${tag.split(" ").first()}>"
        val closeIdx = text.indexOf(closeTag, i, ignoreCase = true)
        val contentEnd = if (closeIdx != -1) closeIdx else text.length
        val content = text.substring(i, contentEnd)

        val style = when {
            tag.contains("b") -> SpanStyle(fontWeight = FontWeight.Bold)
            tag.contains("i") -> SpanStyle(fontStyle = FontStyle.Italic)
            tag.contains("u") -> SpanStyle(textDecoration = TextDecoration.Underline)
            tag.contains("s") -> SpanStyle(textDecoration = TextDecoration.LineThrough)
            tag.contains("a") -> SpanStyle(color = Color.Blue, textDecoration = TextDecoration.Underline)
            else -> SpanStyle()
        }

        builder.pushStyle(style)
        builder.append(content)
        builder.pop()

        i = if (closeIdx != -1) closeIdx + closeTag.length else text.length
    }
    return builder.toAnnotatedString()
}

@Composable
fun RecentMeetingNotesScreen(
    meetingTitle: String = "Weekly Team Meeting",
    meetingDate: String = "01/02/26 • 10:30 AM",
    initialNoteId: Int = 0,
    initialTitle: String = "",
    initialNotes: String = "",
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val dbHelper = remember { if (isPreview) null else UserDatabaseHelper(context) }

    var currentNoteId by remember(meetingTitle) { mutableIntStateOf(initialNoteId) }
    var titleText by remember(meetingTitle) { mutableStateOf(initialTitle.ifEmpty { meetingTitle }) }
    var notesText by remember(meetingTitle) { mutableStateOf(TextFieldValue(parseHtmlToAnnotatedString(initialNotes))) }
    var showDeleteCurrentDialog by remember { mutableStateOf(false) }

    val applySpanStyle: (SpanStyle) -> Unit = { style ->
        val selection = notesText.selection
        if (!selection.collapsed) {
            val start = minOf(selection.start, selection.end)
            val end = maxOf(selection.start, selection.end)
            val currentAnnotated = notesText.annotatedString

            val builder = AnnotatedString.Builder()
            builder.append(currentAnnotated.subSequence(0, start))
            builder.pushStyle(style)
            builder.append(currentAnnotated.text.substring(start, end))
            builder.pop()
            builder.append(currentAnnotated.subSequence(end, currentAnnotated.length))

            notesText = TextFieldValue(
                annotatedString = builder.toAnnotatedString(),
                selection = selection
            )
        } else {
            val start = selection.start
            val currentAnnotated = notesText.annotatedString
            val builder = AnnotatedString.Builder()
            builder.append(currentAnnotated.subSequence(0, start))
            builder.pushStyle(style)
            builder.append("")
            builder.pop()
            builder.append(currentAnnotated.subSequence(start, currentAnnotated.length))
            notesText = TextFieldValue(
                annotatedString = builder.toAnnotatedString(),
                selection = selection
            )
        }
    }

    LaunchedEffect(meetingTitle) {
        if (!isPreview && dbHelper != null) {
            val list = dbHelper.getAllRecentMeetingNotes()
            if (initialNoteId != 0) {
                currentNoteId = initialNoteId
                titleText = initialTitle
                notesText = TextFieldValue(parseHtmlToAnnotatedString(initialNotes))
            } else {
                val matching = list.firstOrNull { it.title.equals(meetingTitle, ignoreCase = true) }
                if (matching != null) {
                    currentNoteId = matching.id
                    titleText = matching.title
                    notesText = TextFieldValue(parseHtmlToAnnotatedString(matching.notes))
                } else {
                    currentNoteId = 0
                    titleText = meetingTitle
                    notesText = TextFieldValue("")
                }
            }
        }
    }

    val onSaveClick = {
        val trimmedTitle = titleText.trim()
        val formattedNotes = annotatedStringToHtml(notesText.annotatedString).trim()
        if (trimmedTitle.isEmpty() && formattedNotes.isEmpty()) {
            Toast.makeText(context, "Please enter a title or notes", Toast.LENGTH_SHORT).show()
        } else {
            val currentDate = meetingDate.ifBlank { SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date()) }
            val noteTitle = trimmedTitle.ifEmpty { "Untitled Meeting Note" }

            if (currentNoteId != 0) {
                // UPDATE / EDIT EXISTING NOTE IN SQLITE
                val updated = dbHelper?.updateRecentMeetingNote(
                    noteId = currentNoteId,
                    title = noteTitle,
                    notes = formattedNotes,
                    dateText = currentDate
                ) ?: 0
                if (updated > 0) {
                    Toast.makeText(context, "Meeting note updated!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to update note", Toast.LENGTH_SHORT).show()
                }
            } else {
                // INSERT NEW NOTE IN SQLITE
                val insertedId = dbHelper?.insertRecentMeetingNote(
                    title = noteTitle,
                    notes = formattedNotes,
                    dateText = currentDate
                ) ?: -1L
                if (insertedId > 0) {
                    currentNoteId = insertedId.toInt()
                    Toast.makeText(context, "Meeting note saved!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to save note", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val onDeleteCurrent = {
        if (currentNoteId != 0) {
            dbHelper?.deleteRecentMeetingNote(currentNoteId)
            Toast.makeText(context, "Meeting note deleted", Toast.LENGTH_SHORT).show()
            currentNoteId = 0
            titleText = meetingTitle
            notesText = TextFieldValue("")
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
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = 16.dp)
            ) {

                // TOP BAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp, bottom = 16.dp)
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
                        text = "Meeting notes",
                        fontFamily = Lufga,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // DELETE BUTTON
                        if (currentNoteId != 0) {
                            IconButton(
                                onClick = { showDeleteCurrentDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Note",
                                    tint = Color(0xFFE53935),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // SAVE / UPDATE CHECKMARK BUTTON
                        IconButton(
                            onClick = onSaveClick,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = if (currentNoteId != 0) "Update Note" else "Save Note",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // TITLE FIELD
                BasicTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = Lufga,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    ),
                    decorationBox = { innerTextField ->
                        if (titleText.isEmpty()) {
                            Text(
                                text = "Title here",
                                fontFamily = Lufga,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF808080)
                            )
                        }
                        innerTextField()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // DIVIDER LINE
                HorizontalDivider(
                    thickness = 1.dp,
                    color = Color(0xFFD1D5DB)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // NOTES FIELD
                BasicTextField(
                    value = notesText,
                    onValueChange = { newTf ->
                        val oldText = notesText.text
                        val newText = newTf.text
                        if (newText != oldText) {
                            val currentAnnotated = notesText.annotatedString
                            val builder = AnnotatedString.Builder(newText)
                            val diff = newText.length - oldText.length
                            val editIndex = minOf(newTf.selection.start, oldText.length)

                            for (span in currentAnnotated.spanStyles) {
                                var start = span.start
                                var end = span.end
                                if (editIndex <= start) {
                                    start += diff
                                    end += diff
                                } else if (editIndex in (start + 1)..end) {
                                    end += diff
                                }
                                if (start >= 0 && end <= newText.length && start < end) {
                                    builder.addStyle(span.item, start, end)
                                }
                            }
                            notesText = TextFieldValue(
                                annotatedString = builder.toAnnotatedString(),
                                selection = newTf.selection,
                                composition = newTf.composition
                            )
                        } else {
                            notesText = newTf
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    textStyle = TextStyle(
                        fontFamily = Lufga,
                        fontSize = 16.sp,
                        color = DarkText
                    ),
                    decorationBox = { innerTextField ->
                        if (notesText.text.isEmpty()) {
                            Text(
                                text = "Notes here",
                                fontFamily = Lufga,
                                fontSize = 20.sp,
                                color = Color(0xFF808080)
                            )
                        }
                        innerTextField()
                    }
                )

                // FORMATTING TOOLBAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aa",
                        fontFamily = Lufga,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.clickable { applySpanStyle(SpanStyle(fontSize = 20.sp)) }
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                        contentDescription = "List",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { applySpanStyle(SpanStyle()) }
                    )

                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Table",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { applySpanStyle(SpanStyle()) }
                    )

                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = "Attachment",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { }
                    )

                    Icon(
                        imageVector = Icons.Default.FormatBold,
                        contentDescription = "Bold",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { applySpanStyle(SpanStyle(fontWeight = FontWeight.Bold)) }
                    )

                    Icon(
                        imageVector = Icons.Default.FormatItalic,
                        contentDescription = "Italic",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { applySpanStyle(SpanStyle(fontStyle = FontStyle.Italic)) }
                    )

                    Icon(
                        imageVector = Icons.Default.FormatUnderlined,
                        contentDescription = "Underline",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { applySpanStyle(SpanStyle(textDecoration = TextDecoration.Underline)) }
                    )

                    // Strikethrough
                    Text(
                        text = "S̶",
                        fontFamily = Lufga,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.clickable { applySpanStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) }
                    )

                    // Link
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "Link",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { applySpanStyle(SpanStyle(color = Color.Blue, textDecoration = TextDecoration.Underline)) }
                    )

                    // Align Left
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FormatAlignLeft,
                        contentDescription = "Align Left",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { }
                    )

                    // Align Right
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FormatAlignRight,
                        contentDescription = "Align Right",
                        tint = DarkText,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { }
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // DIALOG: DELETE CURRENT NOTE
    if (showDeleteCurrentDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteCurrentDialog = false },
            title = {
                Text(
                    text = "Delete Meeting Note",
                    fontFamily = Lufga,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete this meeting note?",
                    fontFamily = Lufga
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteCurrentDialog = false
                        onDeleteCurrent()
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = Color(0xFFE53935),
                        fontFamily = Lufga,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCurrentDialog = false }) {
                    Text(text = "Cancel", fontFamily = Lufga)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RecentMeetingNotesScreenPreview() {
    RecentMeetingNotesScreen()
}
