package com.suyziss.feed.data.local

import com.suyziss.feed.domain.model.AppNotification
import com.suyziss.feed.domain.model.Comment
import com.suyziss.feed.domain.model.NotificationType
import com.suyziss.feed.domain.model.PollOption
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.PostMood
import com.suyziss.feed.domain.model.PostPoll
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.TagExtractor
import com.suyziss.feed.domain.model.UserProfile

data class SeedBundle(
    val users: List<UserProfile>,
    val posts: List<Post>,
    val comments: List<Comment>,
    val followingIds: Set<String>,
    val notifications: List<AppNotification>
)

object SeedData {
    const val CURRENT_USER_ID = "user_me"

    fun create(currentUser: UserProfile, now: Long = System.currentTimeMillis()): SeedBundle {
        val minute = 60_000L
        val hour = 60 * minute
        val day = 24 * hour

        val authors = listOf(
            currentUser.copy(
                id = CURRENT_USER_ID,
                isCurrentUser = true,
                pulseEmoji = currentUser.pulseEmoji.ifBlank { "🚀" },
                pulseStatus = currentUser.pulseStatus.ifBlank { "Строю Suyziss Feed" },
                pulseUpdatedAt = if (currentUser.pulseUpdatedAt == 0L) now - 15 * minute else currentUser.pulseUpdatedAt,
                joinedAt = if (currentUser.joinedAt == 0L) now - 12 * day else currentUser.joinedAt
            ),
            UserProfile(
                id = "user_alisa",
                displayName = "Алиса Ветрова",
                username = "alisa.design",
                bio = "UI/UX дизайнер · собираю визуальные заметки, интерфейсы и утренний кофе ☕",
                accentHex = 0xFF168BFF,
                isVerified = true,
                pulseEmoji = "🎨",
                pulseStatus = "Перебираю палитры",
                pulseUpdatedAt = now - 22 * minute,
                joinedAt = now - 40 * day,
                followerCountBase = 1280,
                followingCountBase = 142
            ),
            UserProfile(
                id = "user_timur",
                displayName = "Тимур Каримов",
                username = "timur.dev",
                bio = "Android & Kotlin · пишу про чистую архитектуру и пет-проекты",
                accentHex = 0xFF00B894,
                isVerified = true,
                pulseEmoji = "⌨️",
                pulseStatus = "Compose > XML",
                pulseUpdatedAt = now - 48 * minute,
                joinedAt = now - 58 * day,
                followerCountBase = 940,
                followingCountBase = 88
            ),
            UserProfile(
                id = "user_mira",
                displayName = "Мира Садыкова",
                username = "mira.waves",
                bio = "Ночные плейлисты, плёнка 35mm и истории из поездок 🌙",
                accentHex = 0xFF9B59B6,
                isVerified = false,
                pulseEmoji = "🎧",
                pulseStatus = "Lo-fi & дождь",
                pulseUpdatedAt = now - 90 * minute,
                joinedAt = now - 29 * day,
                followerCountBase = 415,
                followingCountBase = 210
            ),
            UserProfile(
                id = "user_dan",
                displayName = "Даниил Орлов",
                username = "dan.notes",
                bio = "Короткие мысли о продуктах, книгах и привычках. Без шума.",
                accentHex = 0xFFFF7A00,
                isVerified = false,
                pulseEmoji = "📚",
                pulseStatus = "Читаю перед сном",
                pulseUpdatedAt = now - 3 * hour,
                joinedAt = now - 65 * day,
                followerCountBase = 630,
                followingCountBase = 74
            )
        )

        val p1Text = "Запустили первый живой каркас #suyzissfeed! Теперь есть лента, пульсы, реакции, опросы и полноценные профили. Как вам направление дизайна? Пишите идеи в комменты 👇"
        val p2Text = "Поймала себя на мысли, что лучшие соцсети — это не бесконечный шум, а место, куда приятно зайти на 5 минут вечером. Очень нравится минималистичный ритм карточек и живые #пульсы. #дизайн #ux"
        val p3Text = "Короткий опрос для тех, кто сидит в мобильных приложениях каждый день. Какую фичу ждёте в Suyziss Feed следующей? #суйзисс #опрос"
        val p4Text = "Совет дня по #kotlin и Compose: если состояние ленты и профиля с самого старта сидит за чистым `SocialRepository`, то потом подключить сервер и WebSocket можно буквально без переписывания экранов. #разработка #android"
        val p5Text = "Собрала вечерний плейлист на прогулку по городу. Если у вас есть трек, который мгновенно меняет настроение — делитесь в комментариях! #музыка #вайб"
        val p6Text = "Мини-правило, которое сильно разгружает голову: один фокус на утро, одна небольшая победа до обеда и 20 минут без экрана перед сном. #мысли #продуктивность"

        val posts = listOf(
            Post(
                id = "post_1",
                authorId = "user_alisa",
                text = p1Text,
                mood = PostMood.Inspiration,
                tags = TagExtractor.extractHashtags(p1Text),
                createdAt = now - 25 * minute,
                isPinned = false,
                likedBy = setOf("user_timur", "user_mira", "user_dan"),
                reactions = mapOf(
                    "user_timur" to ReactionType.Fire,
                    "user_mira" to ReactionType.Heart,
                    "user_dan" to ReactionType.Clap
                ),
                repostedBy = setOf("user_timur"),
                commentCount = 2
            ),
            Post(
                id = "post_2",
                authorId = "user_timur",
                text = p3Text,
                mood = PostMood.Question,
                tags = TagExtractor.extractHashtags(p3Text),
                createdAt = now - 55 * minute,
                likedBy = setOf("user_alisa", "user_mira"),
                reactions = mapOf(
                    "user_alisa" to ReactionType.Idea,
                    "user_mira" to ReactionType.Fire
                ),
                poll = PostPoll(
                    question = "Что добавить следующим этапом?",
                    options = listOf(
                        PollOption("opt_dm", "Личные сообщения (чаты)", listOf("user_alisa", "user_mira")),
                        PollOption("opt_media", "Карусель фото и видео", listOf("user_dan")),
                        PollOption("opt_folders", "Папки для избранного", listOf("user_timur")),
                        PollOption("opt_sync", "Облачная синхронизация", listOf())
                    )
                ),
                commentCount = 1
            ),
            Post(
                id = "post_3",
                authorId = "user_alisa",
                text = p2Text,
                mood = PostMood.Thought,
                tags = TagExtractor.extractHashtags(p2Text),
                createdAt = now - 2 * hour,
                likedBy = setOf("user_dan", "user_mira"),
                reactions = mapOf(
                    "user_dan" to ReactionType.Idea,
                    "user_mira" to ReactionType.Heart
                ),
                commentCount = 1
            ),
            Post(
                id = "post_4",
                authorId = "user_timur",
                text = p4Text,
                mood = PostMood.Progress,
                tags = TagExtractor.extractHashtags(p4Text),
                createdAt = now - 5 * hour,
                likedBy = setOf("user_alisa", "user_dan"),
                reactions = mapOf(
                    "user_alisa" to ReactionType.Clap,
                    "user_dan" to ReactionType.Fire
                ),
                repostedBy = setOf("user_alisa"),
                bookmarkedBy = setOf("user_alisa"),
                commentCount = 0
            ),
            Post(
                id = "post_5",
                authorId = "user_mira",
                text = p5Text,
                mood = PostMood.Music,
                tags = TagExtractor.extractHashtags(p5Text),
                createdAt = now - 9 * hour,
                likedBy = setOf("user_alisa", "user_timur", "user_dan"),
                reactions = mapOf(
                    "user_alisa" to ReactionType.Heart,
                    "user_timur" to ReactionType.Laugh
                ),
                commentCount = 1
            ),
            Post(
                id = "post_6",
                authorId = "user_dan",
                text = p6Text,
                mood = PostMood.Life,
                tags = TagExtractor.extractHashtags(p6Text),
                createdAt = now - 20 * hour,
                likedBy = setOf("user_mira"),
                reactions = mapOf(
                    "user_mira" to ReactionType.Idea
                ),
                commentCount = 0
            )
        )

        val comments = listOf(
            Comment(
                id = "cmt_1",
                postId = "post_1",
                authorId = "user_timur",
                text = "Очень свежо смотрится! Особенно зашла идея с пульсами сверху и плавающим доком.",
                createdAt = now - 19 * minute,
                likedBy = setOf("user_alisa")
            ),
            Comment(
                id = "cmt_2",
                postId = "post_1",
                authorId = "user_mira",
                text = "Поддерживаю, хочется поскорее увидеть ещё и личные чаты 🔥",
                createdAt = now - 11 * minute,
                replyToCommentId = "cmt_1",
                replyToUsername = "timur.dev",
                likedBy = setOf("user_alisa", "user_timur")
            ),
            Comment(
                id = "cmt_3",
                postId = "post_2",
                authorId = "user_alisa",
                text = "Однозначно голосую за чаты и обмен постами внутри!",
                createdAt = now - 40 * minute,
                likedBy = setOf("user_timur")
            ),
            Comment(
                id = "cmt_4",
                postId = "post_3",
                authorId = "user_dan",
                text = "Да, спокойная лента без агрессивных алгоритмов — это прям глоток воздуха.",
                createdAt = now - 80 * minute,
                likedBy = setOf("user_alisa")
            ),
            Comment(
                id = "cmt_5",
                postId = "post_5",
                authorId = "user_timur",
                text = "Я обычно включаю что-то из синтвейва, когда еду вечером домой 🌌",
                createdAt = now - 7 * hour,
                likedBy = setOf("user_mira")
            )
        )

        val followingIds = setOf("user_alisa", "user_timur")

        val notifications = listOf(
            AppNotification(
                id = "notif_welcome",
                type = NotificationType.System,
                actorId = "user_alisa",
                message = "Добро пожаловать в обновлённый Suyziss Feed! Попробуйте создать пост, опрос или обновить свой пульс.",
                createdAt = now - 10 * minute,
                postId = "post_1",
                isRead = false
            ),
            AppNotification(
                id = "notif_follow_1",
                type = NotificationType.Follow,
                actorId = "user_alisa",
                message = "подписалась на ваши обновления",
                createdAt = now - 35 * minute,
                isRead = false
            ),
            AppNotification(
                id = "notif_poll_1",
                type = NotificationType.PollVote,
                actorId = "user_timur",
                message = "открыл опрос о следующем этапе Suyziss Feed",
                createdAt = now - 52 * minute,
                postId = "post_2",
                isRead = true
            )
        )

        return SeedBundle(
            users = authors,
            posts = posts,
            comments = comments,
            followingIds = followingIds,
            notifications = notifications
        )
    }
}
