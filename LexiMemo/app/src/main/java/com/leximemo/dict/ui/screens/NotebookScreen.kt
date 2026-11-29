package com.leximemo.dict.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leximemo.dict.model.VoiceAccent
import com.leximemo.dict.model.WordEntry

@Composable
fun NotebookScreen(
    savedWords: List<WordEntry>,
    recentWords: List<WordEntry>,
    onWordClick: (WordEntry) -> Unit,
    onSpeak: (String, VoiceAccent) -> Unit,
    onAddCustomWord: (
        word: String,
        ipa: String,
        pos: String,
        meaning: String,
        exampleEn: String,
        exampleVi: String,
        colPhrase: String,
        colMeaning: String
    ) -> Unit
) {
    var showSavedTab by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Thêm từ mới")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Sổ từ cá nhân",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = showSavedTab,
                    onClick = { showSavedTab = true },
                    label = { Text("Đã lưu (${savedWords.size})") }
                )
                FilterChip(
                    selected = !showSavedTab,
                    onClick = { showSavedTab = false },
                    label = { Text("Đã tra gần đây (${recentWords.size})") }
                )
            }

            Spacer(Modifier.height(10.dp))

            val displayed = if (showSavedTab) savedWords else recentWords
            if (displayed.isEmpty()) {
                Text(
                    text = if (showSavedTab)
                        "Chưa có từ nào trong sổ ôn tập. Hãy tra từ và bấm biểu tượng Lưu hoặc nhấn dấu + để thêm từ riêng."
                    else
                        "Bạn chưa tra từ nào. Lịch sử tra từ sẽ tự động lưu tại đây.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 20.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayed, key = { it.id }) { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onWordClick(entry) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.word,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${entry.ipaUs} • ${entry.primaryMeaning}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onSpeak(entry.word, VoiceAccent.US) }) {
                                    Icon(Icons.Outlined.VolumeUp, contentDescription = "Nghe phát âm")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddWordDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { w, ipa, pos, m, exEn, exVi, colP, colM ->
                onAddCustomWord(w, ipa, pos, m, exEn, exVi, colP, colM)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddWordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String, String) -> Unit
) {
    var word by remember { mutableStateOf("") }
    var ipa by remember { mutableStateOf("") }
    var pos by remember { mutableStateOf("Danh từ") }
    var meaning by remember { mutableStateOf("") }
    var exEn by remember { mutableStateOf("") }
    var exVi by remember { mutableStateOf("") }
    var colP by remember { mutableStateOf("") }
    var colM by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm từ mới vào từ điển offline") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = word, onValueChange = { word = it }, label = { Text("Từ tiếng Anh *") }, singleLine = true)
                OutlinedTextField(value = ipa, onValueChange = { ipa = it }, label = { Text("Phiên âm IPA (vd: /ˈhæbɪt/)") }, singleLine = true)
                OutlinedTextField(value = pos, onValueChange = { pos = it }, label = { Text("Từ loại (Danh từ / Động từ...)") }, singleLine = true)
                OutlinedTextField(value = meaning, onValueChange = { meaning = it }, label = { Text("Nghĩa tiếng Việt *") })
                OutlinedTextField(value = exEn, onValueChange = { exEn = it }, label = { Text("Câu ví dụ tiếng Anh") })
                OutlinedTextField(value = exVi, onValueChange = { exVi = it }, label = { Text("Dịch câu ví dụ") })
                OutlinedTextField(value = colP, onValueChange = { colP = it }, label = { Text("Cụm từ đi kèm (tùy chọn)") })
                OutlinedTextField(value = colM, onValueChange = { colM = it }, label = { Text("Nghĩa cụm từ") })
            }
        },
        confirmButton = {
            TextButton(
                enabled = word.isNotBlank() && meaning.isNotBlank(),
                onClick = { onConfirm(word, ipa, pos, meaning, exEn, exVi, colP, colM) }
            ) {
                Text("Lưu từ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
