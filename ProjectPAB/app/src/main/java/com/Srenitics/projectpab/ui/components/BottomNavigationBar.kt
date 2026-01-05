package com.Srenitics.projectpab.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Srenitics.projectpab.AppScreen
import com.Srenitics.projectpab.R

@Composable
fun BottomNavigationBar(
    currentScreen: AppScreen,
    onHomeClick: () -> Unit,
    onStatsClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val items = listOf("Home", "Stats", "History", "Profile")
        val icons = listOf(
            R.drawable.icon_home,
            R.drawable.icon_analis,
            R.drawable.icon_history,
            R.drawable.icon_profile
        )
        // Map screen to index for selection
        val selectedItem = when (currentScreen) {
            AppScreen.HOME -> 0
            AppScreen.STATS -> 1
            AppScreen.HISTORY -> 2
            AppScreen.PROFILE -> 3
            else -> 0 // Default or none
        }

        items.forEachIndexed { index, item ->
            val isSelected = selectedItem == index
            NavigationBarItem(
                icon = {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = icons[index]),
                            contentDescription = item,
                            modifier = Modifier.fillMaxSize(),
                            tint = if (isSelected) Color(0xFFA855F7) else Color.Gray
                        )
                    }
                },
                label = {
                    Text(
                        text = item,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color(0xFFA855F7) else Color.Gray
                    )
                },
                selected = isSelected,
                onClick = {
                    when (index) {
                        0 -> onHomeClick()
                        1 -> onStatsClick()
                        2 -> onHistoryClick()
                        3 -> onProfileClick()
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.White
                )
            )
        }
    }
}
