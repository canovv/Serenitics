package com.Srenitics.projectpab.ui.stats

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.Srenitics.projectpab.data.SleepAnalysis
import com.Srenitics.projectpab.data.SleepRecordEntity
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    paddingValues: PaddingValues,
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val bgLight = Color(0xFFF3F4F6)
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)

    val context = LocalContext.current
    val repository = remember { SereniticsRepository.getInstance(context) }
    val userId = repository.getCurrentUserId()
    
    // Observe sleep records
    val sleepRecords by repository.observeSleepRecords(userId).collectAsState(initial = emptyList())

    // State for AI Analysis
    // Initialize with cached value if available
    var analysisResult by remember { mutableStateOf(repository.getCachedAnalysis()) }
    var isLoadingAnalysis by remember { mutableStateOf(false) }
    var analysisError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = bgLight,
        topBar = {
            // Optional: Add TopBar if needed, but the design typically has a custom header
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- HEADER BACKGROUND ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(brush = Brush.verticalGradient(colors = listOf(purpleStart, blueEnd)))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // Header Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Statistics",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Summary Cards Row
                val avgScore = if (sleepRecords.isNotEmpty()) sleepRecords.map { it.sleepScore }.average().roundToInt() else 0
                val avgDurationMinutes = if (sleepRecords.isNotEmpty()) {
                    sleepRecords.map { (it.endTimeMillis - it.startTimeMillis) / (1000 * 60) }.average().toInt()
                } else 0
                val avgHours = avgDurationMinutes / 60
                val avgMins = avgDurationMinutes % 60

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SummaryCard(
                        title = "Avg Sleep Score",
                        value = avgScore.toString(),
                        unit = "/100",
                        icon = R.drawable.icon_bulan,
                        color = Color(0xFFA855F7),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Avg Duration",
                        value = "${avgHours}h ${avgMins}m",
                        unit = "",
                        icon = R.drawable.icon_kasur,
                        color = Color(0xFF3B82F6),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Weekly Chart
                SleepChartCard(sleepRecords = sleepRecords)

                Spacer(modifier = Modifier.height(24.dp))

                // AI Analysis Section
                AiAnalysisCard(
                    isLoading = isLoadingAnalysis,
                    analysis = analysisResult,
                    error = analysisError,
                    onGenerateClick = {
                        isLoadingAnalysis = true
                        analysisError = null
                        scope.launch {
                            repository.getAnalysisFromAi(userId).onSuccess {
                                analysisResult = it
                            }.onFailure {
                                analysisError = it.message ?: "An unknown error occurred."
                            }
                            isLoadingAnalysis = false
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                MoodPatternsCard(sleepRecords = sleepRecords)

                Spacer(modifier = Modifier.height(24.dp))

                QualityDistributionCard(sleepRecords = sleepRecords)
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun AiAnalysisCard(
    isLoading: Boolean,
    analysis: SleepAnalysis?,
    error: String?,
    onGenerateClick: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
            AnimatedContent(
            targetState = when {
                isLoading -> "loading"
                error != null -> "error"
                analysis != null -> "success"
                else -> "initial"
            },
            label = "AnalysisContent"
        ) { state ->
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Insights & Recommendations", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    Icon(painter = painterResource(id = R.drawable.icon_bintang), contentDescription = null, tint = purpleStart, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))

                when (state) {
                    "loading" -> {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    "error" -> {
                        Column {
                            Text(error ?: "Unknown error", color = Color.Red, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = onGenerateClick, shape = RoundedCornerShape(12.dp)) {
                                Text("Retry")
                            }
                        }
                    }
                    "success" -> {
                        Column {
                            Text(text = "Insights", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(analysis?.insights ?: "", fontSize = 14.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = "Recommendations", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(analysis?.recommendations ?: "", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                    "initial" -> {
                        // Automatically trigger analysis if not loaded? 
                        // Or just show button. User asked for "terbuka". 
                        // If we want it "open until new data", we need to store it suitable.
                        // For now, let's keep the button but once loaded it stays open (success state).
                        // To make it "persist" across nav, we need to hoist state to ViewModel or Repository, 
                        // OR just trigger it automatically on load if data exists?
                        // Let's stick to the button for "Initial" but ensure it doesn't collapse.
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("Get sleep and mood analysis.", textAlign = TextAlign.Center, color = Color.Gray, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onGenerateClick, shape = RoundedCornerShape(12.dp)) {
                                Text("Generate Analysis")
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun SummaryCard(
    title: String,
    value: String,
    unit: String,
    icon: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280),
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = unit,
                    fontSize = 14.sp,
                    color = Color(0xFF9CA3AF),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SleepChartCard(sleepRecords: List<SleepRecordEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sleep Duration Trend",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Text(
                    text = "Last 7 Days",
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Chart
            val chartData = prepareChartData(sleepRecords)
            SleepBarChart(data = chartData)
        }
    }
}

@Composable
private fun SleepBarChart(data: List<Pair<String, Float>>) {
    val maxHour = 12f // Set a reasonable max hour for the chart height
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { (day, hours) ->
            val barHeightRatio = if (hours > 0) (hours / maxHour).coerceAtMost(1f) else 0.05f

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (hours > 0) {
                        Text(
                            text = "${hours.roundToInt()}h",
                            fontSize = 10.sp,
                            color = Color(0xFF6B7280),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))

                // Bar
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .heightIn(min = 4.dp)
                        .fillMaxHeight(barHeightRatio) // Use fillMaxHeight with the calculated ratio
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(
                            if (hours > 0) {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFE5E7EB), Color(0xFFE5E7EB))
                                )
                            }
                        )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Day label
                Text(
                    text = day,
                    fontSize = 11.sp,
                    color = if (hours > 0) Color(0xFF374151) else Color(0xFF9CA3AF),
                    fontWeight = if (hours > 0) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}

// Prepare 7 days data
fun prepareChartData(records: List<SleepRecordEntity>): List<Pair<String, Float>> {
    // This is a simplified logic. 
    // In a real app, match dates properly. 
    // Here we just take last 7 records or padding.
    val last7 = records.takeLast(7)
    val result = mutableListOf<Pair<String, Float>>()
    // Fill with empty if less than 7
    repeat(7 - last7.size) { i ->
       result.add("D-${7-last7.size-i}" to 0f) 
    }
    last7.forEach { 
       val hours = (it.endTimeMillis - it.startTimeMillis) / (1000f * 60 * 60)
       result.add("Day" to hours) // Simplified Label
    }
    // We can improve labeling using Calendar if needed, but keeping it simple for now.
    return result
}

@Composable
private fun MoodPatternsCard(sleepRecords: List<SleepRecordEntity>) {
    val moodEmojis = listOf("😢", "🙁", "😐", "🙂", "😄")
    
    val moodData = sleepRecords.filter { it.moodLevel > 0 }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mood Patterns (This Week)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Icon(
                    painter = painterResource(id = R.drawable.icon_love_mood),
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (moodData.isEmpty()) {
                Text("Record your wake-up mood to see patterns here", fontSize = 14.sp, color = Color(0xFF9CA3AF), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            } else {
                val moodCounts = moodData.groupBy { it.moodLevel }.mapValues { it.value.size }
                val avgMood = moodData.map { it.moodLevel }.average()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { level ->
                        val count = moodCounts[level] ?: 0
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(moodEmojis[level - 1], fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier.size(32.dp).clip(CircleShape).background(if (count > 0) Color(0xFFA855F7).copy(alpha = 0.2f) else Color(0xFFF3F4F6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(count.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (count > 0) Color(0xFFA855F7) else Color(0xFF9CA3AF))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFE5E7EB))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Average Mood", fontSize = 12.sp, color = Color(0xFF6B7280))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(moodEmojis[avgMood.roundToInt() - 1], fontSize = 28.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Records", fontSize = 12.sp, color = Color(0xFF6B7280))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(moodData.size.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                    }
                }
            }
        }
    }
}

@Composable
private fun QualityDistributionCard(sleepRecords: List<SleepRecordEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text("Sleep Quality Distribution", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
            Spacer(modifier = Modifier.height(16.dp))

            if (sleepRecords.isEmpty()) {
                Text("No sleep data recorded yet", fontSize = 14.sp, color = Color(0xFF9CA3AF), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            } else {
                // Group by standardized quality key (map Indonesian to English for grouping)
                val standardizedRecords = sleepRecords.map { record ->
                    val standardQuality = when (record.sleepQuality) {
                        "Tidur Nyenyak" -> "Deep Sleep"
                        "Tidur Kurang Nyenyak" -> "Light Sleep"
                        "Tidur Tidak Nyenyak" -> "Restless Sleep"
                        else -> record.sleepQuality
                    }
                    record.copy(sleepQuality = standardQuality)
                }

                val qualityCounts = standardizedRecords.groupBy { it.sleepQuality }.mapValues { it.value.size }
                val total = sleepRecords.size

                listOf("Deep Sleep", "Light Sleep", "Restless Sleep").forEach { quality ->
                    val count = qualityCounts[quality] ?: 0
                    val percentage = if (total > 0) (count.toFloat() / total * 100).roundToInt() else 0

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when(quality) {
                                "Deep Sleep" -> "😴 Deep"
                                "Light Sleep" -> "😐 Light"
                                "Restless Sleep" -> "😵 Restless"
                                else -> quality
                            },
                            fontSize = 12.sp, modifier = Modifier.width(100.dp), fontWeight = FontWeight.Medium, color = Color(0xFF374151)
                        )
                        Box(
                            modifier = Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF3F4F6))
                        ) {
                            Box(
                                modifier = Modifier.fillMaxHeight().fillMaxWidth(percentage / 100f).clip(RoundedCornerShape(12.dp))
                                    .background(Brush.horizontalGradient(colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))))
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(count.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151), modifier = Modifier.width(30.dp), textAlign = TextAlign.End)
                    }
                }
            }
        }
    }
}
