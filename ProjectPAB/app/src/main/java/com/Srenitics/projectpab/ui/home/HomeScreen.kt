package com.Srenitics.projectpab.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Srenitics.projectpab.R
import com.Srenitics.projectpab.data.SereniticsRepository
import com.Srenitics.projectpab.data.SleepRecordEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    paddingValues: PaddingValues,
    onAddSleepClick: () -> Unit = {},
    onAddMoodClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onChatClick: () -> Unit,
    onNotificationClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val bgLight = Color(0xFFF3F4F6)
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    
    // Get repository and observe data
    val context = LocalContext.current
    val repository = remember { SereniticsRepository.getInstance(context) }
    val userId = repository.getCurrentUserId()
    
    // Safety check: if userId is invalid, show loading or error
    if (userId == -1L) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Loading user data...")
                Spacer(modifier = Modifier.height(8.dp))
                CircularProgressIndicator()
            }
        }
        return
    }
    
    val lastSleep by repository.observeLastSleep(userId).collectAsState(initial = null)

    Scaffold(
        containerColor = bgLight
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Use innerPadding from Scaffold
        ) {
            // --- LAYER 1: HEADER BACKGROUND (BEHIND) ---
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp) // Height of purple background
                        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                        .background(
                            brush = Brush.verticalGradient(colors = listOf(purpleStart, blueEnd))
                        )
                )
            }

            // --- LAYER 2: SCROLLABLE CONTENT (FRONT) ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // 1. Header Text & Notification
                DashboardHeaderContent(
                    onChatClick = onChatClick,
                    onNotificationClick = onNotificationClick,
                    onSettingsClick = onSettingsClick
                )

                // Transparent spacer before cards start
                Spacer(modifier = Modifier.height(20.dp))

                // Container for Cards
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 80.dp) // Increased padding to prevent overlap with Bottom Nav
                ) {
                    // 2. Sleep Score Card
                    SleepScoreCard(score = lastSleep?.sleepScore ?: 0)

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Last Night Sleep
                    LastNightSleepCard(sleepRecord = lastSleep)

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Today's Mood (from sleep record)
                    MoodCardFromSleep(sleepRecord = lastSleep)

                    Spacer(modifier = Modifier.height(24.dp))

                    // 5. Quick Action Buttons
                    QuickActionButtons(
                        onAddSleepClick = onAddSleepClick,
                        onAddMoodClick = onAddMoodClick
                    )
                }
            }
        }
    }
}

// --- HEADER CONTENT COMPONENT (Text & Icon) ---
@Composable
fun DashboardHeaderContent(
    onChatClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 24.dp, start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Good Evening",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
            Text(
                text = "Hi, welcome back",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Three Dots Menu
        Box {
            IconButton(onClick = { showMenu = true }) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("🔔 Notifications") },
                    onClick = { 
                        showMenu = false
                        onNotificationClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("🤖 AI Assistant") },
                    onClick = { 
                        showMenu = false
                        onChatClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("⚙️ Settings") },
                    onClick = { 
                        showMenu = false
                        onSettingsClick()
                    }
                )
            }
        }
    }
}

// --- CARD COMPONENTS ---

@Composable
fun SleepScoreCard(score: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sleep Score",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Icon(
                    painter = painterResource(id = R.drawable.icon_bulan),
                    contentDescription = null,
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = score.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA855F7)
                )
                Text(
                    text = " /100",
                    fontSize = 18.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (score > 0) "Great sleep quality!" else "Record your sleep and mood",
                color = if (score > 0) Color(0xFF10B981) else Color(0xFFF59E0B),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LastNightSleepCard(sleepRecord: SleepRecordEntity?) {
    val duration: String
    val timeRange: String
    val quality: String
    
    if (sleepRecord != null) {
        val durationMillis = sleepRecord.endTimeMillis - sleepRecord.startTimeMillis
        val hours = durationMillis / (1000 * 60 * 60)
        val minutes = (durationMillis % (1000 * 60 * 60)) / (1000 * 60)
        duration = "${hours}h ${minutes}m"
        
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val startTime = timeFormat.format(Date(sleepRecord.startTimeMillis))
        val endTime = timeFormat.format(Date(sleepRecord.endTimeMillis))
        timeRange = "$startTime - $endTime"
        
        quality = when (sleepRecord.sleepQuality) {
            "Tidur Nyenyak" -> "Deep Sleep"
            "Tidur Kurang Nyenyak" -> "Light Sleep"
            "Tidur Tidak Nyenyak" -> "Restless Sleep"
            else -> sleepRecord.sleepQuality
        }
    } else {
        duration = "--h --m"
        timeRange = "-- : -- - -- : --"
        quality = "No Data"
    }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last Night Sleep",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFA855F7).copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = quality, color = Color(0xFFA855F7), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(brush = Brush.linearGradient(colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))))
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.icon_kasur),
                        contentDescription = "Bed",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = duration, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                    Text(text = "Duration", fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = timeRange.replace(" - ", "\n"), textAlign = TextAlign.End, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun MoodCardFromSleep(sleepRecord: SleepRecordEntity?) {
    val moodEmojis = listOf("😢", "🙁", "😐", "🙂", "😄")
    val moodLabels = listOf("Very Sad", "Sad", "Neutral", "Happy", "Very Happy")
    val moodDescriptions = listOf("Feeling down", "Not great", "Just okay", "Feeling good", "Feeling great")
    
    val emoji: String
    val mood: String
    val description: String
    
    if (sleepRecord != null) {
        val index = (sleepRecord.moodLevel - 1).coerceIn(0, 4)
        emoji = moodEmojis[index]
        mood = moodLabels[index]
        description = moodDescriptions[index]
    } else {
        emoji = "😐"
        mood = "No Data"
        description = "Record your sleep to track mood"
    }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Wake Up Mood", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(painter = painterResource(id = R.drawable.icon_love_mood), contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = mood, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                        Text(text = description, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButtons(
    onAddSleepClick: () -> Unit,
    onAddMoodClick: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    Button(
        onClick = onAddSleepClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(brush = Brush.horizontalGradient(listOf(purpleStart, Color(0xFF9333EA)))), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = painterResource(id = R.drawable.icon_plus), contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Record Sleep & Mood", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        paddingValues = PaddingValues(0.dp),
        onChatClick = {},
        onNotificationClick = {},
        onSettingsClick = {}
    )
}
