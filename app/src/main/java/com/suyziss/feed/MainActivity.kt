package com.suyziss.feed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.suyziss.feed.data.local.LocalSocialRepository
import com.suyziss.feed.domain.model.MainTab
import com.suyziss.feed.domain.repository.SocialRepository
import com.suyziss.feed.ui.components.CommentsBottomSheet
import com.suyziss.feed.ui.components.SuyzissBottomBar
import com.suyziss.feed.ui.screens.CreatePostScreen
import com.suyziss.feed.ui.screens.DiscoverScreen
import com.suyziss.feed.ui.screens.HomeFeedScreen
import com.suyziss.feed.ui.screens.InboxScreen
import com.suyziss.feed.ui.screens.ProfileScreen
import com.suyziss.feed.ui.screens.SettingsScreen
import com.suyziss.feed.ui.theme.SuyzissTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val appContext = LocalContext.current.applicationContext
            val repository: SocialRepository = remember { LocalSocialRepository(appContext) }
            SuyzissApp(repository = repository)
        }
    }
}

@Composable
private fun SuyzissApp(repository: SocialRepository) {
    val users by repository.users.collectAsState()
    val posts by repository.posts.collectAsState()
    val comments by repository.comments.collectAsState()
    val followingIds by repository.followingIds.collectAsState()
    val notifications by repository.notifications.collectAsState()
    val settings by repository.settings.collectAsState()
    val draft by repository.draft.collectAsState()

    val usersById = remember(users) { users.associateBy { it.id } }
    val currentUser = usersById[repository.currentUserId]
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    var selectedTabName by rememberSaveable { mutableStateOf(MainTab.Home.name) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var viewingUserId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeCommentPostId by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showToast: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val openUserProfile: (String) -> Unit = { userId ->
        settingsOpen = false
        if (userId == repository.currentUserId) {
            viewingUserId = null
            selectedTabName = MainTab.Profile.name
        } else {
            viewingUserId = userId
        }
    }

    val openTagSearch: (String) -> Unit = { tag ->
        settingsOpen = false
        viewingUserId = null
        searchQuery = "#$tag"
        selectedTabName = MainTab.Discover.name
    }

    BackHandler(enabled = settingsOpen || viewingUserId != null) {
        when {
            settingsOpen -> settingsOpen = false
            viewingUserId != null -> viewingUserId = null
        }
    }

    val selectedTab = runCatching { MainTab.valueOf(selectedTabName) }.getOrDefault(MainTab.Home)
    val viewingUser = viewingUserId?.let { usersById[it] }
    val activeCommentPost = activeCommentPostId?.let { id -> posts.firstOrNull { it.id == id } }

    SuyzissTheme(appTheme = settings.theme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!settingsOpen && viewingUser == null) {
                    SuyzissBottomBar(
                        selected = selectedTab,
                        unreadCount = unreadCount,
                        onSelect = { tab ->
                            settingsOpen = false
                            viewingUserId = null
                            selectedTabName = tab.name
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding)
            ) {
                when {
                    settingsOpen -> {
                        SettingsScreen(
                            privateAccount = settings.privateAccount,
                            onPrivateAccountChange = { repository.updatePrivateAccount(it) },
                            theme = settings.theme,
                            onThemeChange = { repository.updateTheme(it) },
                            stats = repository.getLocalStats(),
                            onResetDemoCommunity = {
                                repository.resetDemoCommunity()
                                showToast("Стартовое сообщество восстановлено")
                            },
                            onClearAllPosts = {
                                repository.clearAllPosts()
                                showToast("Публикации очищены")
                            },
                            onBack = { settingsOpen = false }
                        )
                    }

                    viewingUser != null -> {
                        ProfileScreen(
                            profileUser = viewingUser,
                            isCurrentUserProfile = viewingUser.id == repository.currentUserId,
                            usersById = usersById,
                            allPosts = posts,
                            currentUserId = repository.currentUserId,
                            followingIds = followingIds,
                            followerCount = repository.getFollowerCount(viewingUser.id),
                            followingCount = repository.getFollowingCount(viewingUser.id),
                            onBack = { viewingUserId = null },
                            onProfileChange = { n, u, b, a ->
                                repository.updateCurrentUserProfile(n, u, b, a)
                            },
                            onFollowToggle = { repository.toggleFollow(it) },
                            onAuthorClick = openUserProfile,
                            onLike = { repository.toggleLike(it) },
                            onReaction = { id, r -> repository.setReaction(id, r) },
                            onCommentClick = { activeCommentPostId = it.id },
                            onRepost = { repository.toggleRepost(it) },
                            onBookmark = {
                                val wasSaved = repository.currentUserId in (posts.firstOrNull { p -> p.id == it }?.bookmarkedBy.orEmpty())
                                repository.toggleBookmark(it)
                                showToast(if (wasSaved) "Убрано из избранного" else "Сохранено в избранное")
                            },
                            onPollVote = { pId, optId -> repository.voteInPoll(pId, optId) },
                            onTagClick = openTagSearch,
                            onPinToggle = { repository.togglePinPost(it) },
                            onDelete = {
                                repository.deletePost(it)
                                showToast("Публикация удалена")
                            }
                        )
                    }

                    else -> {
                        when (selectedTab) {
                            MainTab.Home -> HomeFeedScreen(
                                users = users,
                                usersById = usersById,
                                posts = posts,
                                currentUserId = repository.currentUserId,
                                followingIds = followingIds,
                                onSearchOpen = { selectedTabName = MainTab.Discover.name },
                                onCreatePostClick = { selectedTabName = MainTab.Create.name },
                                onUpdatePulse = { emoji, status ->
                                    repository.updatePulseStatus(emoji, status)
                                    showToast("Пульс обновлён")
                                },
                                onAuthorClick = openUserProfile,
                                onFollowToggle = { repository.toggleFollow(it) },
                                onLike = { repository.toggleLike(it) },
                                onReaction = { id, r -> repository.setReaction(id, r) },
                                onCommentClick = { activeCommentPostId = it.id },
                                onRepost = { repository.toggleRepost(it) },
                                onBookmark = {
                                    val wasSaved = repository.currentUserId in (posts.firstOrNull { p -> p.id == it }?.bookmarkedBy.orEmpty())
                                    repository.toggleBookmark(it)
                                    showToast(if (wasSaved) "Убрано из избранного" else "Сохранено в избранное")
                                },
                                onPollVote = { pId, optId -> repository.voteInPoll(pId, optId) },
                                onTagClick = openTagSearch,
                                onPinToggle = { repository.togglePinPost(it) },
                                onDelete = {
                                    repository.deletePost(it)
                                    showToast("Публикация удалена")
                                }
                            )

                            MainTab.Discover -> DiscoverScreen(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                users = users,
                                usersById = usersById,
                                posts = posts,
                                currentUserId = repository.currentUserId,
                                followingIds = followingIds,
                                onAuthorClick = openUserProfile,
                                onFollowToggle = { repository.toggleFollow(it) },
                                onLike = { repository.toggleLike(it) },
                                onReaction = { id, r -> repository.setReaction(id, r) },
                                onCommentClick = { activeCommentPostId = it.id },
                                onRepost = { repository.toggleRepost(it) },
                                onBookmark = {
                                    val wasSaved = repository.currentUserId in (posts.firstOrNull { p -> p.id == it }?.bookmarkedBy.orEmpty())
                                    repository.toggleBookmark(it)
                                    showToast(if (wasSaved) "Убрано из избранного" else "Сохранено в избранное")
                                },
                                onPollVote = { pId, optId -> repository.voteInPoll(pId, optId) },
                                onPinToggle = { repository.togglePinPost(it) },
                                onDelete = {
                                    repository.deletePost(it)
                                    showToast("Публикация удалена")
                                }
                            )

                            MainTab.Create -> CreatePostScreen(
                                currentUser = currentUser,
                                draft = draft,
                                onDraftChange = { repository.saveDraft(it) },
                                onPublish = { text, imageUri, mood, isPrivate, pollQuestion, pollOptions ->
                                    repository.createPost(text, imageUri, mood, isPrivate, pollQuestion, pollOptions)
                                    selectedTabName = if (isPrivate) MainTab.Profile.name else MainTab.Home.name
                                    showToast(if (isPrivate) "Приватная запись сохранена" else "Опубликовано в ленте")
                                }
                            )

                            MainTab.Inbox -> InboxScreen(
                                notifications = notifications,
                                usersById = usersById,
                                onMarkRead = { repository.markNotificationRead(it) },
                                onMarkAllRead = { repository.markAllNotificationsRead() },
                                onNotificationClick = { notification ->
                                    when {
                                        notification.postId != null && posts.any { it.id == notification.postId } -> {
                                            activeCommentPostId = notification.postId
                                        }
                                        else -> openUserProfile(notification.actorId)
                                    }
                                }
                            )

                            MainTab.Profile -> {
                                if (currentUser != null) {
                                    ProfileScreen(
                                        profileUser = currentUser,
                                        isCurrentUserProfile = true,
                                        usersById = usersById,
                                        allPosts = posts,
                                        currentUserId = repository.currentUserId,
                                        followingIds = followingIds,
                                        followerCount = repository.getFollowerCount(currentUser.id),
                                        followingCount = repository.getFollowingCount(currentUser.id),
                                        onSettings = { settingsOpen = true },
                                        onProfileChange = { n, u, b, a ->
                                            repository.updateCurrentUserProfile(n, u, b, a)
                                            showToast("Профиль обновлён")
                                        },
                                        onFollowToggle = { repository.toggleFollow(it) },
                                        onAuthorClick = openUserProfile,
                                        onLike = { repository.toggleLike(it) },
                                        onReaction = { id, r -> repository.setReaction(id, r) },
                                        onCommentClick = { activeCommentPostId = it.id },
                                        onRepost = { repository.toggleRepost(it) },
                                        onBookmark = {
                                            val wasSaved = repository.currentUserId in (posts.firstOrNull { p -> p.id == it }?.bookmarkedBy.orEmpty())
                                            repository.toggleBookmark(it)
                                            showToast(if (wasSaved) "Убрано из избранного" else "Сохранено в избранное")
                                        },
                                        onPollVote = { pId, optId -> repository.voteInPoll(pId, optId) },
                                        onTagClick = openTagSearch,
                                        onPinToggle = { repository.togglePinPost(it) },
                                        onDelete = {
                                            repository.deletePost(it)
                                            showToast("Публикация удалена")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeCommentPost != null) {
            CommentsBottomSheet(
                post = activeCommentPost,
                comments = comments.filter { it.postId == activeCommentPost.id }.sortedBy { it.createdAt },
                usersById = usersById,
                currentUserId = repository.currentUserId,
                onDismiss = { activeCommentPostId = null },
                onAddComment = { text, replyToId, replyToUsername ->
                    repository.addComment(activeCommentPost.id, text, replyToId, replyToUsername)
                },
                onToggleCommentLike = { repository.toggleCommentLike(it) },
                onDeleteComment = { repository.deleteComment(it) },
                onAuthorClick = openUserProfile
            )
        }
    }
}
