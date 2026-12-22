package com.suyziss.feed.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun UserAvatar(
    user: UserProfile?,
    size: Dp = 42.dp,
    showRing: Boolean = false,
    ringColor: Color = SuyzissColors.Coral,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = Color(user?.accentHex ?: 0xFFFF315B)
    val initials = buildInitials(user?.displayName.orEmpty().ifBlank { user?.username.orEmpty() })
    val clickMod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier

    Box(
        modifier = clickMod
            .size(if (showRing) size + 6.dp else size)
            .then(
                if (showRing) {
                    Modifier
                        .clip(CircleShape)
                        .border(2.dp, ringColor, CircleShape)
                        .padding(3.dp)
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(accent, accent.copy(alpha = 0.65f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!user?.avatarUri.isNullOrBlank()) {
            AsyncImage(
                model = user?.avatarUri,
                contentDescription = "Аватар ${user?.displayName}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp
            )
        }
    }
}

private fun buildInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
        parts.size == 1 && parts[0].length >= 2 -> parts[0].take(2).uppercase()
        parts.size == 1 -> parts[0].take(1).uppercase()
        else -> "S"
    }
}
