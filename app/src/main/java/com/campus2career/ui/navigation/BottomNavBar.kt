package com.campus2career.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus2career.data.model.UserRole
import com.campus2career.ui.theme.*

@Composable
fun BottomNavBar(
    currentRoute: String?,
    userRole: UserRole,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = when (userRole) {
        UserRole.STUDENT -> studentBottomNavItems
        UserRole.COMPANY -> companyBottomNavItems
        UserRole.FACULTY -> facultyBottomNavItems
    }

    NavigationBar(
        modifier = modifier.height(80.dp),
        containerColor = SurfaceContainerLowest,
        tonalElevation = 0.dp,
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            val iconColor by animateColorAsState(
                targetValue = if (selected) Primary else Slate400,
                label = "nav_icon_color"
            )

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = iconColor,
                        maxLines = 1,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = PrimaryContainer.copy(alpha = 0.3f),
                ),
            )
        }
    }
}
