package com.g_larm.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.g_larm.ui.navigation.Screen
import com.g_larm.ui.navigation.bottomNavItems

@Composable
fun GeoLarmNavRail(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit
) {
    NavigationRail {
        bottomNavItems.forEach { screen ->
            val isSelected = currentScreen.route == screen.route
            NavigationRailItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = screen.title
                    )
                },
                label = { Text(screen.title) }
            )
        }
    }
}
