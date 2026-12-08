package com.smartnotes.ai.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class NoteModel(
    val id: Int = 0,
    val title: String,
    val subtitle: String = "",
    val dateText: String = ""
)

data class YouTubeNoteModel(
    val id: Int = 0,
    val folderName: String = "YouTube",
    val videoTitle: String = "Video Title",
    val url: String
)

data class DocumentModel(
    val id: Int = 0,
    val title: String,
    val details: String = "12 MB • 12/01/16",
    val fileUri: String = ""
)

data class AudioFileModel(
    val id: Int = 0,
    val title: String,
    val duration: String = "12 : 45 s",
    val timestamp: String = "Today • 9:58 pm",
    val fileUri: String = "",
    val type: String = "upload"
)

data class ImageModel(
    val id: Int = 0,
    val folderName: String,
    val note: String,
    val imageUri: String,
    val timestamp: String = "08/01/26   1 images"
)

data class MeetingLinkModel(
    val id: Int = 0,
    val title: String,
    val url: String
)

data class ScheduledMeetingModel(
    val id: Int = 0,
    val meetingName: String,
    val dateText: String,
    val timeSlot: String,
    val keyHighlights: String,
    val meetingUrl: String = ""
)

data class RecentMeetingNoteModel(
    val id: Int = 0,
    val title: String,
    val notes: String,
    val dateText: String = ""
)

data class AppRatingModel(
    val id: Int = 0,
    val rating: Int,
    val feedback: String = "",
    val timestamp: String = ""
)

class UserDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "SmartNotesUser.db"
        private const val DATABASE_VERSION = 21
        private const val TABLE_USER = "user_profile"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "user_name"

        private const val TABLE_NOTES = "notes"
        private const val COLUMN_NOTE_ID = "note_id"
        private const val COLUMN_NOTE_TITLE = "title"
        private const val COLUMN_NOTE_SUBTITLE = "subtitle"
        private const val COLUMN_NOTE_DATE = "date_text"

        private const val TABLE_YOUTUBE = "youtube_notes"
        private const val COLUMN_YT_ID = "yt_id"
        private const val COLUMN_YT_FOLDER = "folder_name"
        private const val COLUMN_YT_VID_TITLE = "video_title"
        private const val COLUMN_YT_URL = "url"

        private const val TABLE_DOCS = "documents"
        private const val COLUMN_DOC_ID = "doc_id"
        private const val COLUMN_DOC_TITLE = "title"
        private const val COLUMN_DOC_DETAILS = "details"
        private const val COLUMN_DOC_URI = "file_uri"

        private const val TABLE_AUDIO = "audio_files"
        private const val COLUMN_AUDIO_ID = "audio_id"
        private const val COLUMN_AUDIO_TITLE = "title"
        private const val COLUMN_AUDIO_DURATION = "duration"
        private const val COLUMN_AUDIO_TIMESTAMP = "timestamp"
        private const val COLUMN_AUDIO_URI = "file_uri"
        private const val COLUMN_AUDIO_TYPE = "audio_type"

        private const val TABLE_IMAGES = "images"
        private const val COLUMN_IMG_ID = "img_id"
        private const val COLUMN_IMG_FOLDER = "folder_name"
        private const val COLUMN_IMG_NOTE = "note"
        private const val COLUMN_IMG_URI = "image_uri"
        private const val COLUMN_IMG_TIMESTAMP = "timestamp"

        private const val TABLE_MEETING_LINKS = "meeting_links"
        private const val COLUMN_ML_ID = "ml_id"
        private const val COLUMN_ML_TITLE = "title"
        private const val COLUMN_ML_URL = "url"

        private const val TABLE_SCHEDULED_MEETINGS = "scheduled_meetings"
        private const val COLUMN_SM_ID = "sm_id"
        private const val COLUMN_SM_NAME = "meeting_name"
        private const val COLUMN_SM_DATE = "date_text"
        private const val COLUMN_SM_SLOT = "time_slot"
        private const val COLUMN_SM_HIGHLIGHTS = "key_highlights"

        private const val TABLE_RECENT_MEETING_NOTES = "recent_meeting_notes"
        private const val COLUMN_RMN_ID = "rmn_id"
        private const val COLUMN_RMN_TITLE = "title"
        private const val COLUMN_RMN_NOTES = "notes"
        private const val COLUMN_RMN_DATE = "date_text"

        private const val TABLE_APP_RATINGS = "app_ratings"
        private const val COLUMN_RATING_ID = "rating_id"
        private const val COLUMN_RATING_SCORE = "rating_score"
        private const val COLUMN_RATING_FEEDBACK = "feedback"
        private const val COLUMN_RATING_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUserTable = ("CREATE TABLE " + TABLE_USER + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL)")
        db.execSQL(createUserTable)

        val createNotesTable = ("CREATE TABLE " + TABLE_NOTES + " ("
                + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NOTE_TITLE + " TEXT NOT NULL, "
                + COLUMN_NOTE_SUBTITLE + " TEXT, "
                + COLUMN_NOTE_DATE + " TEXT)")
        db.execSQL(createNotesTable)

        val createYouTubeTable = ("CREATE TABLE " + TABLE_YOUTUBE + " ("
                + COLUMN_YT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_YT_FOLDER + " TEXT NOT NULL, "
                + COLUMN_YT_VID_TITLE + " TEXT NOT NULL, "
                + COLUMN_YT_URL + " TEXT NOT NULL)")
        db.execSQL(createYouTubeTable)

        val createDocsTable = ("CREATE TABLE " + TABLE_DOCS + " ("
                + COLUMN_DOC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_DOC_TITLE + " TEXT NOT NULL, "
                + COLUMN_DOC_DETAILS + " TEXT, "
                + COLUMN_DOC_URI + " TEXT)")
        db.execSQL(createDocsTable)

        val createAudioTable = ("CREATE TABLE " + TABLE_AUDIO + " ("
                + COLUMN_AUDIO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_AUDIO_TITLE + " TEXT NOT NULL, "
                + COLUMN_AUDIO_DURATION + " TEXT, "
                + COLUMN_AUDIO_TIMESTAMP + " TEXT, "
                + COLUMN_AUDIO_URI + " TEXT, "
                + COLUMN_AUDIO_TYPE + " TEXT DEFAULT 'upload')")
        db.execSQL(createAudioTable)

        val createImagesTable = ("CREATE TABLE " + TABLE_IMAGES + " ("
                + COLUMN_IMG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_IMG_FOLDER + " TEXT NOT NULL, "
                + COLUMN_IMG_NOTE + " TEXT, "
                + COLUMN_IMG_URI + " TEXT, "
                + COLUMN_IMG_TIMESTAMP + " TEXT)")
        db.execSQL(createImagesTable)

        val createMeetingLinksTable = ("CREATE TABLE " + TABLE_MEETING_LINKS + " ("
                + COLUMN_ML_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_ML_TITLE + " TEXT NOT NULL, "
                + COLUMN_ML_URL + " TEXT NOT NULL)")
        db.execSQL(createMeetingLinksTable)

        val createScheduledMeetingsTable = ("CREATE TABLE " + TABLE_SCHEDULED_MEETINGS + " ("
                + COLUMN_SM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_SM_NAME + " TEXT NOT NULL, "
                + COLUMN_SM_DATE + " TEXT, "
                + COLUMN_SM_SLOT + " TEXT, "
                + COLUMN_SM_HIGHLIGHTS + " TEXT)")
        db.execSQL(createScheduledMeetingsTable)

        val createRecentMeetingNotesTable = ("CREATE TABLE IF NOT EXISTS " + TABLE_RECENT_MEETING_NOTES + " ("
                + COLUMN_RMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_RMN_TITLE + " TEXT NOT NULL, "
                + COLUMN_RMN_NOTES + " TEXT, "
                + COLUMN_RMN_DATE + " TEXT)")
        db.execSQL(createRecentMeetingNotesTable)

        val createAppRatingsTable = ("CREATE TABLE IF NOT EXISTS " + TABLE_APP_RATINGS + " ("
                + COLUMN_RATING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_RATING_SCORE + " INTEGER NOT NULL, "
                + COLUMN_RATING_FEEDBACK + " TEXT, "
                + COLUMN_RATING_TIMESTAMP + " TEXT)")
        db.execSQL(createAppRatingsTable)

        // Seed default sample data
        seedDefaultNotes(db)
        seedDefaultDocuments(db)
        seedDefaultImages(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_RECENT_MEETING_NOTES ("
                    + "$COLUMN_RMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "$COLUMN_RMN_TITLE TEXT NOT NULL, "
                    + "$COLUMN_RMN_NOTES TEXT, "
                    + "$COLUMN_RMN_DATE TEXT)")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_APP_RATINGS ("
                    + "$COLUMN_RATING_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "$COLUMN_RATING_SCORE INTEGER NOT NULL, "
                    + "$COLUMN_RATING_FEEDBACK TEXT, "
                    + "$COLUMN_RATING_TIMESTAMP TEXT)")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 17) {
            try {
                db.execSQL("DELETE FROM $TABLE_YOUTUBE WHERE $COLUMN_YT_FOLDER IN ('Youtube', 'YouTube', 'Instagram', 'Facebook')")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (oldVersion < 18) {
            try {
                db.execSQL("ALTER TABLE $TABLE_AUDIO ADD COLUMN $COLUMN_AUDIO_TYPE TEXT DEFAULT 'upload'")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (oldVersion < 19) {
            try {
                val createScheduledMeetingsTable = ("CREATE TABLE " + TABLE_SCHEDULED_MEETINGS + " ("
                        + COLUMN_SM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COLUMN_SM_NAME + " TEXT NOT NULL, "
                        + COLUMN_SM_DATE + " TEXT, "
                        + COLUMN_SM_SLOT + " TEXT, "
                        + COLUMN_SM_HIGHLIGHTS + " TEXT)")
                db.execSQL(createScheduledMeetingsTable)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (oldVersion < 20) {
            try {
                val createRecentMeetingNotesTable = ("CREATE TABLE IF NOT EXISTS " + TABLE_RECENT_MEETING_NOTES + " ("
                        + COLUMN_RMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COLUMN_RMN_TITLE + " TEXT NOT NULL, "
                        + COLUMN_RMN_NOTES + " TEXT, "
                        + COLUMN_RMN_DATE + " TEXT)")
                db.execSQL(createRecentMeetingNotesTable)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (oldVersion < 21) {
            try {
                val createAppRatingsTable = ("CREATE TABLE IF NOT EXISTS " + TABLE_APP_RATINGS + " ("
                        + COLUMN_RATING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COLUMN_RATING_SCORE + " INTEGER NOT NULL, "
                        + COLUMN_RATING_FEEDBACK + " TEXT, "
                        + COLUMN_RATING_TIMESTAMP + " TEXT)")
                db.execSQL(createAppRatingsTable)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun seedDefaultNotes(db: SQLiteDatabase) {
        // Store seed bodies without date prefixes; date_text is the date source.
        val sampleNotes = listOf(
            Triple("Exam IMP Question", "What is UI/UX?", "08/01/26"),
            Triple("Aman Preparation", "Study preparation", "08/01/26"),
            Triple("Monthly Expense", "Monthly budget & bills", "08/01/26")
        )
        for (note in sampleNotes) {
            val values = ContentValues().apply {
                put(COLUMN_NOTE_TITLE, note.first)
                put(COLUMN_NOTE_SUBTITLE, note.second)
                put(COLUMN_NOTE_DATE, note.third)
            }
            db.insert(TABLE_NOTES, null, values)
        }
    }

    private fun seedDefaultYouTubeNotes(db: SQLiteDatabase) {
        // No dummy data seeded
    }

    private fun seedDefaultDocuments(db: SQLiteDatabase) {
        val sampleDocs = listOf(
            Triple("Resume", "12 MB • 12/01/16", "")
        )
        for (doc in sampleDocs) {
            val values = ContentValues().apply {
                put(COLUMN_DOC_TITLE, doc.first)
                put(COLUMN_DOC_DETAILS, doc.second)
                put(COLUMN_DOC_URI, doc.third)
            }
            db.insert(TABLE_DOCS, null, values)
        }
    }

    private fun seedDefaultImages(db: SQLiteDatabase) {
        val sampleImages = listOf(
            listOf("Exam IMP Question", "Sample note", "", "08/01/26   5 images"),
            listOf("Agman Preparation", "Sample note 2", "", "08/01/26   5 images")
        )
        for (img in sampleImages) {
            val values = ContentValues().apply {
                put(COLUMN_IMG_FOLDER, img[0])
                put(COLUMN_IMG_NOTE, img[1])
                put(COLUMN_IMG_URI, img[2])
                put(COLUMN_IMG_TIMESTAMP, img[3])
            }
            db.insert(TABLE_IMAGES, null, values)
        }
    }

    // USER PROFILE METHODS
    fun saveUserName(name: String) {
        try {
            val db = writableDatabase ?: return
            val values = ContentValues().apply {
                put(COLUMN_NAME, name.trim())
            }

            val cursor = db.rawQuery("SELECT $COLUMN_ID FROM $TABLE_USER LIMIT 1", null)
            if (cursor.moveToFirst()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                db.update(TABLE_USER, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
            } else {
                db.insert(TABLE_USER, null, values)
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getUserName(): String {
        return try {
            val db = readableDatabase ?: return ""
            var name = ""
            val cursor = db.rawQuery("SELECT $COLUMN_NAME FROM $TABLE_USER LIMIT 1", null)
            if (cursor.moveToFirst()) {
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
            }
            cursor.close()
            name
        } catch (e: Exception) {
            ""
        }
    }

    fun saveUserProfileImage(imageUri: String) {
        try {
            val db = writableDatabase ?: return
            try {
                db.execSQL("ALTER TABLE $TABLE_USER ADD COLUMN profile_image_uri TEXT")
            } catch (_: Exception) {}

            val values = ContentValues().apply {
                put("profile_image_uri", imageUri)
            }

            val cursor = db.rawQuery("SELECT $COLUMN_ID FROM $TABLE_USER LIMIT 1", null)
            if (cursor.moveToFirst()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                db.update(TABLE_USER, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
            } else {
                values.put(COLUMN_NAME, "Mikal jordan")
                db.insert(TABLE_USER, null, values)
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getUserProfileImage(): String {
        return try {
            val db = readableDatabase ?: return ""
            var uri = ""
            val cursor = db.rawQuery("SELECT * FROM $TABLE_USER LIMIT 1", null)
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex("profile_image_uri")
                if (idx != -1) {
                    uri = cursor.getString(idx) ?: ""
                }
            }
            cursor.close()
            uri
        } catch (e: Exception) {
            ""
        }
    }

    // NOTES Persistence Methods
    fun insertNote(title: String, subtitle: String = "", dateText: String = "08/01/26"): Long {
        return try {
            val db = writableDatabase ?: return -1L
            val values = ContentValues().apply {
                put(COLUMN_NOTE_TITLE, title.ifBlank { "Untitled Note" })
                // Keep note text verbatim; the date is stored in its own column.
                put(COLUMN_NOTE_SUBTITLE, subtitle)
                put(COLUMN_NOTE_DATE, dateText)
            }
            db.insert(TABLE_NOTES, null, values)
        } catch (e: Exception) {
            -1L
        }
    }

    fun updateNote(noteId: Int, title: String, subtitle: String, dateText: String = "08/01/26"): Int {
        return try {
            val db = writableDatabase ?: return -1
            val values = ContentValues().apply {
                put(COLUMN_NOTE_TITLE, title.ifBlank { "Untitled Note" })
                // Keep note text verbatim; the date is stored in its own column.
                put(COLUMN_NOTE_SUBTITLE, subtitle)
                put(COLUMN_NOTE_DATE, dateText)
            }
            if (noteId > 0) {
                db.update(TABLE_NOTES, values, "$COLUMN_NOTE_ID = ?", arrayOf(noteId.toString()))
            } else {
                db.update(TABLE_NOTES, values, "$COLUMN_NOTE_TITLE = ?", arrayOf(title))
            }
        } catch (e: Exception) {
            -1
        }
    }

    fun getAllNotes(): List<NoteModel> {
        val list = mutableListOf<NoteModel>()
        try {
            val db = readableDatabase ?: return list
            val cursor = db.rawQuery("SELECT * FROM $TABLE_NOTES ORDER BY $COLUMN_NOTE_ID DESC", null)
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID))
                    val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE))
                    val storedSubtitle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_SUBTITLE)) ?: ""
                    val dateText = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_DATE)) ?: ""
                    // Older rows included the date in subtitle; strip only a matching legacy prefix.
                    val subtitle = if (dateText.isBlank()) {
                        storedSubtitle
                    } else {
                        storedSubtitle.replaceFirst(Regex("^${Regex.escape(dateText)}\\s+"), "")
                    }
                    list.add(NoteModel(id, title, subtitle, dateText))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteNote(noteId: Int): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_NOTES, "$COLUMN_NOTE_ID = ?", arrayOf(noteId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    // YOUTUBE / URL NOTES Methods (Folder Name, Video Title, URL)
    fun insertYouTubeNote(folderName: String, videoTitle: String, url: String): Long {
        var result = -1L
        try {
            val db = writableDatabase ?: return -1L
            val values = ContentValues().apply {
                put(COLUMN_YT_FOLDER, folderName.ifBlank { "YouTube" })
                put(COLUMN_YT_VID_TITLE, videoTitle.ifBlank { "Video Title" })
                put(COLUMN_YT_URL, url.trim())
            }
            result = db.insert(TABLE_YOUTUBE, null, values)
            if (result == -1L) {
                db.execSQL("DROP TABLE IF EXISTS $TABLE_YOUTUBE")
                db.execSQL("CREATE TABLE $TABLE_YOUTUBE ($COLUMN_YT_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_YT_FOLDER TEXT NOT NULL, $COLUMN_YT_VID_TITLE TEXT NOT NULL, $COLUMN_YT_URL TEXT NOT NULL)")
                result = db.insert(TABLE_YOUTUBE, null, values)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    fun getAllYouTubeNotes(): List<YouTubeNoteModel> {
        val list = mutableListOf<YouTubeNoteModel>()
        try {
            val db = readableDatabase ?: return list
            var cursor: android.database.Cursor? = null
            try {
                cursor = db.rawQuery("SELECT * FROM $TABLE_YOUTUBE ORDER BY $COLUMN_YT_ID DESC", null)
            } catch (e: Exception) {
                val wDb = writableDatabase
                if (wDb != null) {
                    wDb.execSQL("DROP TABLE IF EXISTS $TABLE_YOUTUBE")
                    wDb.execSQL("CREATE TABLE $TABLE_YOUTUBE ($COLUMN_YT_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_YT_FOLDER TEXT NOT NULL, $COLUMN_YT_VID_TITLE TEXT NOT NULL, $COLUMN_YT_URL TEXT NOT NULL)")
                    cursor = db.rawQuery("SELECT * FROM $TABLE_YOUTUBE ORDER BY $COLUMN_YT_ID DESC", null)
                }
            }

            if (cursor != null && cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndex(COLUMN_YT_ID)
                val folderIdx = cursor.getColumnIndex(COLUMN_YT_FOLDER)
                val titleIdx = cursor.getColumnIndex(COLUMN_YT_VID_TITLE)
                val legacyTitleIdx = cursor.getColumnIndex("title")
                val urlIdx = cursor.getColumnIndex(COLUMN_YT_URL)

                do {
                    val id = if (idIdx != -1) cursor.getInt(idIdx) else 0
                    val folderName = if (folderIdx != -1) cursor.getString(folderIdx) ?: "YouTube" else "YouTube"
                    val videoTitle = if (titleIdx != -1) {
                        cursor.getString(titleIdx) ?: "Video Title"
                    } else if (legacyTitleIdx != -1) {
                        cursor.getString(legacyTitleIdx) ?: "Video Title"
                    } else "Video Title"
                    val url = if (urlIdx != -1) cursor.getString(urlIdx) ?: "" else ""

                    list.add(YouTubeNoteModel(id, folderName, videoTitle, url))
                } while (cursor.moveToNext())
                cursor.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteYouTubeNote(ytId: Int): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_YOUTUBE, "$COLUMN_YT_ID = ?", arrayOf(ytId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    fun deleteYouTubeNotesByFolder(folderName: String): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_YOUTUBE, "$COLUMN_YT_FOLDER = ?", arrayOf(folderName))
        } catch (e: Exception) {
            -1
        }
    }

    // DOCUMENTS Methods
    fun insertDocument(title: String, details: String = "2.4 MB • 12 Pages", fileUri: String = ""): Long {
        return try {
            val db = writableDatabase ?: return -1L
            val values = ContentValues().apply {
                put(COLUMN_DOC_TITLE, title.ifBlank { "Project Proposal.pdf" })
                put(COLUMN_DOC_DETAILS, details)
                put(COLUMN_DOC_URI, fileUri)
            }
            db.insert(TABLE_DOCS, null, values)
        } catch (e: Exception) {
            -1L
        }
    }

    fun getAllDocuments(): List<DocumentModel> {
        val list = mutableListOf<DocumentModel>()
        try {
            val db = readableDatabase ?: return list
            val cursor = db.rawQuery("SELECT * FROM $TABLE_DOCS ORDER BY $COLUMN_DOC_ID DESC", null)
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DOC_ID))
                    val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOC_TITLE))
                    val details = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOC_DETAILS)) ?: "12 MB • 12/01/16"
                    val fileUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOC_URI)) ?: ""
                    list.add(DocumentModel(id, title, details, fileUri))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteDocument(docId: Int): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_DOCS, "$COLUMN_DOC_ID = ?", arrayOf(docId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    // AUDIO FILES Methods
    fun insertAudioFile(
        title: String,
        duration: String = "12 : 45 s",
        timestamp: String = "Today • 9:58 pm",
        fileUri: String = "",
        type: String = "upload"
    ): Long {
        return try {
            val db = writableDatabase ?: return -1L
            val values = ContentValues().apply {
                put(COLUMN_AUDIO_TITLE, title.ifBlank { "Voice Recording" })
                put(COLUMN_AUDIO_DURATION, duration)
                put(COLUMN_AUDIO_TIMESTAMP, timestamp)
                put(COLUMN_AUDIO_URI, fileUri)
                put(COLUMN_AUDIO_TYPE, type)
            }
            db.insert(TABLE_AUDIO, null, values)
        } catch (e: Exception) {
            -1L
        }
    }

    fun getAllAudioFiles(type: String? = null): List<AudioFileModel> {
        val list = mutableListOf<AudioFileModel>()
        try {
            val db = readableDatabase ?: return list
            val cursor = if (type.isNullOrBlank()) {
                db.rawQuery("SELECT * FROM $TABLE_AUDIO ORDER BY $COLUMN_AUDIO_ID DESC", null)
            } else {
                db.rawQuery("SELECT * FROM $TABLE_AUDIO WHERE $COLUMN_AUDIO_TYPE = ? ORDER BY $COLUMN_AUDIO_ID DESC", arrayOf(type))
            }
            if (cursor.moveToFirst()) {
                val idIndex = cursor.getColumnIndexOrThrow(COLUMN_AUDIO_ID)
                val titleIndex = cursor.getColumnIndexOrThrow(COLUMN_AUDIO_TITLE)
                val durationIndex = cursor.getColumnIndexOrThrow(COLUMN_AUDIO_DURATION)
                val timestampIndex = cursor.getColumnIndexOrThrow(COLUMN_AUDIO_TIMESTAMP)
                val uriIndex = cursor.getColumnIndexOrThrow(COLUMN_AUDIO_URI)
                val typeIndex = cursor.getColumnIndex(COLUMN_AUDIO_TYPE)
                do {
                    val id = cursor.getInt(idIndex)
                    val title = cursor.getString(titleIndex)
                    val duration = cursor.getString(durationIndex) ?: "12 : 45 s"
                    val timestamp = cursor.getString(timestampIndex) ?: "Today"
                    val fileUri = cursor.getString(uriIndex) ?: ""
                    val fileType = if (typeIndex != -1) cursor.getString(typeIndex) ?: "upload" else "upload"
                    list.add(AudioFileModel(id, title, duration, timestamp, fileUri, fileType))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteAudioFile(audioId: Int): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_AUDIO, "$COLUMN_AUDIO_ID = ?", arrayOf(audioId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    fun updateAudioFileTitle(audioId: Int, newTitle: String): Int {
        return try {
            val db = writableDatabase ?: return -1
            val values = ContentValues().apply {
                put(COLUMN_AUDIO_TITLE, newTitle.ifBlank { "Voice Recording" })
            }
            db.update(TABLE_AUDIO, values, "$COLUMN_AUDIO_ID = ?", arrayOf(audioId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    // IMAGES Methods
    fun insertImage(folderName: String, note: String, imageUri: String, timestamp: String = "08/01/26   1 images"): Long {
        return try {
            val db = writableDatabase ?: return -1L
            val values = ContentValues().apply {
                put(COLUMN_IMG_FOLDER, folderName.ifBlank { "Exam IMP Question" })
                put(COLUMN_IMG_NOTE, note)
                put(COLUMN_IMG_URI, imageUri)
                put(COLUMN_IMG_TIMESTAMP, timestamp)
            }
            db.insert(TABLE_IMAGES, null, values)
        } catch (e: Exception) {
            -1L
        }
    }

    fun getAllImages(): List<ImageModel> {
        val list = mutableListOf<ImageModel>()
        try {
            val db = readableDatabase ?: return list
            val cursor = db.rawQuery("SELECT * FROM $TABLE_IMAGES ORDER BY $COLUMN_IMG_ID DESC", null)
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IMG_ID))
                    val folderName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMG_FOLDER))
                    val note = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMG_NOTE)) ?: ""
                    val imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMG_URI)) ?: ""
                    val timestamp = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMG_TIMESTAMP)) ?: "08/01/26   1 images"
                    list.add(ImageModel(id, folderName, note, imageUri, timestamp))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteImage(imgId: Int): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_IMAGES, "$COLUMN_IMG_ID = ?", arrayOf(imgId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    fun deleteImagesByFolder(folderName: String): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_IMAGES, "$COLUMN_IMG_FOLDER = ?", arrayOf(folderName))
        } catch (e: Exception) {
            -1
        }
    }

    // SCHEDULED MEETINGS Methods
    fun insertScheduledMeeting(meetingName: String, dateText: String, timeSlot: String, keyHighlights: String, meetingUrl: String = ""): Long {
        return try {
            val db = writableDatabase ?: return -1L
            try {
                db.execSQL("ALTER TABLE $TABLE_SCHEDULED_MEETINGS ADD COLUMN meeting_url TEXT")
            } catch (_: Exception) {}

            val values = ContentValues().apply {
                put(COLUMN_SM_NAME, meetingName.ifBlank { "Meeting" })
                put(COLUMN_SM_DATE, dateText)
                put(COLUMN_SM_SLOT, timeSlot)
                put(COLUMN_SM_HIGHLIGHTS, keyHighlights)
                put("meeting_url", meetingUrl.trim())
            }
            db.insert(TABLE_SCHEDULED_MEETINGS, null, values)
        } catch (e: Exception) {
            -1L
        }
    }

    fun getAllScheduledMeetings(): List<ScheduledMeetingModel> {
        val list = mutableListOf<ScheduledMeetingModel>()
        try {
            val db = readableDatabase ?: return list
            val cursor = db.rawQuery("SELECT * FROM $TABLE_SCHEDULED_MEETINGS ORDER BY $COLUMN_SM_ID DESC", null)
            if (cursor.moveToFirst()) {
                val idIndex = cursor.getColumnIndex(COLUMN_SM_ID)
                val nameIndex = cursor.getColumnIndex(COLUMN_SM_NAME)
                val dateIndex = cursor.getColumnIndex(COLUMN_SM_DATE)
                val slotIndex = cursor.getColumnIndex(COLUMN_SM_SLOT)
                val highlightsIndex = cursor.getColumnIndex(COLUMN_SM_HIGHLIGHTS)
                val urlIndex = cursor.getColumnIndex("meeting_url")
                do {
                    val id = if (idIndex != -1) cursor.getInt(idIndex) else 0
                    val name = if (nameIndex != -1) cursor.getString(nameIndex) ?: "Meeting" else "Meeting"
                    val date = if (dateIndex != -1) cursor.getString(dateIndex) ?: "June 14, 2026" else "June 14, 2026"
                    val slot = if (slotIndex != -1) cursor.getString(slotIndex) ?: "9:00 AM" else "9:00 AM"
                    val highlights = if (highlightsIndex != -1) cursor.getString(highlightsIndex) ?: "" else ""
                    val url = if (urlIndex != -1) cursor.getString(urlIndex) ?: "" else ""
                    list.add(ScheduledMeetingModel(id, name, date, slot, highlights, url))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteScheduledMeeting(meetingId: Int): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_SCHEDULED_MEETINGS, "$COLUMN_SM_ID = ?", arrayOf(meetingId.toString()))
        } catch (_: Exception) {
            -1
        }
    }

    // RECENT MEETING NOTES Methods
    fun insertRecentMeetingNote(title: String, notes: String, dateText: String = ""): Long {
        return try {
            val db = writableDatabase ?: return -1L
            val values = ContentValues().apply {
                put(COLUMN_RMN_TITLE, title.ifBlank { "Untitled Meeting Note" })
                put(COLUMN_RMN_NOTES, notes)
                put(COLUMN_RMN_DATE, dateText)
            }
            db.insert(TABLE_RECENT_MEETING_NOTES, null, values)
        } catch (e: Exception) {
            -1L
        }
    }

    fun updateRecentMeetingNote(noteId: Int, title: String, notes: String, dateText: String = ""): Int {
        return try {
            val db = writableDatabase ?: return -1
            val values = ContentValues().apply {
                put(COLUMN_RMN_TITLE, title.ifBlank { "Untitled Meeting Note" })
                put(COLUMN_RMN_NOTES, notes)
                put(COLUMN_RMN_DATE, dateText)
            }
            db.update(TABLE_RECENT_MEETING_NOTES, values, "$COLUMN_RMN_ID = ?", arrayOf(noteId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    fun getAllRecentMeetingNotes(): List<RecentMeetingNoteModel> {
        val list = mutableListOf<RecentMeetingNoteModel>()
        try {
            val db = readableDatabase ?: return list
            val cursor = db.rawQuery("SELECT * FROM $TABLE_RECENT_MEETING_NOTES ORDER BY $COLUMN_RMN_ID DESC", null)
            if (cursor.moveToFirst()) {
                val idCol = cursor.getColumnIndexOrThrow(COLUMN_RMN_ID)
                val titleCol = cursor.getColumnIndexOrThrow(COLUMN_RMN_TITLE)
                val notesCol = cursor.getColumnIndexOrThrow(COLUMN_RMN_NOTES)
                val dateCol = cursor.getColumnIndexOrThrow(COLUMN_RMN_DATE)
                do {
                    val id = cursor.getInt(idCol)
                    val title = cursor.getString(titleCol) ?: ""
                    val notes = cursor.getString(notesCol) ?: ""
                    val dateText = cursor.getString(dateCol) ?: ""
                    list.add(RecentMeetingNoteModel(id, title, notes, dateText))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteRecentMeetingNote(noteId: Int): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_RECENT_MEETING_NOTES, "$COLUMN_RMN_ID = ?", arrayOf(noteId.toString()))
        } catch (e: Exception) {
            -1
        }
    }

    fun updateRecentMeetingNoteTitle(oldTitle: String, newTitle: String): Int {
        return try {
            val db = writableDatabase ?: return -1
            val values = ContentValues().apply {
                put(COLUMN_RMN_TITLE, newTitle.ifBlank { "Untitled Meeting Note" })
            }
            db.update(TABLE_RECENT_MEETING_NOTES, values, "$COLUMN_RMN_TITLE = ?", arrayOf(oldTitle))
        } catch (e: Exception) {
            -1
        }
    }

    fun deleteRecentMeetingNoteByTitle(title: String): Int {
        return try {
            val db = writableDatabase ?: return -1
            db.delete(TABLE_RECENT_MEETING_NOTES, "$COLUMN_RMN_TITLE = ?", arrayOf(title))
        } catch (e: Exception) {
            -1
        }
    }

    // APP RATING METHODS
    fun insertAppRating(rating: Int, feedback: String = "", timestamp: String = ""): Long {
        return try {
            val db = writableDatabase ?: return -1L
            val values = ContentValues().apply {
                put(COLUMN_RATING_SCORE, rating.coerceIn(1, 5))
                put(COLUMN_RATING_FEEDBACK, feedback.trim())
                put(COLUMN_RATING_TIMESTAMP, timestamp)
            }
            db.insert(TABLE_APP_RATINGS, null, values)
        } catch (e: Exception) {
            -1L
        }
    }

    fun getLatestAppRating(): AppRatingModel? {
        try {
            val db = readableDatabase ?: return null
            val cursor = db.rawQuery("SELECT * FROM $TABLE_APP_RATINGS ORDER BY $COLUMN_RATING_ID DESC LIMIT 1", null)
            if (cursor.moveToFirst()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RATING_ID))
                val score = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RATING_SCORE))
                val feedback = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RATING_FEEDBACK)) ?: ""
                val timestamp = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RATING_TIMESTAMP)) ?: ""
                cursor.close()
                return AppRatingModel(id, score, feedback, timestamp)
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun getAllAppRatings(): List<AppRatingModel> {
        val list = mutableListOf<AppRatingModel>()
        try {
            val db = readableDatabase ?: return list
            val cursor = db.rawQuery("SELECT * FROM $TABLE_APP_RATINGS ORDER BY $COLUMN_RATING_ID DESC", null)
            if (cursor.moveToFirst()) {
                val idCol = cursor.getColumnIndexOrThrow(COLUMN_RATING_ID)
                val scoreCol = cursor.getColumnIndexOrThrow(COLUMN_RATING_SCORE)
                val feedbackCol = cursor.getColumnIndexOrThrow(COLUMN_RATING_FEEDBACK)
                val timeCol = cursor.getColumnIndexOrThrow(COLUMN_RATING_TIMESTAMP)
                do {
                    val id = cursor.getInt(idCol)
                    val score = cursor.getInt(scoreCol)
                    val feedback = cursor.getString(feedbackCol) ?: ""
                    val timestamp = cursor.getString(timeCol) ?: ""
                    list.add(AppRatingModel(id, score, feedback, timestamp))
                } while (cursor.moveToNext())
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}


