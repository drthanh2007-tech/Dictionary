package com.leximemo.dict

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.leximemo.dict.audio.OfflineSpeechManager
import com.leximemo.dict.data.DictionaryDatabaseHelper
import com.leximemo.dict.domain.SpacedRepetitionEngine
import com.leximemo.dict.model.WordEntry
import com.leximemo.dict.ui.screens.NotebookScreen
import com.leximemo.dict.ui.screens.ProgressScreen
import com.leximemo.dict.ui.screens.ReviewScreen
import com.leximemo.dict.ui.screens.SearchScreen
import com.leximemo.dict.ui.screens.WordDetailScreen
import com.leximemo.dict.ui.theme.LexiMemoTheme

class MainActivity : ComponentActivity() {

    private lateinit var dbHelper: DictionaryDatabaseHelper
    private lateinit var speechManager: OfflineSpeechManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DictionaryDatabaseHelper(this)
        speechManager = OfflineSpeechManager(this)

        setContent {
            LexiMemoTheme {
                LexiMemoApp(
                    dbHelper = dbHelper,
                    speechManager = speechManager
                )
            }
        }
    }

    override fun onDestroy() {
        speechManager.shutdown()
        dbHelper.close()
        super.onDestroy()
    }
}

@Composable
private fun LexiMemoApp(
    dbHelper: DictionaryDatabaseHelper,
    speechManager: OfflineSpeechManager
) {
    val context = LocalContext.current
    var currentTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("Tất cả") }
    var selectedPos by remember { mutableStateOf("Tất cả") }
    var selectedWord by remember { mutableStateOf<WordEntry?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var practiceAllMode by remember { mutableStateOf(false) }

    val topics = remember(refreshTick) { dbHelper.getAllTopics() }
    val searchResults = remember(searchQuery, selectedTopic, selectedPos, refreshTick) {
        dbHelper.searchWords(searchQuery, selectedTopic, selectedPos)
    }
    val savedWords = remember(refreshTick) { dbHelper.getSavedWords() }
    val recentWords = remember(refreshTick) { dbHelper.getRecentWords() }
    val reviewQueue = remember(refreshTick, practiceAllMode) {
        dbHelper.getDueReviewItems(includeAllSavedFallback = practiceAllMode)
    }
    val stats = remember(refreshTick) { dbHelper.getStudyStats() }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val active = selectedWord
        if (uri != null && active != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            dbHelper.updateCustomImageUri(active.id, uri.toString())
            selectedWord = dbHelper.getWordById(active.id)
            refreshTick++
        }
    }

    val activeWord = selectedWord
    if (activeWord != null) {
        WordDetailScreen(
            entry = activeWord,
            onBack = { selectedWord = null },
            onSpeak = { text, accent, slow -> speechManager.speak(text, accent, slow) },
            onToggleSave = {
                dbHelper.setSaved(activeWord.id, !activeWord.isSaved)
                selectedWord = dbHelper.getWordById(activeWord.id)
                refreshTick++
            },
            onPickImage = {
                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onJumpToWord = { targetText ->
                val found = dbHelper.getWordByExactText(targetText)
                if (found != null) {
                    selectedWord = dbHelper.recordLookup(found.id)
                    refreshTick++
                } else {
                    selectedWord = null
                    searchQuery = targetText
                    currentTab = 0
                }
            }
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    label = { Text("Tra từ") }
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = {
                        practiceAllMode = false
                        currentTab = 1
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (stats.dueToday > 0) {
                                    Badge { Text("${stats.dueToday}") }
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.School, contentDescription = null)
                        }
                    },
                    label = { Text("Ôn tập") }
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Outlined.Book, contentDescription = null) },
                    label = { Text("Sổ từ") }
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Outlined.BarChart, contentDescription = null) },
                    label = { Text("Tiến độ") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                0 -> SearchScreen(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    topics = topics,
                    selectedTopic = selectedTopic,
                    onSelectTopic = { selectedTopic = it },
                    selectedPos = selectedPos,
                    onSelectPos = { selectedPos = it },
                    results = searchResults,
                    onWordClick = { entry ->
                        selectedWord = dbHelper.recordLookup(entry.id)
                        refreshTick++
                    },
                    onSpeak = { text, accent -> speechManager.speak(text, accent, false) },
                    onToggleSave = { entry ->
                        dbHelper.setSaved(entry.id, !entry.isSaved)
                        refreshTick++
                    }
                )

                1 -> ReviewScreen(
                    queue = reviewQueue,
                    onRateCard = { item, rating ->
                        val updated = SpacedRepetitionEngine.schedule(item.card, rating)
                        dbHelper.saveCardProgress(updated)
                        refreshTick++
                    },
                    onPracticeAllSaved = {
                        practiceAllMode = true
                        refreshTick++
                    },
                    onSpeak = { text, accent, slow -> speechManager.speak(text, accent, slow) }
                )

                2 -> NotebookScreen(
                    savedWords = savedWords,
                    recentWords = recentWords,
                    onWordClick = { entry ->
                        selectedWord = dbHelper.recordLookup(entry.id)
                        refreshTick++
                    },
                    onSpeak = { text, accent -> speechManager.speak(text, accent, false) },
                    onAddCustomWord = { w, ipa, pos, m, exEn, exVi, colP, colM ->
                        val newId = dbHelper.addCustomWord(w, ipa, pos, m, exEn, exVi, colP, colM)
                        refreshTick++
                        if (newId > 0) {
                            selectedWord = dbHelper.getWordById(newId)
                        }
                    }
                )

                3 -> ProgressScreen(stats = stats)
            }
        }
    }
}
