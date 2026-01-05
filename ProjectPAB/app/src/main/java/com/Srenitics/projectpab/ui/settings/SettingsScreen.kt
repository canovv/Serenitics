package com.Srenitics.projectpab.ui.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.Srenitics.projectpab.R
import com.Srenitics.projectpab.data.SereniticsRepository
import com.Srenitics.projectpab.data.UserPreferences
import com.Srenitics.projectpab.notifications.NotificationScheduler
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val repository = remember { SereniticsRepository.getInstance(context) }
    val userPrefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    val (initialEnabled, initialHour, initialMinute) = remember { userPrefs.getReminderSettings() }

    var isBedtimeReminderEnabled by remember { mutableStateOf(initialEnabled) }
    var reminderHour by remember { mutableStateOf(initialHour) }
    var reminderMinute by remember { mutableStateOf(initialMinute) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                isBedtimeReminderEnabled = true
                userPrefs.saveReminderSettings(true, reminderHour, reminderMinute)
                NotificationScheduler.scheduleBedtimeReminder(context, reminderHour, reminderMinute)
            }
        }
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            reminderHour = hour
            reminderMinute = minute
            userPrefs.saveReminderSettings(isBedtimeReminderEnabled, hour, minute)
            if (isBedtimeReminderEnabled) {
                NotificationScheduler.scheduleBedtimeReminder(context, hour, minute)
            }
        },
        reminderHour, reminderMinute, false
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF3F4F6)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            Text("General Settings", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
            Spacer(modifier = Modifier.height(16.dp))

            BedtimeReminderSettingItem(
                isExpanded = isBedtimeReminderEnabled,
                hour = reminderHour,
                minute = reminderMinute,
                onCheckedChange = { isEnabled ->
                    if (isEnabled) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            when (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)) {
                                PackageManager.PERMISSION_GRANTED -> {
                                    isBedtimeReminderEnabled = true
                                    userPrefs.saveReminderSettings(true, reminderHour, reminderMinute)
                                    NotificationScheduler.scheduleBedtimeReminder(context, reminderHour, reminderMinute)
                                }
                                else -> {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        } else {
                            isBedtimeReminderEnabled = true
                            userPrefs.saveReminderSettings(true, reminderHour, reminderMinute)
                            NotificationScheduler.scheduleBedtimeReminder(context, reminderHour, reminderMinute)
                        }
                    } else {
                        isBedtimeReminderEnabled = false
                        userPrefs.saveReminderSettings(false, reminderHour, reminderMinute)
                        NotificationScheduler.cancelBedtimeReminder(context)
                    }
                },
                onTimeClick = { timePickerDialog.show() }
            )

            Spacer(modifier = Modifier.height(12.dp))
            SettingItem(icon = R.drawable.icon_profile, title = "Account", subtitle = "Edit profile information", onClick = {})
            Spacer(modifier = Modifier.height(12.dp))
            SettingItem(icon = R.drawable.icon_bulan, title = "Sleep Goal", subtitle = "Set your daily sleep target", onClick = {})
            Spacer(modifier = Modifier.height(24.dp))
            Text("App Info", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Version", fontSize = 14.sp, color = Color(0xFF4B5563))
                        Text("1.0.0", fontSize = 14.sp, color = Color(0xFF111827), fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    repository.logout()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color(0xFFDC2626))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            }

            // Dummy Data Button
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    scope.launch {
                        val result = repository.seedDummyData()
                        result.onSuccess {
                            Toast.makeText(context, "Dummy data seeded!", Toast.LENGTH_SHORT).show()
                        }.onFailure {
                            Toast.makeText(context, "Failed to seed data: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E7FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Generate Dummy Data", color = Color(0xFF4F46E5))
            }
        }
    }
}

@Composable
private fun BedtimeReminderSettingItem(
    isExpanded: Boolean,
    hour: Int,
    minute: Int,
    onCheckedChange: (Boolean) -> Unit,
    onTimeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painter = painterResource(id = R.drawable.icon_notifikasi), contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Bedtime Reminder", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
                Text(if (isExpanded) "On" else "Off", fontSize = 12.sp, color = Color(0xFF9CA3AF))
            }
            Switch(checked = isExpanded, onCheckedChange = onCheckedChange)
        }

        if (isExpanded) {
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.Gray.copy(alpha = 0.2f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTimeClick() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Reminder Time", fontSize = 14.sp, color = Color(0xFF111827))
                Text(String.format("%02d:%02d", hour, minute), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA855F7))
            }
        }
    }
}

@Composable
private fun SettingItem(
    icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painter = painterResource(id = icon), contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF9CA3AF))
        }
        Icon(painter = painterResource(id = R.drawable.icon_notifikasi), contentDescription = null, tint = Color(0xFFD1D5DB), modifier = Modifier.size(16.dp))
    }
}
