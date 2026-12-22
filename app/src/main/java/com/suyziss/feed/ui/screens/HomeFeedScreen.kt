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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suyziss.feed.domain.model.FeedFilter
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.ui.components.PostCard
import com.suyziss.feed.ui.components.UserAvatar
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun HomeFeedScreen(
    users: List<UserProfile>,
    usersById: Map<String, UserProfile>,
    posts: List<Post>,
    currentUserId: String,
    followingIds: Set<String>,
    onSearchOpen: () -> Unit,
    onCreatePostClick: () -> Unit,
    onUpdatePulse: (emoji: String, status: String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onFollowToggle: (String) -> Unit,
    onLike: (String) -> Unit,
    onReaction: (String, ReactionType) -> Unit,
    onCommentClick: (Post) -> Unit,
    onRepost: (String) -> Unit,
    onBookmark: (String) -> Unit,
    onPollVote: (String, String) -> Unit,
    onTagClick: (String) -> Unit,
    onPinToggle: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf(FeedFilter.ForYou) }
    var pulseDialogOpen by remember { mutableStateOf(false) }

    val currentUser = usersById[currentUserId]
    val publicPosts = remember(posts, currentUserId) {
        posts.filter { !it.isPrivate || it.authorId == currentUserId }
    }
    val filteredPosts = remember(publicPosts, selectedFilter, followingIds, currentUserId) {
        when (selectedFilter) {
            FeedFilter.ForYou -> publicPosts.sortedByDescending { it.createdAt }
            FeedFilter.Following -> publicPosts
                .filter { it.authorId in followingIds || it.authorId == currentUserId }
                .sortedByDescending { it.createdAt }
            FeedFilter.Trending -> publicPosts.sortedByDescending { post ->
                post.likedBy.size * 3 + post.commentCount * 4 + post.repostedBy.size * 5 + (post.poll?.totalVotes ?: 0) * 2
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("suyziss") }
                    withStyle(SpanStyle(color = SuyzissColors.Coral, fontWeight = FontWeight.Black)) { append(".") }
                },
                fontSize = 28.sp,
                letterSpacing = (-1).sp
            )
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                IconButton(onClick = onSearchOpen, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.Search, contentDescription = "Поиск", modifier = Modifier.size(22.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 2.dp, bottom = 108.dp, start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pulse strip — signature Suyziss feature
            item(key = "pulse_strip") {
                PulseStrip(
                    currentUser = currentUser,
                    users = users.filter { it.id != currentUserId && it.pulseStatus.isNotBlank() },
                    onMyPulseClick = { pulseDialogOpen = true },
                    onUserClick = onAuthorClick
                )
            }

            // Feed filter pills
            item(key = "feed_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeedFilter.entries.forEach { filter ->
                        val active = selectedFilter == filter
                        FilterChip(
                            selected = active,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter.label,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                selectedLabelColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                }
            }

            if (filteredPosts.isEmpty()) {
                item(key = "empty_feed") {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (selectedFilter == FeedFilter.Following) "В подписках пока тихо" else "Пока нет публикаций",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (selectedFilter == FeedFilter.Following) {
                                    "Подпишитесь на авторов в разделе поиска или поделитесь своей первой мыслью."
                                } else {
                                    "Создайте первую публикацию или опрос, чтобы оживить ленту."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                color = SuyzissColors.Coral,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onCreatePostClick() }
                            ) {
                                Text(
                                    text = "Создать запись",
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        author = usersById[post.authorId],
                        currentUserId = currentUserId,
                        isFollowingAuthor = post.authorId in followingIds,
                        onAuthorClick = onAuthorClick,
                        onFollowToggle = onFollowToggle,
                        onLike = onLike,
                        onReaction = onReaction,
                        onCommentClick = onCommentClick,
                        onRepost = onRepost,
                        onBookmark = onBookmark,
                        onPollVote = onPollVote,
                        onTagClick = onTagClick,
                        onPinToggle = onPinToggle,
                        onDelete = onDelete
                    )
                }
            }
        }
    }

    if (pulseDialogOpen) {
        PulseEditorDialog(
            initialEmoji = currentUser?.pulseEmoji.orEmpty().ifBlank { "✨" },
            initialStatus = currentUser?.pulseStatus.orEmpty(),
            onDismiss = { pulseDialogOpen = false },
            onSave = { emoji, status ->
                onUpdatePulse(emoji, status)
                pulseDialogOpen = false
            }
        )
    }
}

@Composable
private fun PulseStrip(
    currentUser: UserProfile?,
    users: List<UserProfile>,
    onMyPulseClick: () -> Unit,
    onUserClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Пульс сейчас",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            item(key = "my_pulse") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SuyzissColors.Coral.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onMyPulseClick() }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            UserAvatar(user = currentUser, size = 44.dp, showRing = true)
                            Surface(
                                color = SuyzissColors.Coral,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.padding(3.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Ваш пульс",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = if (currentUser?.pulseStatus.isNullOrBlank()) "Обновить" else "${currentUser?.pulseEmoji} ${currentUser?.pulseStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            items(users, key = { it.id }) { user ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onUserClick(user.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        UserAvatar(
                            user = user,
                            size = 44.dp,
                            showRing = true,
                            ringColor = Color(user.accentHex)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = user.displayName.substringBefore(" "),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${user.pulseEmoji} ${user.pulseStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PulseEditorDialog(
    initialEmoji: String,
    initialStatus: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val emojis = listOf("🚀", "✨", "🎧", "☕", "💡", "🎨", "📚", "🌿", "🔥", "🌙")
    var emoji by remember { mutableStateOf(initialEmoji) }
    var status by remember { mutableStateOf(initialStatus) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ваш пульс") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Короткий статус, который видят подписчики в шапке ленты.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emojis.forEach { e ->
                        Surface(
                            color = if (emoji == e) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { emoji = e }
                        ) {
                            Text(e, fontSize = 20.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = status,
                    onValueChange = { status = it.take(36) },
                    label = { Text("Что сейчас происходит?") },
                    supportingText = { Text("${status.length}/36") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(emoji, status) }) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
