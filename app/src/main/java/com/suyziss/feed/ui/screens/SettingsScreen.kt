package com.suyziss.feed.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suyziss.feed.domain.model.AppTheme
import com.suyziss.feed.domain.model.LocalStats
import com.suyziss.feed.ui.theme.SuyzissColors

@Composable
fun SettingsScreen(
    privateAccount: Boolean,
    onPrivateAccountChange: (Boolean) -> Unit,
    theme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
    stats: LocalStats,
    onResetDemoCommunity: () -> Unit,
    onClearAllPosts: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("Назад") }
            Text(
                "Настройки и конфиденциальность",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            SettingsSectionTitle("КОНФИДЕНЦИАЛЬНОСТЬ")
            ListItem(
                headlineContent = { Text("Закрытый аккаунт") },
                supportingContent = { Text("Только одобренные подписчики смогут видеть твои публикации.") },
                leadingContent = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingContent = { Switch(checked = privateAccount, onCheckedChange = onPrivateAccountChange) }
            )

            Spacer(Modifier.height(14.dp))
            SettingsSectionTitle("ОФОРМЛЕНИЕ")
            Text(
                "Тема приложения",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
            )
            AppTheme.entries.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onThemeChange(option) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = theme == option, onClick = { onThemeChange(option) })
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when (option) {
                            AppTheme.System -> "Системная"
                            AppTheme.Light -> "Светлая"
                            AppTheme.Dark -> "Тёмная"
                        }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            SettingsSectionTitle("ЛОКАЛЬНОЕ ХРАНИЛИЩЕ")
            Text(
                text = "Авторов: ${stats.usersCount} · Постов: ${stats.postsCount} · Комментариев: ${stats.commentsCount} · Событий: ${stats.notificationsCount}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            ListItem(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onResetDemoCommunity() },
                headlineContent = { Text("Восстановить стартовое сообщество") },
                supportingContent = { Text("Вернёт демо-авторов и стартовые посты, сохранив ваш профиль") },
                leadingContent = { Icon(Icons.Default.RestartAlt, contentDescription = null) }
            )
            ListItem(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { confirmClear = true },
                headlineContent = { Text("Очистить все публикации", color = SuyzissColors.Coral) },
                supportingContent = { Text("Удалит все посты и комментарии локально") },
                leadingContent = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = SuyzissColors.Coral) }
            )

            Spacer(Modifier.height(14.dp))
            SettingsSectionTitle("ПОДДЕРЖКА")
            ListItem(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/suyziss"))
                        context.startActivity(intent)
                    },
                headlineContent = { Text("Поддержка и обратная связь") },
                supportingContent = { Text("@suyziss") },
                leadingContent = { Icon(Icons.Default.SupportAgent, contentDescription = null) },
                trailingContent = { Text("↗", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            )

            Spacer(Modifier.height(16.dp))
            Text(
                "SUYZISS FEED · Локальная платформа · Готова к подключению сервера",
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Очистить публикации?") },
            text = { Text("Все локальные посты и комментарии будут удалены. Профиль и тема сохранятся.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllPosts()
                        confirmClear = false
                    }
                ) { Text("Удалить", color = SuyzissColors.Coral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        title,
        modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 2.dp),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.2.sp,
        fontWeight = FontWeight.SemiBold
    )
}
