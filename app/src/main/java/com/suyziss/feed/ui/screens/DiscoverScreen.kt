package com.suyziss.feed.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.ui.components.PostCard
import com.suyziss.feed.ui.components.UserAvatar
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun DiscoverScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    users: List<UserProfile>,
    usersById: Map<String, UserProfile>,
    posts: List<Post>,
    currentUserId: String,
    followingIds: Set<String>,
    onAuthorClick: (String) -> Unit,
    onFollowToggle: (String) -> Unit,
    onLike: (String) -> Unit,
    onReaction: (String, ReactionType) -> Unit,
    onCommentClick: (Post) -> Unit,
    onRepost: (String) -> Unit,
    onBookmark: (String) -> Unit,
    onPollVote: (String, String) -> Unit,
    onPinToggle: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val normalized = query.trim().lowercase().removePrefix("#").removePrefix("@")

    val publicPosts = remember(posts, currentUserId) {
        posts.filter { !it.isPrivate || it.authorId == currentUserId }
    }

    val trendingTags = remember(publicPosts) {
        publicPosts.flatMap { it.tags }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(8)
    }

    val matchingUsers = remember(users, normalized, currentUserId) {
        users.filter { it.id != currentUserId }.filter { user ->
            normalized.isBlank() ||
                user.displayName.lowercase().contains(normalized) ||
                user.username.lowercase().contains(normalized) ||
                user.bio.lowercase().contains(normalized)
        }
    }

    val matchingPosts = remember(publicPosts, usersById, normalized) {
        if (normalized.isBlank()) {
            publicPosts.sortedByDescending { it.likedBy.size + it.commentCount + it.repostedBy.size }
        } else {
            publicPosts.filter { post ->
                val author = usersById[post.authorId]
                post.text.lowercase().contains(normalized) ||
                    post.tags.any { it.contains(normalized) } ||
                    post.poll?.question?.lowercase()?.contains(normalized) == true ||
                    author?.displayName?.lowercase()?.contains(normalized) == true ||
                    author?.username?.lowercase()?.contains(normalized) == true
            }.sortedByDescending { it.createdAt }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Обзор и поиск", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Поиск по постам, #тегам и @людям") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trendingTags.isNotEmpty()) {
                item(key = "tags_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Популярные темы",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            trendingTags.forEach { (tag, count) ->
                                val selected = normalized == tag
                                Surface(
                                    color = if (selected) SuyzissColors.Coral else MaterialTheme.colorScheme.surface,
                                    contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    shape = RoundedCornerShape(50),
                                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onQueryChange(if (selected) "" else "#$tag") }
                                ) {
                                    Text(
                                        text = "#$tag · $count",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (matchingUsers.isNotEmpty()) {
                item(key = "people_title") {
                    Text(
                        text = if (normalized.isBlank()) "Авторы сообщества" else "Найденные авторы",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                items(matchingUsers, key = { "u_${it.id}" }) { user ->
                    val isFollowing = user.id in followingIds
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onAuthorClick(user.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(user = user, size = 46.dp, showRing = user.pulseStatus.isNotBlank())
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = user.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (user.isVerified) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Filled.Verified, null, tint = SuyzissColors.SignalBlue, modifier = Modifier.size(15.dp))
                                    }
                                }
                                Text(
                                    text = "@${user.username}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (user.bio.isNotBlank()) {
                                    Text(
                                        text = user.bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else SuyzissColors.Coral,
                                contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onFollowToggle(user.id) }
                            ) {
                                Text(
                                    text = if (isFollowing) "Подписан" else "Читать",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "posts_title") {
                Text(
                    text = if (normalized.isBlank()) "Обсуждают сейчас" else "Публикации (${matchingPosts.size})",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            if (matchingPosts.isEmpty()) {
                item(key = "no_matches") {
                    Text(
                        text = "По запросу «$query» ничего не найдено.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(matchingPosts, key = { "dp_${it.id}" }) { post ->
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
                        onTagClick = { tag -> onQueryChange("#$tag") },
                        onPinToggle = onPinToggle,
                        onDelete = onDelete
                    )
                }
            }
        }
    }
}
