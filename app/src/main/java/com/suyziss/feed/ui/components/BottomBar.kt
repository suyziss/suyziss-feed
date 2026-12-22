package com.suyziss.feed.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suyziss.feed.domain.model.MainTab
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun SuyzissBottomBar(
    selected: MainTab,
    unreadCount: Int,
    onSelect: (MainTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xFF0E0E12),
            contentColor = Color.White,
            shape = RoundedCornerShape(34.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavItem(
                    selected = selected == MainTab.Home,
                    onClick = { onSelect(MainTab.Home) }
                ) {
                    Icon(
                        imageVector = if (selected == MainTab.Home) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Лента",
                        modifier = Modifier.size(25.dp)
                    )
                }

                BottomNavItem(
                    selected = selected == MainTab.Discover,
                    onClick = { onSelect(MainTab.Discover) }
                ) {
                    Icon(
                        imageVector = if (selected == MainTab.Discover) Icons.Filled.Search else Icons.Outlined.Search,
                        contentDescription = "Поиск и обзор",
                        modifier = Modifier.size(25.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 58.dp, height = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selected == MainTab.Create) Color.White else SuyzissColors.Coral
                        )
                        .clickable { onSelect(MainTab.Create) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Создать",
                        tint = if (selected == MainTab.Create) Color(0xFF0E0E12) else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                BottomNavItem(
                    selected = selected == MainTab.Inbox,
                    onClick = { onSelect(MainTab.Inbox) }
                ) {
                    Box {
                        Icon(
                            imageVector = if (selected == MainTab.Inbox) Icons.Filled.Notifications else Icons.Outlined.NotificationsNone,
                            contentDescription = "Уведомления",
                            modifier = Modifier.size(25.dp)
                        )
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-4).dp)
                                    .size(if (unreadCount > 9) 18.dp else 16.dp)
                                    .clip(CircleShape)
                                    .background(SuyzissColors.SignalBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                BottomNavItem(
                    selected = selected == MainTab.Profile,
                    onClick = { onSelect(MainTab.Profile) }
                ) {
                    Icon(
                        imageVector = if (selected == MainTab.Profile) Icons.Filled.Person else Icons.Outlined.PersonOutline,
                        contentDescription = "Профиль",
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) Color(0xFF2B2B34) else Color.Transparent,
        label = "nav_bg"
    )
    Box(
        modifier = Modifier
            .size(width = 56.dp, height = 50.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (selected) Color.White else Color(0xFFAAAAAE)
        ) {
            content()
        }
    }
}
