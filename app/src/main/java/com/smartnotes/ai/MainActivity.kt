package com.smartnotes.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.smartnotes.ai.Screens.notes.AddNewNotesScreen
import com.smartnotes.ai.Screens.notes.NotesScreen
import com.smartnotes.ai.Screens.documents.AddDocumentScreen
import com.smartnotes.ai.Screens.images.AddImageFolderScreen
import com.smartnotes.ai.Screens.images.AddImageScreen
import com.smartnotes.ai.Screens.meetings.AddScheduleMeetingScreen
import com.smartnotes.ai.Screens.youtube.AddYouTubeLinkScreen
import com.smartnotes.ai.Screens.meetings.AddMeetingLinkScreen
import com.smartnotes.ai.Screens.audio.AudioFilesScreen
import com.smartnotes.ai.Screens.audio.AudioUploadScreen
import com.smartnotes.ai.Screens.documents.DocumentFilesScreen
import com.smartnotes.ai.Screens.documents.DocumentTitleScreen
import com.smartnotes.ai.Screens.documents.DocumentViewerScreen
import com.smartnotes.ai.Screens.home.HomeScreen
import com.smartnotes.ai.Screens.images.ImageFilesScreen
import com.smartnotes.ai.Screens.images.ImageViewerScreen
import com.smartnotes.ai.Screens.meetings.MeetingLinksScreen
import com.smartnotes.ai.Screens.meetings.MeetingNotesScreen
import com.smartnotes.ai.Screens.notes.NewNotesScreen
import com.smartnotes.ai.Screens.notes.NoteDetailsScreen
import com.smartnotes.ai.Screens.profile.NotificationScreen
import com.smartnotes.ai.Screens.profile.PrivacyPolicyScreen
import com.smartnotes.ai.Screens.profile.ProfileScreen
import com.smartnotes.ai.Screens.profile.EditProfileScreen
import com.smartnotes.ai.Screens.audio.RecordingAudioScreen
import com.smartnotes.ai.Screens.audio.RecordingFilesScreen
import com.smartnotes.ai.Screens.auth.RegisterScreen
import com.smartnotes.ai.Screens.meetings.ScheduleTimelineScreen
import com.smartnotes.ai.Screens.youtube.YouTubeNotesScreen
import com.smartnotes.ai.Screens.ai.AiChatScreen
import com.smartnotes.ai.Screens.ai.ChattingScreen
import com.smartnotes.ai.Screens.youtube.UrlFilesScreen
import com.smartnotes.ai.db.UserDatabaseHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val dbHelper = remember { UserDatabaseHelper(context) }
            val savedName = remember { dbHelper.getUserName() }

            var currentScreen by remember {
                mutableStateOf(if (savedName.isNotBlank()) "home" else "register")
            }
            var selectedNoteId by remember { mutableIntStateOf(0) }
            var selectedNoteTitle by remember { mutableStateOf("") }
            var selectedNoteDescription by remember { mutableStateOf("") }
            var selectedNoteDateText by remember { mutableStateOf("08/01/26") }
            var selectedFileName by remember { mutableStateOf("Project Proposal.pdf") }
            var selectedFileDetails by remember { mutableStateOf("2.4 MB • 12 Pages") }
            var selectedFileUri by remember { mutableStateOf("") }
            var selectedDocTitle by remember { mutableStateOf("Resume") }
            var selectedFolderTitle by remember { mutableStateOf("Nature") }
            var selectedMeetingName by remember { mutableStateOf("Weekly Team Meeting") }
            var selectedMeetingDate by remember { mutableStateOf("June 18, 2026") }
            var selectedMeetingHighlights by remember { mutableStateOf("UI Design Approval granted for the new dashboard layout.") }

            var notesBackDestination by remember { mutableStateOf("home") }
            var documentBackDestination by remember { mutableStateOf("home") }
            var meetingBackDestination by remember { mutableStateOf("home") }
            var urlBackDestination by remember { mutableStateOf("home") }

            BackHandler(enabled = currentScreen != "home" && currentScreen != "register") {
                when (currentScreen) {
                    "notes_options", "profile", "ai_chat" -> currentScreen = "home"
                    "notes" -> currentScreen = notesBackDestination
                    "add_new_notes" -> currentScreen = "notes"
                    "note_details" -> currentScreen = "notes"
                    "text_notes" -> currentScreen = "notes"
                    "audio_files" -> currentScreen = "notes_options"
                    "audio_upload" -> currentScreen = "home"
                    "document_files" -> currentScreen = documentBackDestination
                    "add_document" -> currentScreen = "document_files"
                    "document_title" -> currentScreen = "add_document"
                    "document_viewer" -> currentScreen = "document_files"
                    "image_files" -> currentScreen = "notes_options"
                    "image_viewer" -> currentScreen = "image_files"
                    "add_image_folder" -> currentScreen = "image_files"
                    "add_image" -> currentScreen = "image_viewer"
                    "recording_files" -> currentScreen = "notes_options"
                    "recording_audio" -> currentScreen = "home"
                    "url_files" -> currentScreen = urlBackDestination
                    "youtube_notes" -> currentScreen = "url_files"
                    "add_meeting_link" -> currentScreen = "youtube_notes"
                    "add_youtube_link" -> currentScreen = "url_files"
                    "meeting_links" -> currentScreen = meetingBackDestination
                    "schedule_meeting" -> currentScreen = "meeting_links"
                    "add_schedule_meeting" -> currentScreen = "meeting_links"
                    "meeting_notes" -> currentScreen = "meeting_links"
                    "notifications", "privacy_policy", "edit_profile" -> currentScreen = "profile"
                    "ai_chatting" -> currentScreen = "ai_chat"
                    else -> currentScreen = "home"
                }
            }

            when (currentScreen) {

                "register" -> {
                    RegisterScreen(
                        onContinueClick = { _ ->
                            currentScreen = "home"
                        }
                    )
                }

                "home" -> {
                    HomeScreen(
                        onNavigateToNotes = {
                            currentScreen = "notes_options"
                        },
                        onNavigateToNewNotes = {
                            notesBackDestination = "home"
                            currentScreen = "notes"
                        },
                        onNavigateToYouTubeNotes = {
                            currentScreen = "youtube_notes"
                        },
                        onNavigateUrlFiles = {
                            urlBackDestination = "home"
                            currentScreen = "url_files"
                        },
                        onNavigateToRecordingAudio = {
                            currentScreen = "recording_audio"
                        },
                        onNavigateToAudioFiles = {
                            currentScreen = "audio_files"
                        },
                        onNavigateToAudioUpload = {
                            currentScreen = "audio_upload"
                        },
                        onNavigateToDocumentFiles = {
                            documentBackDestination = "home"
                            currentScreen = "document_files"
                        },
                        onNavigateToMeetingLinks = {
                            meetingBackDestination = "home"
                            currentScreen = "meeting_links"
                        },
                        onNavigateToProfile = {
                            currentScreen = "profile"
                        },
                        onNavigateToAiChat = {
                            currentScreen = "ai_chat"
                        },
                        onNavigateToNotifications = {
                            currentScreen = "notifications"
                        }
                    )
                }

                // The second bottom-bar item opens the note-type chooser first.
                "notes_options" -> {
                    NotesScreen(
                        onNavigateToHome = {
                            currentScreen = "home"
                        },
                        onNavigateToTextNotes = {
                            notesBackDestination = "notes_options"
                            currentScreen = "notes"
                        },
                        onNavigateToAudioFiles = {
                            currentScreen = "audio_files"
                        },
                        onNavigateToDocumentFiles = {
                            documentBackDestination = "notes_options"
                            currentScreen = "document_files"
                        },
                        onNavigateToMeetingLinks = {
                            meetingBackDestination = "notes_options"
                            currentScreen = "meeting_links"
                        },
                        onNavigateToRecordingFiles = {
                            currentScreen = "recording_files"
                        },
                        onNavigateToImageFiles = {
                            currentScreen = "image_files"
                        },
                        onNavigateUrlFiles = {
                            urlBackDestination = "notes_options"
                            currentScreen = "url_files"
                        },
                        onNavigateToYouTubeNotes = {
                            currentScreen = "youtube_notes"
                        },
                        onNavigateToAiChat = {
                            currentScreen = "ai_chat"
                        },
                        onNavigateToProfile = {
                            currentScreen = "profile"
                        },
                        onNavigateToNotifications = {
                            currentScreen = "notifications"
                        }
                    )
                }

                // Saved text notes stay in their own SQLite-backed list.
                "notes" -> {
                    NewNotesScreen(
                        onBackClick = {
                            currentScreen = notesBackDestination
                        },
                        onNewNoteClick = {
                            currentScreen = "add_new_notes"
                        },
                        onNoteClick = { id, title, description, dateText ->
                            selectedNoteId = id
                            selectedNoteTitle = title
                            selectedNoteDescription = description
                            selectedNoteDateText = dateText
                            currentScreen = "view_note"
                        }
                    )
                }

                "add_new_notes" -> {
                    AddNewNotesScreen(
                        onBackClick = {
                            currentScreen = "notes"
                        },
                        onSaveSuccess = {
                            currentScreen = "notes"
                        }
                    )
                }

                "view_note" -> {
                    NoteDetailsScreen(
                        noteId = selectedNoteId,
                        noteTitle = selectedNoteTitle,
                        noteDescription = selectedNoteDescription,
                        noteDateText = selectedNoteDateText,
                        onBackClick = {
                            currentScreen = "notes"
                        },
                        onSaveSuccess = {
                            currentScreen = "notes"
                        }
                    )
                }

                "meeting_links" -> {
                    MeetingLinksScreen(
                        onBackClick = {
                            currentScreen = meetingBackDestination
                        },
                        onMeetingCardClick = { name, date, highlights ->
                            selectedMeetingName = name
                            selectedMeetingDate = date
                            selectedMeetingHighlights = highlights
                            currentScreen = "meeting_notes"
                        },
                        onShowScheduleClick = {
                            currentScreen = "schedule_meeting"
                        },
                        onScheduleMeetingClick = {
                            currentScreen = "add_schedule_meeting"
                        }
                    )
                }

                "schedule_meeting" -> {
                    ScheduleTimelineScreen(
                        onBackClick = {
                            currentScreen = "meeting_links"
                        },
                        onScheduleTabClick = {
                            currentScreen = "add_schedule_meeting"
                        }
                    )
                }

                "add_schedule_meeting" -> {
                    AddScheduleMeetingScreen(
                        onBackClick = {
                            currentScreen = "meeting_links"
                        },
                        onMeetingToggleClick = {
                            currentScreen = "schedule_meeting"
                        },
                        onContinueClick = {
                            currentScreen = "meeting_links"
                        }
                    )
                }

                "meeting_notes" -> {
                    MeetingNotesScreen(
                        meetingName = selectedMeetingName,
                        meetingDate = selectedMeetingDate,
                        keyHighlightsText = selectedMeetingHighlights,
                        onBackClick = {
                            currentScreen = "meeting_links"
                        }
                    )
                }

                "recording_audio" -> {
                    RecordingAudioScreen(
                        onBackClick = {
                            currentScreen = "home"
                        },
                        onCloseClick = {
                            currentScreen = "recording_files"
                        }
                    )
                }

                "audio_files" -> {
                    AudioFilesScreen(
                        onBackClick = {
                            currentScreen = "notes_options"
                        },
                        onNewAudioFileClick = {
                            currentScreen = "audio_upload"
                        }
                    )
                }

                "audio_upload" -> {
                    AudioUploadScreen(
                        onBackClick = {
                            currentScreen = "home"
                        },
                        onContinueClick = { title, fileUri ->
                            dbHelper.insertAudioFile(title = title, fileUri = fileUri, type = "upload")
                            currentScreen = "audio_files"
                        }
                    )
                }

                "document_files" -> {
                    DocumentFilesScreen(
                        onBackClick = {
                            currentScreen = documentBackDestination
                        },
                        onNewDocumentClick = {
                            currentScreen = "add_document"
                        },
                        onDocumentClick = { title, details, fileUri ->
                            selectedDocTitle = title
                            selectedFileDetails = details
                            selectedFileUri = fileUri
                            currentScreen = "document_viewer"
                        }
                    )
                }

                "add_document" -> {
                    AddDocumentScreen(
                        onBackClick = {
                            currentScreen = "document_files"
                        },
                        onContinueClick = { name, details, fileUri ->
                            selectedFileName = name
                            selectedFileDetails = details
                            selectedFileUri = fileUri
                            currentScreen = "document_title"
                        }
                    )
                }

                "document_title" -> {
                    DocumentTitleScreen(
                        fileName = selectedFileName,
                        fileDetails = selectedFileDetails,
                        fileUri = selectedFileUri,
                        onBackClick = {
                            currentScreen = "add_document"
                        },
                        onSaveSuccess = {
                            currentScreen = "document_files"
                        }
                    )
                }

                "document_viewer" -> {
                    DocumentViewerScreen(
                        docTitle = selectedDocTitle,
                        fileUri = selectedFileUri,
                        onBackClick = {
                            currentScreen = "document_files"
                        }
                    )
                }

                "image_files" -> {
                    ImageFilesScreen(
                        onBackClick = {
                            currentScreen = "notes_options"
                        },
                        onAddNewImageClick = {
                            currentScreen = "add_image_folder"
                        },
                        onFolderClick = { folderTitle ->
                            selectedFolderTitle = folderTitle
                            currentScreen = "image_viewer"
                        }
                    )
                }

                "image_viewer" -> {
                    ImageViewerScreen(
                        folderTitle = selectedFolderTitle,
                        onBackClick = {
                            currentScreen = "image_files"
                        },
                        onAddImageClick = {
                            currentScreen = "add_image"
                        }
                    )
                }

                "add_image_folder" -> {
                    AddImageFolderScreen(
                        onBackClick = {
                            currentScreen = "image_files"
                        },
                        onContinueClick = {
                            currentScreen = "image_files"
                        }
                    )
                }

                "add_image" -> {
                    AddImageScreen(
                        folderTitle = selectedFolderTitle,
                        onBackClick = {
                            currentScreen = "image_viewer"
                        },
                        onContinueClick = {
                            currentScreen = "image_viewer"
                        },
                        onFolderFieldClick = {
                            currentScreen = "add_image_folder"
                        }
                    )
                }

                "recording_files" -> {
                    RecordingFilesScreen(
                        onBackClick = {
                            currentScreen = "notes_options"
                        },
                        onNewRecordingClick = {
                            currentScreen = "recording_audio"
                        }
                    )
                }

                "youtube_notes" -> {
                    YouTubeNotesScreen(
                        folderTitle = selectedFolderTitle,
                        onBackClick = {
                            currentScreen = "url_files"
                        },
                        onAddNewLinkClick = {
                            currentScreen = "add_meeting_link"
                        }
                    )
                }

                "url_files" -> {
                    UrlFilesScreen(
                        onBackClick = {
                            currentScreen = urlBackDestination
                        },
                        onNewLinksClick = {
                            currentScreen = "add_youtube_link"
                        },
                        onFolderClick = { folderName ->
                            selectedFolderTitle = folderName
                            currentScreen = "youtube_notes"
                        }
                    )
                }

                "add_meeting_link" -> {
                    AddMeetingLinkScreen(
                        folderTitle = selectedFolderTitle,
                        onBackClick = {
                            currentScreen = "youtube_notes"
                        },
                        onContinueClick = { _, _ ->
                            currentScreen = "youtube_notes"
                        }
                    )
                }

                "add_youtube_link" -> {
                    AddYouTubeLinkScreen(
                        onBackClick = {
                            currentScreen = "url_files"
                        },
                        onContinueClick = { _, _, _ ->
                            currentScreen = "url_files"
                        }
                    )
                }

                "profile" -> {
                    ProfileScreen(
                        onBackClick = {
                            currentScreen = "home"
                        },
                        onEditProfileClick = {
                            currentScreen = "edit_profile"
                        },
                        onMenuItemClick = { item ->
                            if (item.equals("Notification", ignoreCase = true)) {
                                currentScreen = "notifications"
                            } else if (item.equals("Privacy", ignoreCase = true)) {
                                currentScreen = "privacy_policy"
                            }
                        },
                        onLogoutClick = {
                            currentScreen = "register"
                        },
                        onBottomNavItemSelected = { index ->
                            when (index) {
                                0 -> currentScreen = "home"
                                1 -> currentScreen = "notes_options"
                                2 -> currentScreen = "ai_chat"
                                3 -> currentScreen = "profile"
                            }
                        }
                    )
                }

                "notifications" -> {
                    NotificationScreen(
                        onBackClick = {
                            currentScreen = "profile"
                        },
                        onBottomNavItemSelected = { index ->
                            when (index) {
                                0 -> currentScreen = "home"
                                1 -> currentScreen = "notes_options"
                                2 -> currentScreen = "ai_chat"
                                3 -> currentScreen = "profile"
                            }
                        }
                    )
                }

                "edit_profile" -> {
                    EditProfileScreen(
                        onBackClick = {
                            currentScreen = "profile"
                        },
                        onSaveSuccess = {
                            currentScreen = "profile"
                        }
                    )
                }

                "privacy_policy" -> {
                    PrivacyPolicyScreen(
                        onBackClick = {
                            currentScreen = "profile"
                        },
                        onBottomNavItemSelected = { index ->
                            when (index) {
                                0 -> currentScreen = "home"
                                1 -> currentScreen = "notes_options"
                                2 -> currentScreen = "ai_chat"
                                3 -> currentScreen = "profile"
                            }
                        }
                    )
                }

                "edit_profile" -> {
                    EditProfileScreen(
                        onBackClick = {
                            currentScreen = "profile"
                        },
                        onSaveSuccess = {
                            currentScreen = "profile"
                        }
                    )
                }

                "ai_chat" -> {
                    AiChatScreen(
                        onStartChatClick = {
                            currentScreen = "ai_chatting"
                        },
                        onBottomNavItemSelected = { index ->
                            when (index) {
                                0 -> currentScreen = "home"
                                1 -> currentScreen = "notes_options"
                                2 -> currentScreen = "ai_chat"
                                3 -> currentScreen = "profile"
                            }
                        }
                    )
                }

                "edit_profile" -> {
                    EditProfileScreen(
                        onBackClick = {
                            currentScreen = "profile"
                        },
                        onSaveSuccess = {
                            currentScreen = "profile"
                        }
                    )
                }

                "ai_chatting" -> {
                    ChattingScreen(
                        onBackClick = {
                            currentScreen = "ai_chat"
                        }
                    )
                }

                "edit_profile" -> {
                    EditProfileScreen(
                        onBackClick = {
                            currentScreen = "profile"
                        },
                        onSaveSuccess = {
                            currentScreen = "profile"
                        }
                    )
                }

            }
        }
    }
}
