package com.Srenitics.projectpab.ui.mood

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Srenitics.projectpab.R
import com.Srenitics.projectpab.data.SereniticsRepository
import com.Srenitics.projectpab.data.SleepRecordEntity
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun AddMoodScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    val bgLight = Color(0xFFF3F4F6)

    val context = LocalContext.current
    val repository = remember { SereniticsRepository.getInstance(context) }
    val scope = rememberCoroutineScope()

    var selectedMood by remember { mutableStateOf(3) } // 1-5
    var moodNote by remember { mutableStateOf("") }
    
    // Mood data
    val moodEmojis = listOf("😢", "🙁", "😐", "🙂", "😄")
    val moodLabels = listOf("Very Sad", "Sad", "Neutral", "Happy", "Very Happy")
    
    // Untuk menampilkan pesan jika berhasil/gagal
    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(onClick = { showDialog = false }) {
                    Text("OK")
                }
            },
            title = { Text("Result") },
            text = { Text(dialogMessage) }
        )
    }

    Scaffold(
        containerColor = bgLight
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(purpleStart, blueEnd)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Top Bar (Back Button)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Header Texts
                Column {
                    Text(
                        text = "Today's Mood",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Record your mood today to see weekly mood patterns.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Card Mood Input
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(elevation = 8.dp, shape = RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Emoji Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            moodEmojis.forEachIndexed { index, emoji ->
                                val isSelected = selectedMood == index + 1
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) purpleStart.copy(alpha = 0.1f) else Color.Transparent)
                                            .clickable { selectedMood = index + 1 },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = emoji, fontSize = 32.sp)
                                    }
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(purpleStart))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Selected Mood Label
                        Text(
                            text = moodLabels[selectedMood - 1],
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF374151)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Mood Factors (Simple optional text for now)
                        Text(
                            text = "Mood Intensity",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF374151),
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Slider for intensity (Optional visual only for this demo since backend expects 1-5 from emoji)
                        // But let's just stick to emoji 1-5 as moodLevel.
                        // We can show a slider that syncs with emoji? Or just remove slider to simplify.
                        // Let's remove slider to keep it simple and consistent with previous design.
                        
                        Slider(
                             value = selectedMood.toFloat(),
                             onValueChange = { selectedMood = it.toInt() },
                             valueRange = 1f..5f,
                             steps = 3,
                             colors = SliderDefaults.colors(
                                 thumbColor = purpleStart,
                                 activeTrackColor = purpleStart,
                                 inactiveTrackColor = Color(0xFFE5E7EB)
                             )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Low", fontSize = 12.sp, color = Color.Gray)
                            Text("High", fontSize = 12.sp, color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Note Input
                        OutlinedTextField(
                            value = moodNote,
                            onValueChange = { moodNote = it },
                            placeholder = { Text("Tell us more...") },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color(0xFFF9FAFB),
                                focusedContainerColor = Color(0xFFF9FAFB)
                            )
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Save Button
                        Button(
                            onClick = {
                                scope.launch {
                                    val userId = repository.getCurrentUserId()
                                    // Use current time for start/end, moodLevel from selection
                                    // We create a "SleepRecord" but it's actually mood only?
                                    // The app architecture mixes sleep and mood in one table.
                                    // We'll insert a record with 0 duration or current time?
                                    // Actually, usually mood is attached to sleep or independent.
                                    // If independent, we still need start/end times for database schema.
                                    val now = System.currentTimeMillis()
                                    // Create a dummy sleep record that acts as mood record
                                    // Or if `SleepRecordEntity` allows nulls... it has default values?
                                    // Assuming we just want to save moodLevel and note.
                                    // Use current time.
                                    val entity = SleepRecordEntity(
                                        userId = userId,
                                        startTimeMillis = now,
                                        endTimeMillis = now,
                                        sleepQuality = "Mood Only", // Marker
                                        moodLevel = selectedMood,
                                        sleepScore = 0,
                                        note = moodNote
                                    )
                                    
                                    repository.insertSleep(entity).onSuccess {
                                        onSaved()
                                    }.onFailure {
                                        dialogMessage = it.message ?: "Failed to save"
                                        showDialog = true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(brush = Brush.horizontalGradient(listOf(purpleStart, blueEnd)), shape = RoundedCornerShape(28.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Save Mood", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
