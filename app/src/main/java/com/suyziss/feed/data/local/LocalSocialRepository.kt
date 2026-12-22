package com.suyziss.feed.data.local

import android.content.Context
import com.suyziss.feed.domain.model.AppNotification
import com.suyziss.feed.domain.model.AppTheme
import com.suyziss.feed.domain.model.Comment
import com.suyziss.feed.domain.model.LocalStats
import com.suyziss.feed.domain.model.NotificationType
import com.suyziss.feed.domain.model.PollOption
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.PostDraft
import com.suyziss.feed.domain.model.PostMood
import com.suyziss.feed.domain.model.PostPoll
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.SocialSettings
import com.suyziss.feed.domain.model.TagExtractor
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.domain.repository.SocialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class LocalSocialRepository(context: Context) : SocialRepository {

    // Сохраняем совместимость с уже существующими ключами профиля из первой версии
    private val profilePrefs = context.getSharedPreferences(PROFILE_PREFS_NAME, Context.MODE_PRIVATE)
    private val socialPrefs = context.getSharedPreferences(SOCIAL_PREFS_NAME, Context.MODE_PRIVATE)

    override val currentUserId: String = SeedData.CURRENT_USER_ID

    private val _users = MutableStateFlow<List<UserProfile>>(emptyList())
    override val users: StateFlow<List<UserProfile>> = _users.asStateFlow()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    override val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    override val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _followingIds = MutableStateFlow<Set<String>>(emptySet())
    override val followingIds: StateFlow<Set<String>> = _followingIds.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    override val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _settings = MutableStateFlow(loadSettings())
    override val settings: StateFlow<SocialSettings> = _settings.asStateFlow()

    private val _draft = MutableStateFlow(LocalJsonSerializer.draftFromJson(socialPrefs.getString(KEY_DRAFT, null)))
    override val draft: StateFlow<PostDraft> = _draft.asStateFlow()

    init {
        loadOrSeed()
    }

    private fun loadSettings(): SocialSettings {
        val themeName = profilePrefs.getString(KEY_THEME, AppTheme.System.name) ?: AppTheme.System.name
        val theme = runCatching { AppTheme.valueOf(themeName) }.getOrDefault(AppTheme.System)
        val isPrivate = profilePrefs.getBoolean(KEY_PRIVATE_ACCOUNT, false)
        return SocialSettings(theme = theme, privateAccount = isPrivate)
    }

    private fun loadLegacyCurrentUser(): UserProfile {
        return UserProfile(
            id = currentUserId,
            displayName = profilePrefs.getString(KEY_PROFILE_NAME, "SUYZISS") ?: "SUYZISS",
            username = profilePrefs.getString(KEY_PROFILE_USERNAME, "suyziss") ?: "suyziss",
            bio = profilePrefs.getString(KEY_PROFILE_BIO, "") ?: "",
            avatarUri = profilePrefs.getString(KEY_PROFILE_AVATAR, "") ?: "",
            accentHex = 0xFFFF315B,
            isPrivate = profilePrefs.getBoolean(KEY_PRIVATE_ACCOUNT, false),
            isCurrentUser = true
        )
    }

    private fun loadOrSeed() {
        val initialized = socialPrefs.getBoolean(KEY_INITIALIZED, false)
        if (!initialized) {
            val bundle = SeedData.create(loadLegacyCurrentUser())
            _users.value = bundle.users
            _posts.value = bundle.posts
            _comments.value = bundle.comments
            _followingIds.value = bundle.followingIds
            _notifications.value = bundle.notifications
            persistAll()
            socialPrefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
        } else {
            val legacy = loadLegacyCurrentUser()
            val storedUsers = LocalJsonSerializer.usersFromJson(socialPrefs.getString(KEY_USERS, null))
            val mergedUsers = if (storedUsers.any { it.id == currentUserId }) {
                storedUsers.map { user ->
                    if (user.id == currentUserId) {
                        user.copy(
                            displayName = legacy.displayName,
                            username = legacy.username,
                            bio = legacy.bio,
                            avatarUri = legacy.avatarUri,
                            isPrivate = legacy.isPrivate,
                            isCurrentUser = true
                        )
                    } else user
                }
            } else {
                listOf(legacy) + storedUsers
            }
            _users.value = mergedUsers
            _posts.value = LocalJsonSerializer.postsFromJson(socialPrefs.getString(KEY_POSTS, null))
            _comments.value = LocalJsonSerializer.commentsFromJson(socialPrefs.getString(KEY_COMMENTS, null))
            _followingIds.value = LocalJsonSerializer.stringSetFromJson(socialPrefs.getString(KEY_FOLLOWING, null))
            _notifications.value = LocalJsonSerializer.notificationsFromJson(socialPrefs.getString(KEY_NOTIFICATIONS, null))
        }
    }

    override fun updateCurrentUserProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarUri: String
    ) {
        val safeName = displayName.trim().ifBlank { username.trim() }
        val safeUsername = username.trim().lowercase()
        val safeBio = bio.trim()

        profilePrefs.edit()
            .putString(KEY_PROFILE_NAME, safeName)
            .putString(KEY_PROFILE_USERNAME, safeUsername)
            .putString(KEY_PROFILE_BIO, safeBio)
            .putString(KEY_PROFILE_AVATAR, avatarUri)
            .apply()

        _users.value = _users.value.map { user ->
            if (user.id == currentUserId) {
                user.copy(
                    displayName = safeName,
                    username = safeUsername,
                    bio = safeBio,
                    avatarUri = avatarUri
                )
            } else user
        }
        persistUsers()
    }

    override fun updatePulseStatus(emoji: String, status: String) {
        val cleanStatus = status.trim().take(36)
        val cleanEmoji = emoji.trim().take(4).ifBlank { "💬" }
        _users.value = _users.value.map { user ->
            if (user.id == currentUserId) {
                user.copy(
                    pulseEmoji = if (cleanStatus.isBlank()) "" else cleanEmoji,
                    pulseStatus = cleanStatus,
                    pulseUpdatedAt = System.currentTimeMillis()
                )
            } else user
        }
        persistUsers()
    }

    override fun updateTheme(theme: AppTheme) {
        profilePrefs.edit().putString(KEY_THEME, theme.name).apply()
        _settings.value = _settings.value.copy(theme = theme)
    }

    override fun updatePrivateAccount(isPrivate: Boolean) {
        profilePrefs.edit().putBoolean(KEY_PRIVATE_ACCOUNT, isPrivate).apply()
        _settings.value = _settings.value.copy(privateAccount = isPrivate)
        _users.value = _users.value.map { user ->
            if (user.id == currentUserId) user.copy(isPrivate = isPrivate) else user
        }
        persistUsers()
    }

    override fun toggleFollow(targetUserId: String) {
        if (targetUserId == currentUserId) return
        val current = _followingIds.value
        val nowFollowing = targetUserId !in current
        _followingIds.value = if (nowFollowing) current + targetUserId else current - targetUserId
        persistFollowing()

        if (nowFollowing) {
            val targetName = _users.value.firstOrNull { it.id == targetUserId }?.displayName ?: "пользователя"
            pushNotification(
                type = NotificationType.Follow,
                actorId = currentUserId,
                message = "Вы подписались на $targetName"
            )
        }
    }

    override fun isFollowing(targetUserId: String): Boolean = targetUserId in _followingIds.value

    override fun getFollowerCount(userId: String): Int {
        val user = _users.value.firstOrNull { it.id == userId } ?: return 0
        val extra = if (userId != currentUserId && userId in _followingIds.value) 1 else 0
        return user.followerCountBase + extra
    }

    override fun getFollowingCount(userId: String): Int {
        val user = _users.value.firstOrNull { it.id == userId } ?: return 0
        return if (userId == currentUserId) _followingIds.value.size else user.followingCountBase
    }

    override fun createPost(
        text: String,
        imageUri: String,
        mood: PostMood,
        isPrivate: Boolean,
        pollQuestion: String?,
        pollOptions: List<String>
    ): Post {
        val cleanText = text.trim()
        val cleanOptions = pollOptions.map { it.trim() }.filter { it.isNotBlank() }
        val poll = if (!pollQuestion.isNullOrBlank() && cleanOptions.size >= 2) {
            PostPoll(
                question = pollQuestion.trim(),
                options = cleanOptions.mapIndexed { idx, label ->
                    PollOption(id = "opt_${UUID.randomUUID().toString().take(6)}_$idx", text = label)
                }
            )
        } else null

        val newPost = Post(
            id = "post_${UUID.randomUUID()}",
            authorId = currentUserId,
            text = cleanText,
            imageUri = imageUri,
            mood = mood,
            tags = TagExtractor.extractHashtags(cleanText + " " + (pollQuestion ?: "")),
            createdAt = System.currentTimeMillis(),
            isPrivate = isPrivate,
            poll = poll
        )

        _posts.value = listOf(newPost) + _posts.value
        persistPosts()
        clearDraft()

        pushNotification(
            type = NotificationType.System,
            actorId = currentUserId,
            message = if (isPrivate) "Приватная публикация сохранена в профиле" else "Новая публикация появилась в ленте",
            postId = newPost.id
        )
        return newPost
    }

    override fun deletePost(postId: String) {
        _posts.value = _posts.value.filterNot { it.id == postId }
        _comments.value = _comments.value.filterNot { it.postId == postId }
        persistPosts()
        persistComments()
    }

    override fun togglePinPost(postId: String) {
        _posts.value = _posts.value.map { post ->
            if (post.authorId != currentUserId) {
                post
            } else if (post.id == postId) {
                post.copy(isPinned = !post.isPinned)
            } else {
                post.copy(isPinned = false)
            }
        }
        persistPosts()
    }

    override fun toggleLike(postId: String) {
        var likedNow = false
        var targetAuthorId: String? = null
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                targetAuthorId = post.authorId
                val updated = if (currentUserId in post.likedBy) {
                    likedNow = false
                    post.likedBy - currentUserId
                } else {
                    likedNow = true
                    post.likedBy + currentUserId
                }
                val updatedReactions = if (likedNow) {
                    post.reactions + (currentUserId to (post.reactions[currentUserId] ?: ReactionType.Heart))
                } else {
                    post.reactions - currentUserId
                }
                post.copy(likedBy = updated, reactions = updatedReactions)
            } else post
        }
        persistPosts()

        if (likedNow && targetAuthorId != null && targetAuthorId != currentUserId) {
            val authorName = _users.value.firstOrNull { it.id == targetAuthorId }?.displayName ?: "автора"
            pushNotification(
                type = NotificationType.Like,
                actorId = currentUserId,
                message = "Вы поставили лайк посту $authorName",
                postId = postId
            )
        }
    }

    override fun setReaction(postId: String, reaction: ReactionType) {
        var added = false
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val existing = post.reactions[currentUserId]
                val nextReactions = if (existing == reaction) {
                    added = false
                    post.reactions - currentUserId
                } else {
                    added = true
                    post.reactions + (currentUserId to reaction)
                }
                val nextLikes = if (added) post.likedBy + currentUserId else post.likedBy - currentUserId
                post.copy(reactions = nextReactions, likedBy = nextLikes)
            } else post
        }
        persistPosts()

        if (added) {
            pushNotification(
                type = NotificationType.Reaction,
                actorId = currentUserId,
                message = "Вы оставили реакцию ${reaction.emoji} на публикацию",
                postId = postId
            )
        }
    }

    override fun toggleRepost(postId: String) {
        var repostedNow = false
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val next = if (currentUserId in post.repostedBy) {
                    repostedNow = false
                    post.repostedBy - currentUserId
                } else {
                    repostedNow = true
                    post.repostedBy + currentUserId
                }
                post.copy(repostedBy = next)
            } else post
        }
        persistPosts()

        if (repostedNow) {
            pushNotification(
                type = NotificationType.Repost,
                actorId = currentUserId,
                message = "Публикация добавлена в ваши репосты",
                postId = postId
            )
        }
    }

    override fun toggleBookmark(postId: String) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val next = if (currentUserId in post.bookmarkedBy) {
                    post.bookmarkedBy - currentUserId
                } else {
                    post.bookmarkedBy + currentUserId
                }
                post.copy(bookmarkedBy = next)
            } else post
        }
        persistPosts()
    }

    override fun voteInPoll(postId: String, optionId: String) {
        var voted = false
        _posts.value = _posts.value.map { post ->
            val poll = post.poll ?: return@map post
            if (post.id != postId) return@map post
            voted = true
            val updatedOptions = poll.options.map { option ->
                val withoutMe = option.voterIds.filterNot { it == currentUserId }
                if (option.id == optionId) {
                    option.copy(voterIds = withoutMe + currentUserId)
                } else {
                    option.copy(voterIds = withoutMe)
                }
            }
            post.copy(poll = poll.copy(options = updatedOptions))
        }
        persistPosts()

        if (voted) {
            pushNotification(
                type = NotificationType.PollVote,
                actorId = currentUserId,
                message = "Ваш голос в опросе учтён",
                postId = postId
            )
        }
    }

    override fun addComment(
        postId: String,
        text: String,
        replyToCommentId: String?,
        replyToUsername: String?
    ): Comment {
        val comment = Comment(
            id = "cmt_${UUID.randomUUID()}",
            postId = postId,
            authorId = currentUserId,
            text = text.trim(),
            createdAt = System.currentTimeMillis(),
            replyToCommentId = replyToCommentId,
            replyToUsername = replyToUsername
        )
        _comments.value = _comments.value + comment
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) post.copy(commentCount = post.commentCount + 1) else post
        }
        persistComments()
        persistPosts()

        pushNotification(
            type = if (replyToCommentId != null) NotificationType.Reply else NotificationType.Comment,
            actorId = currentUserId,
            message = if (replyToUsername != null) "Вы ответили @$replyToUsername: «${comment.text.take(48)}»" else "Вы оставили комментарий: «${comment.text.take(48)}»",
            postId = postId
        )
        return comment
    }

    override fun toggleCommentLike(commentId: String) {
        _comments.value = _comments.value.map { comment ->
            if (comment.id == commentId) {
                val next = if (currentUserId in comment.likedBy) {
                    comment.likedBy - currentUserId
                } else {
                    comment.likedBy + currentUserId
                }
                comment.copy(likedBy = next)
            } else comment
        }
        persistComments()
    }

    override fun deleteComment(commentId: String) {
        val target = _comments.value.firstOrNull { it.id == commentId } ?: return
        _comments.value = _comments.value.filterNot { it.id == commentId }
        _posts.value = _posts.value.map { post ->
            if (post.id == target.postId) post.copy(commentCount = (post.commentCount - 1).coerceAtLeast(0)) else post
        }
        persistComments()
        persistPosts()
    }

    override fun markNotificationRead(notificationId: String) {
        _notifications.value = _notifications.value.map { n ->
            if (n.id == notificationId) n.copy(isRead = true) else n
        }
        persistNotifications()
    }

    override fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        persistNotifications()
    }

    override fun clearNotifications() {
        _notifications.value = emptyList()
        persistNotifications()
    }

    override fun saveDraft(draft: PostDraft) {
        _draft.value = draft
        socialPrefs.edit().putString(KEY_DRAFT, LocalJsonSerializer.draftToJson(draft)).apply()
    }

    override fun clearDraft() {
        _draft.value = PostDraft()
        socialPrefs.edit().remove(KEY_DRAFT).apply()
    }

    override fun resetDemoCommunity() {
        val current = _users.value.firstOrNull { it.id == currentUserId } ?: loadLegacyCurrentUser()
        val bundle = SeedData.create(current)
        _users.value = bundle.users
        _posts.value = bundle.posts
        _comments.value = bundle.comments
        _followingIds.value = bundle.followingIds
        _notifications.value = bundle.notifications
        persistAll()
        socialPrefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
    }

    override fun clearAllPosts() {
        _posts.value = emptyList()
        _comments.value = emptyList()
        persistPosts()
        persistComments()
    }

    override fun getLocalStats(): LocalStats = LocalStats(
        usersCount = _users.value.size,
        postsCount = _posts.value.size,
        commentsCount = _comments.value.size,
        notificationsCount = _notifications.value.size
    )

    private fun pushNotification(
        type: NotificationType,
        actorId: String,
        message: String,
        postId: String? = null
    ) {
        val notification = AppNotification(
            id = "notif_${UUID.randomUUID()}",
            type = type,
            actorId = actorId,
            message = message,
            createdAt = System.currentTimeMillis(),
            postId = postId,
            isRead = true // Собственные действия сразу помечены прочитанными, чтобы не спамить бейдж
        )
        _notifications.value = (listOf(notification) + _notifications.value).take(60)
        persistNotifications()
    }

    private fun persistAll() {
        socialPrefs.edit()
            .putString(KEY_USERS, LocalJsonSerializer.usersToJson(_users.value))
            .putString(KEY_POSTS, LocalJsonSerializer.postsToJson(_posts.value))
            .putString(KEY_COMMENTS, LocalJsonSerializer.commentsToJson(_comments.value))
            .putString(KEY_FOLLOWING, LocalJsonSerializer.stringSetToJson(_followingIds.value))
            .putString(KEY_NOTIFICATIONS, LocalJsonSerializer.notificationsToJson(_notifications.value))
            .apply()
    }

    private fun persistUsers() {
        socialPrefs.edit().putString(KEY_USERS, LocalJsonSerializer.usersToJson(_users.value)).apply()
    }

    private fun persistPosts() {
        socialPrefs.edit().putString(KEY_POSTS, LocalJsonSerializer.postsToJson(_posts.value)).apply()
    }

    private fun persistComments() {
        socialPrefs.edit().putString(KEY_COMMENTS, LocalJsonSerializer.commentsToJson(_comments.value)).apply()
    }

    private fun persistFollowing() {
        socialPrefs.edit().putString(KEY_FOLLOWING, LocalJsonSerializer.stringSetToJson(_followingIds.value)).apply()
    }

    private fun persistNotifications() {
        socialPrefs.edit().putString(KEY_NOTIFICATIONS, LocalJsonSerializer.notificationsToJson(_notifications.value)).apply()
    }

    companion object {
        private const val PROFILE_PREFS_NAME = "suyziss_profile"
        private const val SOCIAL_PREFS_NAME = "suyziss_social_v1"

        private const val KEY_PROFILE_NAME = "name"
        private const val KEY_PROFILE_USERNAME = "username"
        private const val KEY_PROFILE_BIO = "bio"
        private const val KEY_PROFILE_AVATAR = "avatar"
        private const val KEY_THEME = "theme"
        private const val KEY_PRIVATE_ACCOUNT = "private_account"

        private const val KEY_INITIALIZED = "initialized"
        private const val KEY_USERS = "users_json"
        private const val KEY_POSTS = "posts_json"
        private const val KEY_COMMENTS = "comments_json"
        private const val KEY_FOLLOWING = "following_json"
        private const val KEY_NOTIFICATIONS = "notifications_json"
        private const val KEY_DRAFT = "draft_json"
    }
}
