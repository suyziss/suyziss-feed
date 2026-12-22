package com.suyziss.feed.data.local

import com.suyziss.feed.domain.model.AppNotification
import com.suyziss.feed.domain.model.Comment
import com.suyziss.feed.domain.model.NotificationType
import com.suyziss.feed.domain.model.PollOption
import com.suyziss.feed.domain.model.Post
import com.suyziss.feed.domain.model.PostDraft
import com.suyziss.feed.domain.model.PostMood
import com.suyziss.feed.domain.model.PostPoll
import com.suyziss.feed.domain.model.ReactionType
import com.suyziss.feed.domain.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

object LocalJsonSerializer {

    fun usersToJson(users: List<UserProfile>): String {
        val arr = JSONArray()
        users.forEach { u ->
            arr.put(
                JSONObject().apply {
                    put("id", u.id)
                    put("displayName", u.displayName)
                    put("username", u.username)
                    put("bio", u.bio)
                    put("avatarUri", u.avatarUri)
                    put("accentHex", u.accentHex)
                    put("isVerified", u.isVerified)
                    put("isPrivate", u.isPrivate)
                    put("isCurrentUser", u.isCurrentUser)
                    put("pulseStatus", u.pulseStatus)
                    put("pulseEmoji", u.pulseEmoji)
                    put("pulseUpdatedAt", u.pulseUpdatedAt)
                    put("joinedAt", u.joinedAt)
                    put("followerCountBase", u.followerCountBase)
                    put("followingCountBase", u.followingCountBase)
                }
            )
        }
        return arr.toString()
    }

