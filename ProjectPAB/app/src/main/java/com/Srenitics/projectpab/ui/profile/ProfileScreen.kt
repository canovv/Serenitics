package com.Srenitics.projectpab.ui.profile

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Srenitics.projectpab.R
import com.Srenitics.projectpab.data.SereniticsRepository
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    paddingValues: PaddingValues
) {
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    val bgLight = Color(0xFFF3F4F6)
    val scrollState = rememberScrollState()

    val context = LocalContext.current
    val repository = remember { SereniticsRepository.getInstance(context) }

    // Get streak data
    val endOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
    }.timeInMillis

    val startOf30Days = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -30)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.timeInMillis

    val userId = repository.getCurrentUserId()
    val username = repository.getCurrentUsername()
    val fullName = repository.getCurrentFullName()
    
    val sleepRecords by repository.observeSleepsInRange(userId, startOf30Days, endOfToday)
        .collectAsState(initial = emptyList())

    val moodRecords by repository.observeMoodsInRange(userId, startOf30Days, endOfToday)
        .collectAsState(initial = emptyList())

    // Calculate streak and activity
    val streak = remember(sleepRecords) {
        calculateStreak(sleepRecords)
    }
    
    val weeklyActivity = remember(sleepRecords) {
        calculateWeeklyActivity(sleepRecords)
    }

    // Habit tracking state
    var todayHabits by remember { mutableStateOf(loadTodayHabits()) }

    Scaffold(
        containerColor = bgLight
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header gradient background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(purpleStart, blueEnd)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        // .statusBarsPadding() // Removed to avoid double padding if handled elsewhere, or keep if needed. 
                        // Typically handled by Scaffold or global logic, but here inside specific layout.
                        // Ideally we use WindowInsets, but let's stick to existing style.
                        .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profile",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Profile Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "👤",
                            fontSize = 48.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = fullName.ifEmpty { username.ifEmpty { "Serenitics User" } },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = if (username.isNotEmpty()) "@$username" else "Better sleep, better life",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Content Cards
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Streak Card (Updated with Activity)
                    StreakCard(
                        streak = streak,
                        weeklyActivity = weeklyActivity
                    )

                    // Achievements Card
                    AchievementsCard(
                        sleepCount = sleepRecords.size,
                        moodCount = moodRecords.size,
                        streak = streak
                    )

                    // Habit Tracker Card
                    HabitTrackerCard(
                        habits = todayHabits,
                        onHabitToggle = { index ->
                            todayHabits = todayHabits.toMutableList().apply {
                                this[index] = this[index].copy(isCompleted = !this[index].isCompleted)
                            }
                            saveTodayHabits(todayHabits)
                        }
                    )

                    // Stats Summary Card
                    StatsSummaryCard(
                        sleepRecords = sleepRecords,
                        moodRecords = moodRecords
                    )

                    Spacer(modifier = Modifier.height(100.dp)) // Increased padding for bottom nav
                }
            }
        }
    }
}

@Composable
private fun StreakCard(streak: Int, weeklyActivity: List<Boolean>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🔥",
                        fontSize = 36.sp
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column {
                    Text(
                        text = "Current Streak",
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = streak.toString(),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = " / 7 days",
                            fontSize = 16.sp,
                            color = Color(0xFF9CA3AF),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Text(
                        text = if (streak == 7) "Perfect week! 🎉" else "Resets every week",
                        fontSize = 12.sp,
                        color = if (streak == 7) Color(0xFF10B981) else Color(0xFF9CA3AF),
                        fontWeight = if (streak == 7) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            
            // Weekly progress indicator
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weeklyActivity.forEachIndexed { index, isActive ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .then(
                                    if (isActive) {
                                        Modifier.background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))
                                            )
                                        )
                                    } else {
                                        Modifier.background(Color(0xFFF3F4F6))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isActive) {
                                Text(
                                    text = "✓",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun AchievementsCard(
    sleepCount: Int,
    moodCount: Int,
    streak: Int
) {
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
                    text = "Achievements",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Icon(
                    painter = painterResource(id = R.drawable.icon_statistic),
                    contentDescription = null,
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Achievement badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AchievementBadge(
                    emoji = "🌙",
                    title = "Sleep Tracker",
                    subtitle = "$sleepCount nights",
                    isUnlocked = sleepCount >= 7,
                    requirement = "Track 7 nights"
                )
                AchievementBadge(
                    emoji = "😊",
                    title = "Mood Master",
                    subtitle = "$moodCount records",
                    isUnlocked = moodCount >= 5,
                    requirement = "Log 5 moods"
                )
                AchievementBadge(
                    emoji = "🔥",
                    title = "Perfect Week",
                    subtitle = if (streak == 7) "Completed!" else "$streak/7 days",
                    isUnlocked = streak == 7,
                    requirement = "Complete 7-day week"
                )
            }
            
            // Status message for Perfect Week achievement
            if (streak > 0) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFE5E7EB))
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (streak == 7) {
                            "🎉 Perfect Week Achievement Unlocked!"
                        } else {
                            "⚠️ Skip 1 day = lose Perfect Week badge"
                        },
                        fontSize = 12.sp,
                        color = if (streak == 7) Color(0xFF10B981) else Color(0xFFF59E0B),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementBadge(
    emoji: String,
    title: String,
    subtitle: String,
    isUnlocked: Boolean,
    requirement: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            // Achievement badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) {
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFE5E7EB), Color(0xFFD1D5DB))
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    fontSize = 32.sp,
                    modifier = Modifier.alpha(if (isUnlocked) 1f else 0.4f)
                )
            }
            
            // Unlocked checkmark indicator
            if (isUnlocked) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .offset(x = 20.dp, y = (-20).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isUnlocked) Color(0xFF111827) else Color(0xFF9CA3AF),
            textAlign = TextAlign.Center
        )

        Text(
            text = if (isUnlocked) subtitle else requirement,
            fontSize = 9.sp,
            color = if (isUnlocked) Color(0xFF10B981) else Color(0xFF9CA3AF),
            fontWeight = if (isUnlocked) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HabitTrackerCard(
    habits: List<HabitItem>,
    onHabitToggle: (Int) -> Unit
) {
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
                    text = "Today's Habits",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Text(
                    text = "${habits.count { it.isCompleted }}/${habits.size}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA855F7)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            habits.forEachIndexed { index, habit ->
                HabitItemRow(
                    habit = habit,
                    onToggle = { onHabitToggle(index) }
                )
                if (index < habits.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun HabitItemRow(
    habit: HabitItem,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF9FAFB))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = habit.isCompleted,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFFA855F7),
                uncheckedColor = Color(0xFFD1D5DB)
            )
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = habit.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (habit.isCompleted) Color(0xFF9CA3AF) else Color(0xFF111827)
            )
            Text(
                text = habit.description,
                fontSize = 12.sp,
                color = Color(0xFF9CA3AF)
            )
        }

        Text(
            text = habit.emoji,
            fontSize = 24.sp
        )
    }
}

