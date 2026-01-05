package com.Srenitics.projectpab.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Srenitics.projectpab.R
import com.Srenitics.projectpab.data.SereniticsRepository
import com.Srenitics.projectpab.data.SleepRecordEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreenNew(
    onEditClick: (SleepRecordEntity) -> Unit
) {
    val bgLight = Color(0xFFF3F4F6)
    val purpleStart = Color(0xFFA855F7)
    val circleColor = Color(0x20FFFFFF) // Transparan putih

    val context = LocalContext.current
    val repository = remember { SereniticsRepository.getInstance(context) }
    val userId = repository.getCurrentUserId()
    val scope = rememberCoroutineScope()

    val sleepRecords by repository.observeSleepRecords(userId).collectAsState(initial = emptyList())

    // Untuk handling delete confirmation
    var showDeleteDialog by remember { mutableStateOf(false) }
    var recordToDelete by remember { mutableStateOf<SleepRecordEntity?>(null) }

    if (showDeleteDialog && recordToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Record") },
            text = { Text("Are you sure you want to delete this sleep record?") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            repository.deleteSleep(recordToDelete!!)
                            showDeleteDialog = false
                            recordToDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        containerColor = bgLight
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(brush = Brush.verticalGradient(colors = listOf(purpleStart, Color(0xFF3B82F6))))
            ) {
                 Column(modifier = Modifier.padding(24.dp)) {
                     Text("History", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                     Text("Your past sleep records", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                 }
            }

            // Content
            if (sleepRecords.isEmpty()) {
                // Empty State
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 100.dp), // Adjust to be below header visual center
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painter = painterResource(id = R.drawable.icon_kasur),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No History",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = "Start recording your sleep to see data here",
                            fontSize = 14.sp,
                            color = Color.Gray.copy(alpha = 0.8f)
                        )
                    }
                }
            } else {
                // List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 20.dp), // Adjust padding
                    contentPadding = PaddingValues(top = 100.dp, bottom = 100.dp) // Push content down
                ) {
                    items(sleepRecords.sortedByDescending { it.startTimeMillis }) { record ->
                        HistoryItemCard(
                            record = record,
                            onEdit = { onEditClick(record) },
                            onDelete = {
                                recordToDelete = record
                                showDeleteDialog = true
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    record: SleepRecordEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    
    val dateStr = dateFormat.format(Date(record.startTimeMillis))
    val startStr = timeFormat.format(Date(record.startTimeMillis))
    val endStr = timeFormat.format(Date(record.endTimeMillis))
    
    val durationMillis = record.endTimeMillis - record.startTimeMillis
    val totalMinutes = durationMillis / (1000 * 60)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val durationStr = "${hours}h ${minutes}m"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateStr,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF374151)
                )
                Row {
                   IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                       Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(18.dp))
                   }
                   IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                       Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                   }
                }
            }
            
            Divider(color = Color(0xFFE5E7EB), modifier = Modifier.padding(vertical = 12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = painterResource(id = R.drawable.icon_kasur), contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("$startStr - $endStr", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
                    Text(durationStr, fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.weight(1f))
                
                // Quality Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFA855F7).copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val displayQuality = when (record.sleepQuality) {
                        "Tidur Nyenyak" -> "Deep Sleep"
                        "Tidur Kurang Nyenyak" -> "Light Sleep"
                        "Tidur Tidak Nyenyak" -> "Restless Sleep"
                        else -> record.sleepQuality
                    }
                    Text(
                        text = displayQuality,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFA855F7)
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))

                // Mood Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFF9800).copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val moodText = when(record.moodLevel) {
                        1 -> "😭"
                        2 -> "😢"
                        3 -> "😐"
                        4 -> "🙂"
                        5 -> "😄"
                        else -> "-"
                    }
                    Text(
                        text = "Mood: $moodText",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF9800)
                    )
                }
            }
            
            if (!record.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Note: ${record.note}",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}