    fun usersFromJson(raw: String?): List<UserProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        UserProfile(
                            id = o.getString("id"),
                            displayName = o.optString("displayName", ""),
                            username = o.optString("username", ""),
                            bio = o.optString("bio", ""),
                            avatarUri = o.optString("avatarUri", ""),
                            accentHex = o.optLong("accentHex", 0xFFFF315B),
                            isVerified = o.optBoolean("isVerified", false),
                            isPrivate = o.optBoolean("isPrivate", false),
                            isCurrentUser = o.optBoolean("isCurrentUser", false),
                            pulseStatus = o.optString("pulseStatus", ""),
                            pulseEmoji = o.optString("pulseEmoji", ""),
                            pulseUpdatedAt = o.optLong("pulseUpdatedAt", 0L),
                            joinedAt = o.optLong("joinedAt", 0L),
                            followerCountBase = o.optInt("followerCountBase", 0),
                            followingCountBase = o.optInt("followingCountBase", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun postsToJson(posts: List<Post>): String {
        val arr = JSONArray()
        posts.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("authorId", p.authorId)
                    put("text", p.text)
                    put("imageUri", p.imageUri)
                    put("mood", p.mood.name)
                    put("tags", JSONArray(p.tags))
                    put("createdAt", p.createdAt)
                    put("isPrivate", p.isPrivate)
                    put("isPinned", p.isPinned)
                    put("likedBy", JSONArray(p.likedBy.toList()))
                    put("repostedBy", JSONArray(p.repostedBy.toList()))
                    put("bookmarkedBy", JSONArray(p.bookmarkedBy.toList()))
                    put("commentCount", p.commentCount)
                    val reactionsObj = JSONObject()
                    p.reactions.forEach { (uid, r) -> reactionsObj.put(uid, r.name) }
                    put("reactions", reactionsObj)
                    p.poll?.let { poll ->
                        val optionsArr = JSONArray()
                        poll.options.forEach { opt ->
                            optionsArr.put(
                                JSONObject().apply {
                                    put("id", opt.id)
                                    put("text", opt.text)
                                    put("voterIds", JSONArray(opt.voterIds))
                                }
                            )
                        }
                        put(
                            "poll",
                            JSONObject().apply {
                                put("question", poll.question)
                                put("endsAt", poll.endsAt)
                                put("options", optionsArr)
                            }
                        )
                    }
                }
            )
        }
        return arr.toString()
    }

    fun postsFromJson(raw: String?): List<Post> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val reactionsObj = o.optJSONObject("reactions")
                    val reactionsMap = buildMap<String, ReactionType> {
                        if (reactionsObj != null) {
                            val keys = reactionsObj.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                val v = reactionsObj.optString(k)
                                runCatching { ReactionType.valueOf(v) }.getOrNull()?.let { put(k, it) }
                            }
                        }
                    }
                    val pollObj = o.optJSONObject("poll")
                    val poll = pollObj?.let { po ->
                        val optsArr = po.optJSONArray("options") ?: JSONArray()
                        val options = buildList(optsArr.length()) {
                            for (j in 0 until optsArr.length()) {
                                val oo = optsArr.getJSONObject(j)
                                add(
                                    PollOption(
                                        id = oo.getString("id"),
                                        text = oo.optString("text", ""),
                                        voterIds = oo.optJSONArray("voterIds").toStringList()
                                    )
                                )
                            }
                        }
                        PostPoll(
                            question = po.optString("question", ""),
                            options = options,
                            endsAt = po.optLong("endsAt", 0L)
                        )
                    }
                    add(
                        Post(
                            id = o.getString("id"),
                            authorId = o.getString("authorId"),
                            text = o.optString("text", ""),
                            imageUri = o.optString("imageUri", ""),
                            mood = runCatching { PostMood.valueOf(o.optString("mood")) }.getOrDefault(PostMood.Thought),
                            tags = o.optJSONArray("tags").toStringList(),
                            createdAt = o.optLong("createdAt", 0L),
                            isPrivate = o.optBoolean("isPrivate", false),
                            isPinned = o.optBoolean("isPinned", false),
                            likedBy = o.optJSONArray("likedBy").toStringList().toSet(),
                            reactions = reactionsMap,
                            repostedBy = o.optJSONArray("repostedBy").toStringList().toSet(),
                            bookmarkedBy = o.optJSONArray("bookmarkedBy").toStringList().toSet(),
                            poll = poll,
                            commentCount = o.optInt("commentCount", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun commentsToJson(comments: List<Comment>): String {
        val arr = JSONArray()
        comments.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("postId", c.postId)
                    put("authorId", c.authorId)
                    put("text", c.text)
                    put("createdAt", c.createdAt)
                    if (c.replyToCommentId != null) put("replyToCommentId", c.replyToCommentId)
                    if (c.replyToUsername != null) put("replyToUsername", c.replyToUsername)
                    put("likedBy", JSONArray(c.likedBy.toList()))
                }
            )
        }
        return arr.toString()
    }

    fun commentsFromJson(raw: String?): List<Comment> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        Comment(
                            id = o.getString("id"),
                            postId = o.getString("postId"),
                            authorId = o.getString("authorId"),
                            text = o.optString("text", ""),
                            createdAt = o.optLong("createdAt", 0L),
                            replyToCommentId = o.optString("replyToCommentId").ifBlank { null },
                            replyToUsername = o.optString("replyToUsername").ifBlank { null },
                            likedBy = o.optJSONArray("likedBy").toStringList().toSet()
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun notificationsToJson(notifications: List<AppNotification>): String {
        val arr = JSONArray()
        notifications.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("type", n.type.name)
                    put("actorId", n.actorId)
                    put("message", n.message)
                    put("createdAt", n.createdAt)
                    if (n.postId != null) put("postId", n.postId)
                    put("isRead", n.isRead)
                }
            )
        }
        return arr.toString()
    }

    fun notificationsFromJson(raw: String?): List<AppNotification> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        AppNotification(
                            id = o.getString("id"),
                            type = runCatching { NotificationType.valueOf(o.optString("type")) }.getOrDefault(NotificationType.System),
                            actorId = o.optString("actorId", SeedData.CURRENT_USER_ID),
                            message = o.optString("message", ""),
                            createdAt = o.optLong("createdAt", 0L),
                            postId = o.optString("postId").ifBlank { null },
                            isRead = o.optBoolean("isRead", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun stringSetToJson(items: Set<String>): String = JSONArray(items.toList()).toString()

    fun stringSetFromJson(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching { JSONArray(raw).toStringList().toSet() }.getOrDefault(emptySet())
    }

    fun draftToJson(draft: PostDraft): String =
        JSONObject().apply {
            put("text", draft.text)
            put("imageUri", draft.imageUri)
            put("mood", draft.mood.name)
            put("isPrivate", draft.isPrivate)
            put("isPollEnabled", draft.isPollEnabled)
            put("pollQuestion", draft.pollQuestion)
            put("pollOptions", JSONArray(draft.pollOptions))
        }.toString()

    fun draftFromJson(raw: String?): PostDraft {
        if (raw.isNullOrBlank()) return PostDraft()
        return runCatching {
            val o = JSONObject(raw)
            val opts = o.optJSONArray("pollOptions").toStringList()
            PostDraft(
                text = o.optString("text", ""),
                imageUri = o.optString("imageUri", ""),
                mood = runCatching { PostMood.valueOf(o.optString("mood")) }.getOrDefault(PostMood.Thought),
                isPrivate = o.optBoolean("isPrivate", false),
                isPollEnabled = o.optBoolean("isPollEnabled", false),
                pollQuestion = o.optString("pollQuestion", ""),
                pollOptions = if (opts.size >= 2) opts else listOf("", "")
            )
        }.getOrDefault(PostDraft())
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (i in 0 until length()) {
                val value = optString(i, "")
                if (value.isNotEmpty() || true) add(value)
            }
        }
    }
}
