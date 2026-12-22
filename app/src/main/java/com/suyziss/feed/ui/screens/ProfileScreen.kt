package com.suyziss.feed.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.ui.components.PostCard
import com.suyziss.feed.ui.components.UserAvatar
import com.suyziss.feed.ui.components.formatCompactCount
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun ProfileScreen(
    profileUser: UserProfile,
    isCurrentUserProfile: Boolean,
    usersById: Map<String, UserProfile>,
    allPosts: List<Post>,
    currentUserId: String,
    followingIds: Set<String>,
    followerCount: Int,
    followingCount: Int,
    onBack: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    onProfileChange: (String, String, String, String) -> Unit,
    onFollowToggle: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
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
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    var name by remember(profileUser.displayName) { mutableStateOf(profileUser.displayName) }
    var user by remember(profileUser.username) { mutableStateOf(profileUser.username) }
    var description by remember(profileUser.bio) { mutableStateOf(profileUser.bio) }
    var avatar by remember(profileUser.avatarUri) { mutableStateOf(profileUser.avatarUri) }
    var activeTab by rememberSaveable(profileUser.id) { mutableIntStateOf(0) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            avatar = uri.toString()
            if (isCurrentUserProfile && !editing) {
                onProfileChange(profileUser.displayName, profileUser.username, profileUser.bio, uri.toString())
            }
        }
    }

    val userLikesTotal = remember(allPosts, profileUser.id) {
        allPosts.filter { it.authorId == profileUser.id }.sumOf { it.likedBy.size }
    }

    val visiblePosts = remember(allPosts, profileUser.id, activeTab, isCurrentUserProfile) {
        when (activeTab) {
            0 -> allPosts.filter { it.authorId == profileUser.id && !it.isPrivate }
                .sortedWith(compareByDescending<Post> { it.isPinned }.thenByDescending { it.createdAt })
            1 -> if (isCurrentUserProfile) {
                allPosts.filter { it.authorId == profileUser.id && it.isPrivate }.sortedByDescending { it.createdAt }
            } else emptyList()
            2 -> allPosts.filter { profileUser.id in it.repostedBy && (!it.isPrivate || it.authorId == currentUserId) }
                .sortedByDescending { it.createdAt }
            3 -> if (isCurrentUserProfile) {
                allPosts.filter { profileUser.id in it.bookmarkedBy && (!it.isPrivate || it.authorId == currentUserId) }
                    .sortedByDescending { it.createdAt }
            } else emptyList()
            else -> allPosts.filter { profileUser.id in it.likedBy && (!it.isPrivate || it.authorId == currentUserId) }
                .sortedByDescending { it.createdAt }
        }
    }

    val isFollowing = profileUser.id in followingIds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Text(
                    text = "@${profileUser.username}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(Modifier.weight(1f))
            if (isCurrentUserProfile && onSettings != null) {
                IconButton(onClick = onSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Настройки")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "profile_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profileUser.displayName.ifBlank { profileUser.username },
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                if (profileUser.isVerified) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Filled.Verified, null, tint = SuyzissColors.SignalBlue, modifier = Modifier.size(20.dp))
                                }
                            }
                            Text(
                                text = "@${profileUser.username}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (profileUser.pulseStatus.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    color = SuyzissColors.CoralSoft,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${profileUser.pulseEmoji} ${profileUser.pulseStatus}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SuyzissColors.Coral,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable(enabled = isCurrentUserProfile) { picker.launch(arrayOf("image/*")) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileUser.avatarUri.isNotBlank()) {
                                AsyncImage(
                                    model = profileUser.avatarUri,
                                    contentDescription = "Аватар",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else if (isCurrentUserProfile) {
                                Icon(Icons.Outlined.CameraAlt, "Добавить аватар", tint = SuyzissColors.Coral, modifier = Modifier.size(40.dp))
                            } else {
                                UserAvatar(user = profileUser, size = 92.dp)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = profileUser.bio.ifBlank {
                            if (isCurrentUserProfile) "Добавьте описание профиля" else "Пользователь пока не добавил описание"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (profileUser.bio.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    if (profileUser.isPrivate) {
                        Row(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Lock, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Закрытый аккаунт", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStat(formatCompactCount(followingCount), "Подписки")
                            ProfileStat(formatCompactCount(followerCount), "Подписчики")
                            ProfileStat(formatCompactCount(userLikesTotal), "Лайки")
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    if (isCurrentUserProfile) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    name = profileUser.displayName
                                    user = profileUser.username
                                    description = profileUser.bio
                                    avatar = profileUser.avatarUri
                                    editing = true
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Редактировать профиль", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        Button(
                            onClick = { onFollowToggle(profileUser.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else SuyzissColors.Coral,
                                contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White
                            )
                        ) {
                            Text(if (isFollowing) "Вы подписаны" else "Подписаться", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ProfileTabIcon(Icons.Outlined.GridOn, "Публикации", 0, activeTab) { activeTab = 0 }
                        if (isCurrentUserProfile) {
                            ProfileTabIcon(Icons.Filled.Lock, "Приватные", 1, activeTab) { activeTab = 1 }
                        }
                        ProfileTabIcon(Icons.Outlined.Repeat, "Репосты", 2, activeTab) { activeTab = 2 }
                        if (isCurrentUserProfile) {
                            ProfileTabIcon(Icons.Outlined.BookmarkBorder, "Избранное", 3, activeTab) { activeTab = 3 }
                        }
                        ProfileTabIcon(Icons.Outlined.FavoriteBorder, "Понравилось", 4, activeTab) { activeTab = 4 }
                    }
                }
            }

            if (visiblePosts.isEmpty()) {
                item(key = "profile_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (activeTab) {
                                0 -> "Публикаций пока нет"
                                1 -> "Приватных публикаций пока нет"
                                2 -> "Репостов пока нет"
                                3 -> "В избранном пока пусто"
                                else -> "Понравившихся публикаций пока нет"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(visiblePosts, key = { "pr_${activeTab}_${it.id}" }) { post ->
                    PostCard(
                        post = post,
                        author = usersById[post.authorId],
                        currentUserId = currentUserId,
                        isFollowingAuthor = post.authorId in followingIds,
                        showFollowButton = !isCurrentUserProfile || post.authorId != currentUserId,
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

    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Редактировать профиль") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it.take(30) }, label = { Text("Имя") }, singleLine = true)
                    OutlinedTextField(
                        user,
                        { v -> user = v.lowercase().filter { it.isLetterOrDigit() || it == '_' || it == '.' }.take(24) },
                        label = { Text("Username") },
                        prefix = { Text("@") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        description,
                        { description = it.take(120) },
                        label = { Text("Описание") },
                        supportingText = { Text("${description.length}/120") },
                        minLines = 2,
                        maxLines = 3
                    )
                    OutlinedButton(
                        onClick = { picker.launch(arrayOf("image/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.CameraAlt, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Изменить аватар")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = user.isNotBlank(),
                    onClick = {
                        onProfileChange(name.trim(), user.trim(), description.trim(), avatar)
                        editing = false
                    }
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileTabIcon(
    image: ImageVector,
    description: String,
    index: Int,
    selectedIndex: Int,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = image,
            contentDescription = description,
            tint = if (selectedIndex == index) SuyzissColors.Coral else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
    }
}
