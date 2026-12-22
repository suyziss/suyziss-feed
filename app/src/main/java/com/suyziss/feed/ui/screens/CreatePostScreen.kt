package com.suyziss.feed.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Poll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.suyziss.feed.domain.model.PostDraft
import com.suyziss.feed.domain.model.PostMood
import com.suyziss.feed.domain.model.UserProfile
import com.suyziss.feed.ui.components.UserAvatar
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun CreatePostScreen(
    currentUser: UserProfile?,
    draft: PostDraft,
    onDraftChange: (PostDraft) -> Unit,
    onPublish: (
        text: String,
        imageUri: String,
        mood: PostMood,
        isPrivate: Boolean,
        pollQuestion: String?,
        pollOptions: List<String>
    ) -> Unit
) {
    val context = LocalContext.current
    var text by remember(draft.text) { mutableStateOf(draft.text) }
    var imageUri by remember(draft.imageUri) { mutableStateOf(draft.imageUri) }
    var mood by remember(draft.mood) { mutableStateOf(draft.mood) }
    var isPrivate by remember(draft.isPrivate) { mutableStateOf(draft.isPrivate) }
    var isPollEnabled by remember(draft.isPollEnabled) { mutableStateOf(draft.isPollEnabled) }
    var pollQuestion by remember(draft.pollQuestion) { mutableStateOf(draft.pollQuestion) }
    var pollOptions by remember(draft.pollOptions) { mutableStateOf(draft.pollOptions.ifEmpty { listOf("", "") }) }

    LaunchedEffect(text, imageUri, mood, isPrivate, isPollEnabled, pollQuestion, pollOptions) {
        onDraftChange(
            PostDraft(
                text = text,
                imageUri = imageUri,
                mood = mood,
                isPrivate = isPrivate,
                isPollEnabled = isPollEnabled,
                pollQuestion = pollQuestion,
                pollOptions = pollOptions
            )
        )
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            imageUri = uri.toString()
        }
    }

    val validPollOptions = pollOptions.map { it.trim() }.filter { it.isNotBlank() }
    val pollValid = !isPollEnabled || (pollQuestion.isNotBlank() && validPollOptions.size >= 2)
    val canPublish = (text.isNotBlank() || imageUri.isNotBlank() || (isPollEnabled && pollValid)) && pollValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Новая запись", style = MaterialTheme.typography.headlineSmall)
            Button(
                onClick = {
                    onPublish(
                        text,
                        imageUri,
                        mood,
                        isPrivate,
                        if (isPollEnabled) pollQuestion else null,
                        if (isPollEnabled) validPollOptions else emptyList()
                    )
                    text = ""
                    imageUri = ""
                    mood = PostMood.Thought
                    isPrivate = false
                    isPollEnabled = false
                    pollQuestion = ""
                    pollOptions = listOf("", "")
                },
                enabled = canPublish,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = SuyzissColors.Coral)
            ) {
                Text("Опубликовать", fontWeight = FontWeight.SemiBold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatar(user = currentUser, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(currentUser?.displayName ?: "SUYZISS", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (isPrivate) "Видна только вам в профиле" else "Публичная запись · Лента",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(1000) },
                        placeholder = { Text("Чем хотите поделиться? Используйте #хештеги и @упоминания") },
                        minLines = 4,
                        maxLines = 8,
                        supportingText = { Text("${text.length}/1000 · Черновик сохраняется автоматически") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    if (imageUri.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = "Выбранное фото",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(30.dp)
                                    .clickable { imageUri = "" }
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Убрать фото", tint = Color.White, modifier = Modifier.padding(6.dp))
                            }
                        }
                    }
                }
            }

            // Mood selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Настроение / тема", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PostMood.entries.forEach { item ->
                        val selected = mood == item
                        Surface(
                            color = if (selected) SuyzissColors.Coral else MaterialTheme.colorScheme.surface,
                            contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(50),
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { mood = item }
                        ) {
                            Text(
                                text = "${item.emoji} ${item.label}",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Quick tag helpers
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("#suyzissfeed", "#мысли", "#дизайн", "#разработка", "#музыка", "#жизнь").forEach { tag ->
                    Surface(
                        color = SuyzissColors.CoralSoft,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                if (!text.contains(tag, ignoreCase = true)) {
                                    text = if (text.isBlank()) "$tag " else "$text $tag "
                                }
                            }
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = SuyzissColors.Coral,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Attachment buttons
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { imagePicker.launch(arrayOf("image/*")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Image, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (imageUri.isBlank()) "Добавить фото" else "Заменить фото")
                }
                OutlinedButton(
                    onClick = { isPollEnabled = !isPollEnabled },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Poll, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPollEnabled) "Убрать опрос" else "Добавить опрос")
                }
            }

            // Poll builder
            if (isPollEnabled) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Интерактивный опрос", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = pollQuestion,
                            onValueChange = { pollQuestion = it.take(120) },
                            label = { Text("Вопрос") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        pollOptions.forEachIndexed { idx, value ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { next ->
                                        pollOptions = pollOptions.toMutableList().also { it[idx] = next.take(60) }
                                    },
                                    label = { Text("Вариант ${idx + 1}") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                if (pollOptions.size > 2) {
                                    IconButton(onClick = {
                                        pollOptions = pollOptions.toMutableList().also { it.removeAt(idx) }
                                    }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Удалить вариант")
                                    }
                                }
                            }
                        }
                        if (pollOptions.size < 4) {
                            TextButton(onClick = { pollOptions = pollOptions + "" }) {
                                Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Добавить вариант")
                            }
                        }
                    }
                }
            }

            // Visibility switch
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isPrivate) Icons.Filled.Lock else Icons.Filled.Public,
                        contentDescription = null,
                        tint = if (isPrivate) SuyzissColors.Coral else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Приватная запись", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Сохранится во вкладке «Приватные» вашего профиля",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                }
            }
        }
    }
}