@Composable
private fun StatsSummaryCard(
    sleepRecords: List<com.Srenitics.projectpab.data.SleepRecordEntity>,
    moodRecords: List<com.Srenitics.projectpab.data.MoodRecordEntity>
) {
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
            Text(
                text = "Overall Statistics",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF374151)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                StatItem(
                    icon = R.drawable.icon_statistic,
                    value = "${sleepRecords.size + moodRecords.size}",
                    label = "Total Entries",
                    color = Color(0xFF10B981)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: Int,
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF9CA3AF),
            textAlign = TextAlign.Center
        )
    }
}
// Helper classes and functions
data class HabitItem(
    val title: String,
    val description: String,
    val emoji: String,
    val isCompleted: Boolean = false
)

private fun loadTodayHabits(): List<HabitItem> {
    return listOf(
        HabitItem(
            title = "Sleep before 11 PM",
            description = "Get to bed early for better rest",
            emoji = "🌙",
            isCompleted = false
        ),
        HabitItem(
            title = "No phone 30min before bed",
            description = "Reduce blue light exposure",
            emoji = "📱",
            isCompleted = false
        ),
        HabitItem(
            title = "Track today's mood",
            description = "Record how you're feeling",
            emoji = "😊",
            isCompleted = false
        ),
        HabitItem(
            title = "8 hours of sleep",
            description = "Aim for sufficient rest time",
            emoji = "💤",
            isCompleted = false
        )
    )
}

private fun saveTodayHabits(habits: List<HabitItem>) {
    // In real app, save to SharedPreferences or database
}

private fun calculateStreak(sleepRecords: List<com.Srenitics.projectpab.data.SleepRecordEntity>): Int {
    if (sleepRecords.isEmpty()) return 0

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val recordDates = sleepRecords.map { record ->
        dateFormat.format(Date(record.endTimeMillis))
    }.toSet()

    var streak = 0
    val calendar = Calendar.getInstance()

    // Check starting from today backwards
    // If user hasn't slept yet today, check starting from yesterday?
    // Usually streak allows "today or yesterday" as the start.
    // If today is missing, but yesterday exists, streak is alive.
    // If today is present, streak is alive.
    val todayStr = dateFormat.format(calendar.time)
    
    if (!recordDates.contains(todayStr)) {
         calendar.add(Calendar.DAY_OF_YEAR, -1)
         val yesterdayStr = dateFormat.format(calendar.time)
         if (!recordDates.contains(yesterdayStr)) {
             return 0 // Streak broken if neither today nor yesterday has data
         }
         // Start counting from yesterday
    }

    // Now count backwards
    while (true) {
        val dateStr = dateFormat.format(calendar.time)
        if (recordDates.contains(dateStr)) {
            streak++
        } else {
            break
        }
        calendar.add(Calendar.DAY_OF_YEAR, -1)
    }

    return streak
}

private fun calculateWeeklyActivity(sleepRecords: List<com.Srenitics.projectpab.data.SleepRecordEntity>): List<Boolean> {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val recordDates = sleepRecords.map { record ->
        dateFormat.format(Date(record.endTimeMillis))
    }.toSet()

    // Determine the current week's Monday
    val calendar = Calendar.getInstance()
    calendar.firstDayOfWeek = Calendar.MONDAY
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    
    val activity = mutableListOf<Boolean>()
    for (i in 0..6) {
        val dateStr = dateFormat.format(calendar.time)
        activity.add(recordDates.contains(dateStr))
        calendar.add(Calendar.DAY_OF_YEAR, 1)
    }
    return activity
}
