package com.suyziss.feed.domain.model

enum class MainTab {
    Home,
    Discover,
    Create,
    Inbox,
    Profile
}

enum class AppTheme {
    System,
    Light,
    Dark
}

enum class FeedFilter(val label: String) {
    ForYou("Для вас"),
    Following("Подписки"),
    Trending("Тренды")
}

enum class PostMood(val emoji: String, val label: String) {
    Thought("💭", "Мысли"),
    Inspiration("✨", "Вдохновение"),
    Photo("📸", "Кадр"),
    Music("🎧", "Музыка"),
    Life("🌿", "Жизнь"),
    Question("❓", "Вопрос"),
    Progress("🚀", "Прогресс"),
    Humor("😄", "Юмор")
}

enum class ReactionType(val emoji: String, val label: String) {
    Heart("❤️", "Нравится"),
    Fire("🔥", "Огонь"),
    Idea("💡", "Идея"),
    Clap("👏", "Круто"),
    Laugh("😂", "Смешно")
}

enum class NotificationType {
    Like,
    Reaction,
    Comment,
    Reply,
    Follow,
    Repost,
    PollVote,
    System
}

enum class NotificationFilter(val label: String) {
    All("Все"),
    Likes("Реакции"),
    Comments("Комментарии"),
    Follows("Подписки"),
    Reposts("Репосты")
}

data class UserProfile(
    val id: String,
    val displayName: String,
    val username: String,
    val bio: String = "",
    val avatarUri: String = "",
    val accentHex: Long = 0xFFFF315B,
    val isVerified: Boolean = false,
    val isPrivate: Boolean = false,
    val isCurrentUser: Boolean = false,
    val pulseStatus: String = "",
    val pulseEmoji: String = "",
    val pulseUpdatedAt: Long = 0L,
    val joinedAt: Long = 0L,
    val followerCountBase: Int = 0,
    val followingCountBase: Int = 0
)

data class PollOption(
    val id: String,
    val text: String,
    val voterIds: List<String> = emptyList()
)

data class PostPoll(
    val question: String,
    val options: List<PollOption>,
    val endsAt: Long = 0L
) {
    val totalVotes: Int
        get() = options.sumOf { it.voterIds.size }
}

data class Post(
    val id: String,
    val authorId: String,
    val text: String,
    val imageUri: String = "",
    val mood: PostMood = PostMood.Thought,
    val tags: List<String> = emptyList(),
    val createdAt: Long,
    val isPrivate: Boolean = false,
    val isPinned: Boolean = false,
    val likedBy: Set<String> = emptySet(),
    val reactions: Map<String, ReactionType> = emptyMap(),
    val repostedBy: Set<String> = emptySet(),
    val bookmarkedBy: Set<String> = emptySet(),
    val poll: PostPoll? = null,
    val commentCount: Int = 0
)

data class Comment(
    val id: String,
    val postId: String,
    val authorId: String,
    val text: String,
    val createdAt: Long,
    val replyToCommentId: String? = null,
    val replyToUsername: String? = null,
    val likedBy: Set<String> = emptySet()
)

data class AppNotification(
    val id: String,
    val type: NotificationType,
    val actorId: String,
    val message: String,
    val createdAt: Long,
    val postId: String? = null,
    val isRead: Boolean = false
)

data class PostDraft(
    val text: String = "",
    val imageUri: String = "",
    val mood: PostMood = PostMood.Thought,
    val isPrivate: Boolean = false,
    val isPollEnabled: Boolean = false,
    val pollQuestion: String = "",
    val pollOptions: List<String> = listOf("", "")
)

data class SocialSettings(
    val theme: AppTheme = AppTheme.System,
    val privateAccount: Boolean = false
)

data class LocalStats(
    val usersCount: Int,
    val postsCount: Int,
    val commentsCount: Int,
    val notificationsCount: Int
)

object TagExtractor {
    private val hashtagRegex = Regex("#([\\p{L}\\p{N}_]{2,32})")
    private val mentionRegex = Regex("@([\\p{L}\\p{N}_.]{2,24})")

    fun extractHashtags(text: String): List<String> =
        hashtagRegex.findAll(text)
            .map { it.groupValues[1].lowercase() }
            .distinct()
            .toList()

    fun extractMentions(text: String): List<String> =
        mentionRegex.findAll(text)
            .map { it.groupValues[1].lowercase() }
            .distinct()
            .toList()
}
