package com.suyziss.feed.domain.repository

import com.suyziss.feed.domain.model.AppNotification
import com.suyziss.feed.domain.model.AppTheme
import com.suyziss.feed.domain.model.Comment
import com.suyziss.feed.domain.model.LocalStats
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.PostDraft
import com.suyziss.feed.domain.model.PostMood
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.SocialSettings
import com.suyziss.feed.domain.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

/**
 * Единый контракт данных Suyziss Feed.
 * Сейчас реализован поверх локального хранилища ([com.suyziss.feed.data.local.LocalSocialRepository]).
 * В будущем без переделки UI сюда подключается удалённый API + Room-кэш + WebSocket.
 */
interface SocialRepository {
    val currentUserId: String
    val users: StateFlow<List<UserProfile>>
    val posts: StateFlow<List<Post>>
    val comments: StateFlow<List<Comment>>
    val followingIds: StateFlow<Set<String>>
    val notifications: StateFlow<List<AppNotification>>
    val settings: StateFlow<SocialSettings>
    val draft: StateFlow<PostDraft>

    // Профиль и настройки
    fun updateCurrentUserProfile(displayName: String, username: String, bio: String, avatarUri: String)
    fun updatePulseStatus(emoji: String, status: String)
    fun updateTheme(theme: AppTheme)
    fun updatePrivateAccount(isPrivate: Boolean)

    // Подписки
    fun toggleFollow(targetUserId: String)
    fun isFollowing(targetUserId: String): Boolean
    fun getFollowerCount(userId: String): Int
    fun getFollowingCount(userId: String): Int

    // Публикации
    fun createPost(
        text: String,
        imageUri: String,
        mood: PostMood,
        isPrivate: Boolean,
        pollQuestion: String?,
        pollOptions: List<String>
    ): Post
    fun deletePost(postId: String)
    fun togglePinPost(postId: String)

    // Реакции и взаимодействия
    fun toggleLike(postId: String)
    fun setReaction(postId: String, reaction: ReactionType)
    fun toggleRepost(postId: String)
    fun toggleBookmark(postId: String)
    fun voteInPoll(postId: String, optionId: String)

    // Комментарии
    fun addComment(postId: String, text: String, replyToCommentId: String? = null, replyToUsername: String? = null): Comment
    fun toggleCommentLike(commentId: String)
    fun deleteComment(commentId: String)

    // Уведомления
    fun markNotificationRead(notificationId: String)
    fun markAllNotificationsRead()
    fun clearNotifications()

    // Черновик
    fun saveDraft(draft: PostDraft)
    fun clearDraft()

    // Управление локальными данными
    fun resetDemoCommunity()
    fun clearAllPosts()
    fun getLocalStats(): LocalStats
}
