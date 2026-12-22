package com.suyziss.feed.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AddReaction
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.PostPoll
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun PostCard(
    post: Post,
    author: UserProfile?,
    currentUserId: String,
    isFollowingAuthor: Boolean,
    showFollowButton: Boolean = true,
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
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var menuExpanded by remember { mutableStateOf(false) }
    var reactionsExpanded by remember { mutableStateOf(false) }

    val isLiked = currentUserId in post.likedBy
    val myReaction = post.reactions[currentUserId]
    val isReposted = currentUserId in post.repostedBy
    val isBookmarked = currentUserId in post.bookmarkedBy
    val isMine = post.authorId == currentUserId

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (post.isPinned || post.isPrivate) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.isPinned) {
                        MetaBadge(
                            icon = { Icon(Icons.Filled.PushPin, null, Modifier.size(12.dp), tint = SuyzissColors.Coral) },
                            label = "Закреплено"
                        )
                    }
                    if (post.isPrivate) {
                        MetaBadge(
                            icon = { Icon(Icons.Filled.Lock, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                            label = "Приватная запись"
                        )
                    }
                }
            }

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    user = author,
                    size = 42.dp,
                    showRing = !author?.pulseStatus.isNullOrBlank(),
                    onClick = { onAuthorClick(post.authorId) }
                )
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onAuthorClick(post.authorId) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = author?.displayName.orEmpty().ifBlank { "Пользователь" },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (author?.isVerified == true) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Подтверждённый",
                                tint = SuyzissColors.SignalBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = "@${author?.username.orEmpty()} · ${formatRelativeTime(post.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (showFollowButton && !isMine) {
                    Surface(
                        color = if (isFollowingAuthor) MaterialTheme.colorScheme.surfaceVariant else SuyzissColors.Coral,
                        contentColor = if (isFollowingAuthor) MaterialTheme.colorScheme.onSurface else Color.White,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onFollowToggle(post.authorId) }
                    ) {
                        Text(
                            text = if (isFollowingAuthor) "Вы подписаны" else "Подписаться",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Filled.MoreHoriz,
                            contentDescription = "Действия",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Скопировать текст") },
                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                            onClick = {
                                clipboard.setText(AnnotatedString(post.text))
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Поделиться") },
                            leadingIcon = { Icon(Icons.Filled.Share, null) },
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${author?.displayName ?: "SUYZISS"}: ${post.text}")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Поделиться постом"))
                                menuExpanded = false
                            }
                        )
                        if (isMine) {
                            DropdownMenuItem(
                                text = { Text(if (post.isPinned) "Открепить" else "Закрепить в профиле") },
                                leadingIcon = { Icon(Icons.Outlined.PushPin, null) },
                                onClick = {
                                    onPinToggle(post.id)
                                    menuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Удалить", color = SuyzissColors.Coral) },
                                leadingIcon = { Icon(Icons.Filled.DeleteOutline, null, tint = SuyzissColors.Coral) },
                                onClick = {
                                    onDelete(post.id)
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Mood chip
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "${post.mood.emoji} ${post.mood.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Text
            if (post.text.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                val highlighted = remember(post.text) { buildHighlightedPostText(post.text) }
                Text(
                    text = highlighted,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Image
            if (post.imageUri.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                AsyncImage(
                    model = post.imageUri,
                    contentDescription = "Изображение публикации",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop
                )
            }

            // Poll
            post.poll?.let { poll ->
                Spacer(Modifier.height(12.dp))
                PollBlock(
                    poll = poll,
                    currentUserId = currentUserId,
                    onVote = { optionId -> onPollVote(post.id, optionId) }
                )
            }

            // Hashtags
            if (post.tags.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    post.tags.take(4).forEach { tag ->
                        Surface(
                            color = SuyzissColors.CoralSoft,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onTagClick(tag) }
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuyzissColors.Coral,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Quick reaction summary pills
            if (post.reactions.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                val grouped = post.reactions.values.groupingBy { it }.eachCount()
                    .entries.sortedByDescending { it.value }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    grouped.take(5).forEach { (reaction, count) ->
                        val active = myReaction == reaction
                        Surface(
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            border = if (active) BorderStroke(1.dp, SuyzissColors.Coral) else null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onReaction(post.id, reaction) }
                        ) {
                            Text(
                                text = "${reaction.emoji} $count",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Quick reactions picker
            AnimatedVisibility(visible = reactionsExpanded) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReactionType.entries.forEach { reaction ->
                            Text(
                                text = reaction.emoji,
                                fontSize = 20.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        onReaction(post.id, reaction)
                                        reactionsExpanded = false
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    ActionPill(
                        active = isLiked,
                        activeColor = SuyzissColors.Coral,
                        label = if (post.likedBy.isEmpty()) "" else formatCompactCount(post.likedBy.size),
                        onClick = { onLike(post.id) }
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Лайк",
                            tint = if (isLiked) SuyzissColors.Coral else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { reactionsExpanded = !reactionsExpanded },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddReaction,
                            contentDescription = "Реакция",
                            tint = if (reactionsExpanded) SuyzissColors.Coral else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    ActionPill(
                        active = false,
                        activeColor = MaterialTheme.colorScheme.onSurface,
                        label = if (post.commentCount == 0) "" else formatCompactCount(post.commentCount),
                        onClick = { onCommentClick(post) }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Комментарии",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    ActionPill(
                        active = isReposted,
                        activeColor = SuyzissColors.Emerald,
                        label = if (post.repostedBy.isEmpty()) "" else formatCompactCount(post.repostedBy.size),
                        onClick = { onRepost(post.id) }
                    ) {
                        Icon(
                            imageVector = if (isReposted) Icons.Filled.Repeat else Icons.Outlined.Repeat,
                            contentDescription = "Репост",
                            tint = if (isReposted) SuyzissColors.Emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { onBookmark(post.id) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "В избранное",
                        tint = if (isBookmarked) SuyzissColors.Amber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PollBlock(
    poll: PostPoll,
    currentUserId: String,
    onVote: (String) -> Unit
) {
    val total = poll.totalVotes
    val hasVoted = poll.options.any { currentUserId in it.voterIds }

    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = poll.question,
                style = MaterialTheme.typography.titleSmall
            )
            poll.options.forEach { option ->
                val isSelected = currentUserId in option.voterIds
                val ratio = if (total > 0) option.voterIds.size.toFloat() / total.toFloat() else 0f
                val animatedRatio by animateFloatAsState(targetValue = if (hasVoted) ratio else 0f, label = "poll_bar")
                val percent = (ratio * 100).toInt()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onVote(option.id) }
                ) {
                    if (hasVoted) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedRatio.coerceIn(0f, 1f))
                                .background(
                                    if (isSelected) SuyzissColors.Coral.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSelected) "✓ ${option.text}" else option.text,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasVoted) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$percent%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SuyzissColors.Coral else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Text(
                text = "Всего голосов: $total",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionPill(
    active: Boolean,
    activeColor: Color,
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        icon()
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetaBadge(icon: @Composable () -> Unit, label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun buildHighlightedPostText(text: String): AnnotatedString = buildAnnotatedString {
    append(text)
    val pattern = Regex("([#@][\\p{L}\\p{N}_.]{2,32})")
    pattern.findAll(text).forEach { match ->
        addStyle(
            style = SpanStyle(
                color = if (match.value.startsWith("#")) SuyzissColors.Coral else SuyzissColors.SignalBlue,
                fontWeight = FontWeight.Medium
            ),
            start = match.range.first,
            end = match.range.last + 1
        )
    }
}
