package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.AppNotification
import com.example.model.NotificationCategory
import com.example.model.NotificationPreferences
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite
import com.example.ui.theme.SunOrange

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    preferences: NotificationPreferences,
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onUpdatePreferences: (NotificationPreferences) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        SubScreenHeader(
            title = strings.notificationsTitle,
            onBack = onBack,
            trailing = {
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead, modifier = Modifier.testTag("mark_all_read_button")) {
                        Text(strings.markAllRead, color = CobaltBlue)
                    }
                }
            },
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            ) {
                if (notifications.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                            Text(strings.noNotifications, color = InkSecondary)
                        }
                    }
                } else {
                    items(notifications, key = { it.id }) { item ->
                        NotificationRowCard(item = item, language = language)
                    }
                }
                item {
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(text = strings.notificationPrefsTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary, modifier = Modifier.padding(vertical = 4.dp))
                    Surface(shape = RoundedCornerShape(20.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            PrefToggleRow(strings.prefNewCars, preferences.newCarAlerts) { onUpdatePreferences(preferences.copy(newCarAlerts = it)) }
                            HorizontalDivider(color = StudioOutline)
                            PrefToggleRow(strings.prefPayments, preferences.paymentUpdates) { onUpdatePreferences(preferences.copy(paymentUpdates = it)) }
                            HorizontalDivider(color = StudioOutline)
                            PrefToggleRow(strings.prefDrawReminders, preferences.drawReminders) { onUpdatePreferences(preferences.copy(drawReminders = it)) }
                            HorizontalDivider(color = StudioOutline)
                            PrefToggleRow(strings.prefDrawResults, preferences.drawResults) { onUpdatePreferences(preferences.copy(drawResults = it)) }
                            HorizontalDivider(color = StudioOutline)
                            PrefToggleRow(strings.prefDailyDigest, preferences.dailyDigest) { onUpdatePreferences(preferences.copy(dailyDigest = it)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRowCard(item: AppNotification, language: AppLanguage) {
    val icon = when (item.category) {
        NotificationCategory.NEW_CAR -> Icons.Rounded.DirectionsCar
        NotificationCategory.PAYMENT_UPDATE -> Icons.Rounded.Payments
        NotificationCategory.TICKET_CONFIRMATION -> Icons.Rounded.CheckCircle
        NotificationCategory.DRAW_REMINDER -> Icons.Rounded.Schedule
        NotificationCategory.DRAW_RESULT -> Icons.Rounded.EmojiEvents
        NotificationCategory.DAILY_UPDATE -> Icons.Rounded.Campaign
    }
    Surface(shape = RoundedCornerShape(18.dp), color = StudioWhite, border = BorderStroke(1.dp, if (item.isRead) StudioOutline else CobaltBlue.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(if (item.isRead) StudioCanvas else CobaltBlueSoft), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = CobaltBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = if (language == AppLanguage.AMHARIC) item.titleAm else item.titleEn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary, modifier = Modifier.weight(1f))
                    if (!item.isRead) Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SunOrange))
                }
                Text(text = if (language == AppLanguage.AMHARIC) item.bodyAm else item.bodyEn, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                Text(text = item.timestampLabel, style = MaterialTheme.typography.labelSmall, color = InkSecondary.copy(alpha = 0.75f))
            }
        }
    }
}

@Composable
private fun PrefToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = InkPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = StudioWhite, checkedTrackColor = CobaltBlue))
    }
}
