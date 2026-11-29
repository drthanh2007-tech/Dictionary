package com.leximemo.dict.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.leximemo.dict.model.Collocation
import com.leximemo.dict.model.ExampleSentence
import com.leximemo.dict.model.ReviewItem
import com.leximemo.dict.model.StudyCard
import com.leximemo.dict.model.StudyStats
import com.leximemo.dict.model.WordEntry
import com.leximemo.dict.model.WordSense
import org.json.JSONArray
import org.json.JSONObject

class DictionaryDatabaseHelper(
    private val context: Context
) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "leximemo_offline.db"
        private const val DB_VERSION = 1

        private const val TABLE_WORDS = "words"
        private const val TABLE_CARDS = "study_cards"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_WORDS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                word TEXT NOT NULL,
                lower_word TEXT NOT NULL UNIQUE,
                ipa_uk TEXT NOT NULL,
                ipa_us TEXT NOT NULL,
                cefr TEXT NOT NULL,
                topic TEXT NOT NULL,
                illustration_key TEXT NOT NULL,
                custom_image_uri TEXT,
                search_text TEXT NOT NULL,
                json_payload TEXT NOT NULL,
                lookup_count INTEGER NOT NULL DEFAULT 0,
                last_looked_up_at INTEGER NOT NULL DEFAULT 0,
                is_saved INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_words_lower ON $TABLE_WORDS(lower_word)")
        db.execSQL("CREATE INDEX idx_words_topic ON $TABLE_WORDS(topic)")
        db.execSQL("CREATE INDEX idx_words_saved ON $TABLE_WORDS(is_saved)")

        db.execSQL(
            """
            CREATE TABLE $TABLE_CARDS (
                word_id INTEGER PRIMARY KEY,
                stability REAL NOT NULL DEFAULT 1.0,
                difficulty REAL NOT NULL DEFAULT 5.0,
                interval_days REAL NOT NULL DEFAULT 0.0,
                repetitions INTEGER NOT NULL DEFAULT 0,
                lapses INTEGER NOT NULL DEFAULT 0,
                next_review_at INTEGER NOT NULL DEFAULT 0,
                last_reviewed_at INTEGER NOT NULL DEFAULT 0,
                total_reviews INTEGER NOT NULL DEFAULT 0,
                correct_reviews INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(word_id) REFERENCES $TABLE_WORDS(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_cards_next_review ON $TABLE_CARDS(next_review_at)")

        seedInitialDictionary(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CARDS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORDS")
        onCreate(db)
    }

    private fun seedInitialDictionary(db: SQLiteDatabase) {
        val jsonText = context.assets.open("dictionary_seed.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val array = JSONArray(jsonText)
        db.beginTransaction()
        try {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                insertWordObject(db, obj)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertWordObject(db: SQLiteDatabase, obj: JSONObject): Long {
        val word = obj.getString("word").trim()
        val lower = word.lowercase()
        val ipaUk = obj.optString("ipaUk", "")
        val ipaUs = obj.optString("ipaUs", ipaUk)
        val cefr = obj.optString("cefr", "B1")
        val topic = obj.optString("topic", "Đời sống")
        val illustrationKey = obj.optString("illustrationKey", "book")

        val searchBuilder = StringBuilder(lower).append(" ").append(topic.lowercase())
        val senses = obj.optJSONArray("senses") ?: JSONArray()
        for (s in 0 until senses.length()) {
            val senseObj = senses.getJSONObject(s)
            searchBuilder.append(" ")
                .append(senseObj.optString("pos", "").lowercase())
                .append(" ")
                .append(senseObj.optString("vietnameseMeaning", "").lowercase())
                .append(" ")
                .append(senseObj.optString("englishGloss", "").lowercase())
        }
        val collocations = obj.optJSONArray("collocations") ?: JSONArray()
        for (c in 0 until collocations.length()) {
            val colObj = collocations.getJSONObject(c)
            searchBuilder.append(" ")
                .append(colObj.optString("phrase", "").lowercase())
                .append(" ")
                .append(colObj.optString("meaning", "").lowercase())
        }

        val values = ContentValues().apply {
            put("word", word)
            put("lower_word", lower)
            put("ipa_uk", ipaUk)
            put("ipa_us", ipaUs)
            put("cefr", cefr)
            put("topic", topic)
            put("illustration_key", illustrationKey)
            put("search_text", searchBuilder.toString())
            put("json_payload", obj.toString())
        }
        return db.insertWithOnConflict(TABLE_WORDS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun searchWords(query: String, topicFilter: String? = null, posFilter: String? = null): List<WordEntry> {
        val db = readableDatabase
        val trimmed = query.trim().lowercase()
        val whereClauses = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (trimmed.isNotEmpty()) {
            whereClauses.add("(lower_word LIKE ? OR search_text LIKE ?)")
            args.add("%$trimmed%")
            args.add("%$trimmed%")
        }
        if (!topicFilter.isNullOrBlank() && topicFilter != "Tất cả") {
            whereClauses.add("topic = ?")
            args.add(topicFilter)
        }
        if (!posFilter.isNullOrBlank() && posFilter != "Tất cả") {
            whereClauses.add("search_text LIKE ?")
            args.add("%${posFilter.lowercase()}%")
        }

        val whereSql = if (whereClauses.isEmpty()) "" else "WHERE " + whereClauses.joinToString(" AND ")
        val orderSql = if (trimmed.isNotEmpty()) {
            "ORDER BY CASE WHEN lower_word = ? THEN 0 WHEN lower_word LIKE ? THEN 1 ELSE 2 END, lower_word ASC"
        } else {
            "ORDER BY lower_word ASC"
        }
        if (trimmed.isNotEmpty()) {
            args.add(trimmed)
            args.add("$trimmed%")
        }

        val sql = "SELECT * FROM $TABLE_WORDS $whereSql $orderSql LIMIT 100"
        val results = mutableListOf<WordEntry>()
        db.rawQuery(sql, args.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) {
                results.add(cursorToWordEntry(cursor))
            }
        }
        return results
    }

    fun getAllTopics(): List<String> {
        val topics = mutableListOf("Tất cả")
        readableDatabase.rawQuery("SELECT DISTINCT topic FROM $TABLE_WORDS ORDER BY topic ASC", null).use { c ->
            while (c.moveToNext()) {
                topics.add(c.getString(0))
            }
        }
        return topics
    }

    fun getWordById(id: Long): WordEntry? {
        readableDatabase.rawQuery("SELECT * FROM $TABLE_WORDS WHERE id = ?", arrayOf(id.toString())).use { c ->
            return if (c.moveToFirst()) cursorToWordEntry(c) else null
        }
    }

    fun getWordByExactText(wordText: String): WordEntry? {
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_WORDS WHERE lower_word = ?",
            arrayOf(wordText.trim().lowercase())
        ).use { c ->
            return if (c.moveToFirst()) cursorToWordEntry(c) else null
        }
    }

    fun recordLookup(wordId: Long): WordEntry? {
        val now = System.currentTimeMillis()
        writableDatabase.execSQL(
            "UPDATE $TABLE_WORDS SET lookup_count = lookup_count + 1, last_looked_up_at = ? WHERE id = ?",
            arrayOf(now, wordId)
        )
        return getWordById(wordId)
    }

    fun setSaved(wordId: Long, saved: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply { put("is_saved", if (saved) 1 else 0) }
        db.update(TABLE_WORDS, values, "id = ?", arrayOf(wordId.toString()))
        if (saved) {
            ensureStudyCardExists(db, wordId)
        }
    }

    fun updateCustomImageUri(wordId: Long, uri: String?) {
        val values = ContentValues().apply { put("custom_image_uri", uri) }
        writableDatabase.update(TABLE_WORDS, values, "id = ?", arrayOf(wordId.toString()))
    }

    private fun ensureStudyCardExists(db: SQLiteDatabase, wordId: Long) {
        val values = ContentValues().apply {
            put("word_id", wordId)
            put("stability", 1.0)
            put("difficulty", 5.0)
            put("interval_days", 0.0)
            put("repetitions", 0)
            put("lapses", 0)
            put("next_review_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict(TABLE_CARDS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun saveCardProgress(card: StudyCard) {
        val values = ContentValues().apply {
            put("word_id", card.wordId)
            put("stability", card.stability)
            put("difficulty", card.difficulty)
            put("interval_days", card.intervalDays)
            put("repetitions", card.repetitions)
            put("lapses", card.lapses)
            put("next_review_at", card.nextReviewAt)
            put("last_reviewed_at", card.lastReviewedAt)
            put("total_reviews", card.totalReviews)
            put("correct_reviews", card.correctReviews)
        }
        writableDatabase.insertWithOnConflict(TABLE_CARDS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getDueReviewItems(includeAllSavedFallback: Boolean = false): List<ReviewItem> {
        val now = System.currentTimeMillis()
        val sql = if (includeAllSavedFallback) {
            """
            SELECT w.*, c.stability, c.difficulty, c.interval_days, c.repetitions, c.lapses,
                   c.next_review_at, c.last_reviewed_at, c.total_reviews, c.correct_reviews
            FROM $TABLE_WORDS w
            INNER JOIN $TABLE_CARDS c ON w.id = c.word_id
            WHERE w.is_saved = 1
            ORDER BY c.next_review_at ASC
            LIMIT 40
            """.trimIndent()
        } else {
            """
            SELECT w.*, c.stability, c.difficulty, c.interval_days, c.repetitions, c.lapses,
                   c.next_review_at, c.last_reviewed_at, c.total_reviews, c.correct_reviews
            FROM $TABLE_WORDS w
            INNER JOIN $TABLE_CARDS c ON w.id = c.word_id
            WHERE w.is_saved = 1 AND c.next_review_at <= ?
            ORDER BY c.next_review_at ASC
            LIMIT 40
            """.trimIndent()
        }
        val args = if (includeAllSavedFallback) emptyArray() else arrayOf(now.toString())
        val list = mutableListOf<ReviewItem>()
        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                val word = cursorToWordEntry(c)
                val card = StudyCard(
                    wordId = word.id,
                    stability = c.getDouble(c.getColumnIndexOrThrow("stability")),
                    difficulty = c.getDouble(c.getColumnIndexOrThrow("difficulty")),
                    intervalDays = c.getDouble(c.getColumnIndexOrThrow("interval_days")),
                    repetitions = c.getInt(c.getColumnIndexOrThrow("repetitions")),
                    lapses = c.getInt(c.getColumnIndexOrThrow("lapses")),
                    nextReviewAt = c.getLong(c.getColumnIndexOrThrow("next_review_at")),
                    lastReviewedAt = c.getLong(c.getColumnIndexOrThrow("last_reviewed_at")),
                    totalReviews = c.getInt(c.getColumnIndexOrThrow("total_reviews")),
                    correctReviews = c.getInt(c.getColumnIndexOrThrow("correct_reviews"))
                )
                list.add(ReviewItem(word, card))
            }
        }
        return list
    }

    fun getSavedWords(): List<WordEntry> {
        val list = mutableListOf<WordEntry>()
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_WORDS WHERE is_saved = 1 ORDER BY last_looked_up_at DESC, lower_word ASC",
            null
        ).use { c ->
            while (c.moveToNext()) list.add(cursorToWordEntry(c))
        }
        return list
    }

    fun getRecentWords(): List<WordEntry> {
        val list = mutableListOf<WordEntry>()
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_WORDS WHERE lookup_count > 0 ORDER BY last_looked_up_at DESC LIMIT 50",
            null
        ).use { c ->
            while (c.moveToNext()) list.add(cursorToWordEntry(c))
        }
        return list
    }

    fun addCustomWord(
        word: String,
        ipa: String,
        pos: String,
        vietnameseMeaning: String,
        exampleEn: String,
        exampleVi: String,
        collocationPhrase: String,
        collocationMeaning: String,
        topic: String = "Tự thêm"
    ): Long {
        val senseObj = JSONObject().apply {
            put("pos", pos.ifBlank { "Danh từ" })
            put("vietnameseMeaning", vietnameseMeaning.trim())
            put("englishGloss", "")
            put("nuanceNote", "Từ bạn tự thêm vào sổ")
            val exArr = JSONArray()
            if (exampleEn.isNotBlank()) {
                exArr.put(JSONObject().apply {
                    put("en", exampleEn.trim())
                    put("vi", exampleVi.trim())
                })
            }
            put("examples", exArr)
        }
        val colArr = JSONArray()
        if (collocationPhrase.isNotBlank()) {
            colArr.put(JSONObject().apply {
                put("phrase", collocationPhrase.trim())
                put("meaning", collocationMeaning.trim())
                put("example", "")
            })
        }
        val root = JSONObject().apply {
            put("word", word.trim())
            put("ipaUk", ipa.ifBlank { "/.../" })
            put("ipaUs", ipa.ifBlank { "/.../" })
            put("cefr", "Cá nhân")
            put("topic", topic)
            put("illustrationKey", "book")
            put("wordFamily", JSONArray())
            put("synonyms", JSONArray())
            put("senses", JSONArray().put(senseObj))
            put("collocations", colArr)
        }
        val db = writableDatabase
        val id = insertWordObject(db, root)
        if (id > 0) {
            setSaved(id, true)
            recordLookup(id)
        }
        return id
    }

    fun getStudyStats(): StudyStats {
        val db = readableDatabase
        val now = System.currentTimeMillis()
        var totalWords = 0
        var savedWords = 0
        var dueToday = 0
        var mastered = 0
        var totalReviews = 0
        var correctReviews = 0

        db.rawQuery("SELECT COUNT(*), SUM(CASE WHEN is_saved = 1 THEN 1 ELSE 0 END) FROM $TABLE_WORDS", null).use { c ->
            if (c.moveToFirst()) {
                totalWords = c.getInt(0)
                savedWords = c.getInt(1)
            }
        }
        db.rawQuery(
            """
            SELECT
                SUM(CASE WHEN c.next_review_at <= ? THEN 1 ELSE 0 END),
                SUM(CASE WHEN c.interval_days >= 14.0 THEN 1 ELSE 0 END),
                SUM(c.total_reviews),
                SUM(c.correct_reviews)
            FROM $TABLE_CARDS c
            INNER JOIN $TABLE_WORDS w ON w.id = c.word_id
            WHERE w.is_saved = 1
            """.trimIndent(),
            arrayOf(now.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                dueToday = c.getInt(0)
                mastered = c.getInt(1)
                totalReviews = c.getInt(2)
                correctReviews = c.getInt(3)
            }
        }

        val retention = if (totalReviews > 0) ((correctReviews * 100.0) / totalReviews).toInt() else 100
        return StudyStats(
            totalDictionaryWords = totalWords,
            savedWords = savedWords,
            dueToday = dueToday,
            masteredWords = mastered,
            totalReviews = totalReviews,
            retentionPercent = retention
        )
    }

    private fun cursorToWordEntry(c: Cursor): WordEntry {
        val id = c.getLong(c.getColumnIndexOrThrow("id"))
        val payload = JSONObject(c.getString(c.getColumnIndexOrThrow("json_payload")))

        val senses = mutableListOf<WordSense>()
        val sensesArr = payload.optJSONArray("senses") ?: JSONArray()
        for (i in 0 until sensesArr.length()) {
            val s = sensesArr.getJSONObject(i)
            val examples = mutableListOf<ExampleSentence>()
            val exArr = s.optJSONArray("examples") ?: JSONArray()
            for (j in 0 until exArr.length()) {
                val ex = exArr.getJSONObject(j)
                examples.add(ExampleSentence(ex.optString("en", ""), ex.optString("vi", "")))
            }
            senses.add(
                WordSense(
                    pos = s.optString("pos", ""),
                    vietnameseMeaning = s.optString("vietnameseMeaning", ""),
                    englishGloss = s.optString("englishGloss", ""),
                    nuanceNote = s.optString("nuanceNote", ""),
                    examples = examples
                )
            )
        }

        val collocations = mutableListOf<Collocation>()
        val colArr = payload.optJSONArray("collocations") ?: JSONArray()
        for (i in 0 until colArr.length()) {
            val col = colArr.getJSONObject(i)
            collocations.add(
                Collocation(
                    phrase = col.optString("phrase", ""),
                    meaning = col.optString("meaning", ""),
                    example = col.optString("example", "")
                )
            )
        }

        val wordFamily = mutableListOf<String>()
        val wfArr = payload.optJSONArray("wordFamily") ?: JSONArray()
        for (i in 0 until wfArr.length()) wordFamily.add(wfArr.getString(i))

        val synonyms = mutableListOf<String>()
        val synArr = payload.optJSONArray("synonyms") ?: JSONArray()
        for (i in 0 until synArr.length()) synonyms.add(synArr.getString(i))

        return WordEntry(
            id = id,
            word = c.getString(c.getColumnIndexOrThrow("word")),
            ipaUk = c.getString(c.getColumnIndexOrThrow("ipa_uk")),
            ipaUs = c.getString(c.getColumnIndexOrThrow("ipa_us")),
            cefr = c.getString(c.getColumnIndexOrThrow("cefr")),
            topic = c.getString(c.getColumnIndexOrThrow("topic")),
            illustrationKey = c.getString(c.getColumnIndexOrThrow("illustration_key")),
            customImageUri = c.getString(c.getColumnIndexOrThrow("custom_image_uri")),
            wordFamily = wordFamily,
            synonyms = synonyms,
            senses = senses,
            collocations = collocations,
            lookupCount = c.getInt(c.getColumnIndexOrThrow("lookup_count")),
            lastLookedUpAt = c.getLong(c.getColumnIndexOrThrow("last_looked_up_at")),
            isSaved = c.getInt(c.getColumnIndexOrThrow("is_saved")) == 1
        )
    }
}
