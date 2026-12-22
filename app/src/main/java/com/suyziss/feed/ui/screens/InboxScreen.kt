package com.suyziss.feed.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.suyziss.feed.domain.model.AppNotification
import com.suyziss.feed.domain.model.NotificationFilter
import com.suyziss.feed.domain.model.NotificationType
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.ui.components.UserAvatar
import com.suyziss.feed.ui.components.formatRelativeTime
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun InboxScreen(
    notifications: List<AppNotification>,
    usersById: Map<String, UserProfile>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf(NotificationFilter.All) }

    val filtered = remember(notifications, selectedFilter) {
        when (selectedFilter) {
            NotificationFilter.All -> notifications
            NotificationFilter.Likes -> notifications.filter { it.type == NotificationType.Like || it.type == NotificationType.Reaction }
            NotificationFilter.Comments -> notifications.filter { it.type == NotificationType.Comment || it.type == NotificationType.Reply }
            NotificationFilter.Follows -> notifications.filter { it.type == NotificationType.Follow }
            NotificationFilter.Reposts -> notifications.filter { it.type == NotificationType.Repost }
        }
    }

    val unreadCount = notifications.count { !it.isRead }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Активность", style = MaterialTheme.typography.headlineSmall)
                if (unreadCount > 0) {
                    Text(
                        text = "$unreadCount непрочитанных",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuyzissColors.SignalBlue
                    )
                }
            }
            if (unreadCount > 0) {
                IconButton(onClick = onMarkAllRead) {
                    Icon(Icons.Filled.DoneAll, contentDescription = "Прочитать все")
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NotificationFilter.entries.forEach { filter ->
                val active = selectedFilter == filter
                FilterChip(
                    selected = active,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.label) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                        selectedLabelColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Пока тихо", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Новые реакции, комментарии, подписки и опросы появятся здесь.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { notification ->
                    val actor = usersById[notification.actorId]
                    val (badgeIcon, badgeColor) = when (notification.type) {
                        NotificationType.Like, NotificationType.Reaction -> Icons.Filled.Favorite to SuyzissColors.Coral
                        NotificationType.Comment, NotificationType.Reply -> Icons.Filled.ChatBubble to SuyzissColors.SignalBlue
                        NotificationType.Follow -> Icons.Filled.PersonAdd to SuyzissColors.Emerald
                        NotificationType.Repost -> Icons.Filled.Repeat to SuyzissColors.Emerald
                        NotificationType.PollVote -> Icons.Filled.Poll to SuyzissColors.Amber
                        NotificationType.System -> Icons.Filled.Notifications to SuyzissColors.Coral
                    }

                    Surface(
                        color = if (notification.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (notification.isRead) MaterialTheme.colorScheme.outlineVariant else SuyzissColors.Coral.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onMarkRead(notification.id)
                                onNotificationClick(notification)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                UserAvatar(user = actor, size = 42.dp)
                                Surface(
                                    color = badgeColor,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .align(Alignment.BottomEnd)
                                ) {
                                    Icon(badgeIcon, null, tint = Color.White, modifier = Modifier.padding(3.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                if (notification.type != NotificationType.System && actor != null) {
                                    Text(
                                        text = actor.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = notification.message,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = formatRelativeTime(notification.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            if (!notification.isRead) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(SuyzissColors.SignalBlue)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
