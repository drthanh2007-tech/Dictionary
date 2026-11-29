package com.leximemo.dict.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leximemo.dict.model.StudyStats

@Composable
fun ProgressScreen(stats: StudyStats) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Tiến độ ghi nhớ",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile("Kho từ offline", "${stats.totalDictionaryWords}", Modifier.weight(1f))
            StatTile("Từ đang ôn", "${stats.savedWords}", Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile("Đến hạn hôm nay", "${stats.dueToday}", Modifier.weight(1f))
            StatTile("Đã nhớ sâu (≥14 ngày)", "${stats.masteredWords}", Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile("Tổng lượt ôn", "${stats.totalReviews}", Modifier.weight(1f))
            StatTile("Tỷ lệ nhớ đúng", "${stats.retentionPercent}%", Modifier.weight(1f))
        }

        Spacer(Modifier.height(4.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Mẹo sử dụng hiệu quả 100% offline",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "• Phát âm offline: Vào Cài đặt Android → Quản lý chung / Cài đặt bổ sung → Chuyển văn bản thành giọng nói (Google TTS) → tải sẵn gói giọng Anh (UK) và Anh (US).",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "• Gắn hình ảnh thực tế: Trong màn hình chi tiết từ, bấm 'Gắn ảnh' để chọn ảnh thật từ thư viện máy giúp não liên kết hình ảnh mạnh hơn.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "• Mở rộng kho từ: Bạn có thể dùng script Python đi kèm dự án để nạp thêm hàng chục nghìn từ từ dữ liệu mở Wiktionary (Kaikki.org) vào dictionary_seed.json.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
