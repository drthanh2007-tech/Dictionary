package com.leximemo.dict.model

data class ExampleSentence(
    val en: String,
    val vi: String
)

data class WordSense(
    val pos: String,
    val vietnameseMeaning: String,
    val englishGloss: String,
    val nuanceNote: String = "",
    val examples: List<ExampleSentence> = emptyList()
)

data class Collocation(
    val phrase: String,
    val meaning: String,
    val example: String
)

data class WordEntry(
    val id: Long = 0L,
    val word: String,
    val ipaUk: String,
    val ipaUs: String,
    val cefr: String,
    val topic: String,
    val illustrationKey: String,
    val customImageUri: String? = null,
    val wordFamily: List<String> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val senses: List<WordSense> = emptyList(),
    val collocations: List<Collocation> = emptyList(),
    val lookupCount: Int = 0,
    val lastLookedUpAt: Long = 0L,
    val isSaved: Boolean = false
) {
    val primaryMeaning: String
        get() = senses.firstOrNull()?.vietnameseMeaning ?: ""

    val partsOfSpeech: List<String>
        get() = senses.map { it.pos }.distinct()
}

data class StudyCard(
    val wordId: Long,
    val stability: Double = 1.0,
    val difficulty: Double = 5.0,
    val intervalDays: Double = 0.0,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val nextReviewAt: Long = 0L,
    val lastReviewedAt: Long = 0L,
    val totalReviews: Int = 0,
    val correctReviews: Int = 0
)

data class ReviewItem(
    val word: WordEntry,
    val card: StudyCard
)

enum class ReviewRating(val labelVi: String, val quality: Int) {
    AGAIN("Quên", 1),
    HARD("Khó", 2),
    GOOD("Nhớ tốt", 3),
    EASY("Rất dễ", 4)
}

enum class ReviewMode(val titleVi: String) {
    FLASHCARD("Thẻ ngữ cảnh"),
    CLOZE("Điền vào câu"),
    AUDIO("Nghe & Nhớ")
}

enum class VoiceAccent(val label: String) {
    UK("UK"),
    US("US")
}

data class StudyStats(
    val totalDictionaryWords: Int = 0,
    val savedWords: Int = 0,
    val dueToday: Int = 0,
    val masteredWords: Int = 0,
    val totalReviews: Int = 0,
    val retentionPercent: Int = 0
)
