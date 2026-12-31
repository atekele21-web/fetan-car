package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.DrawResult
import com.example.model.DrawSchedule
import com.example.model.TicketCheckOutcome
import com.example.ui.components.CarPhoto
import com.example.ui.components.CobaltSecondaryButton
import com.example.ui.components.formatCountdown
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusConfirmedBg
import com.example.ui.theme.StatusConfirmedInk
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunOrangeSoft

@Composable
fun DrawsScreen(
    upcomingDraws: List<DrawSchedule>,
    completedDraws: List<DrawResult>,
    checkQuery: String,
    checkOutcomes: List<TicketCheckOutcome>,
    nowEpochMs: Long,
    strings: AppStrings,
    onCheckQueryChange: (String) -> Unit,
    onRunCheck: () -> Unit,
    onOpenCampaign: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp).align(Alignment.CenterHorizontally).padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = strings.drawsTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).testTag("draws_list"),
            ) {
                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = strings.checkResultTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = checkQuery,
                                    onValueChange = onCheckQueryChange,
                                    placeholder = { Text(strings.checkResultHint) },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CobaltBlue) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CobaltBlue, unfocusedBorderColor = StudioOutline),
                                    modifier = Modifier.weight(1f).testTag("check_ticket_input"),
                                )
                                CobaltSecondaryButton(text = strings.checkButton, onClick = onRunCheck, enabled = checkQuery.isNotBlank(), testTag = "check_ticket_button")
                            }
                            if (checkOutcomes.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    checkOutcomes.forEach { outcome ->
                                        val bg = if (outcome.isWinner) StatusConfirmedBg else StudioCanvas
                                        val fg = if (outcome.isWinner) StatusConfirmedInk else InkSecondary
                                        Surface(color = bg, shape = RoundedCornerShape(12.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(text = outcome.campaignName, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = InkPrimary)
                                                Text(
                                                    text = if (outcome.isWinner) "${strings.winnerBadge}${outcome.ticketNumber}" else "${strings.winningNumberLabel}: #${outcome.winningNumber}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = fg,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Text(text = strings.upcomingDraws, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary, modifier = Modifier.padding(top = 4.dp))
                }
                items(upcomingDraws, key = { it.id }) { schedule ->
                    UpcomingDrawCard(schedule = schedule, nowEpochMs = nowEpochMs, strings = strings, onClick = { onOpenCampaign(schedule.campaignId) })
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = strings.completedDraws, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                        Surface(color = CobaltBlueSoft, shape = RoundedCornerShape(50)) {
                            Text(text = strings.previewRecordTag, style = MaterialTheme.typography.labelSmall, color = CobaltBlue, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
                items(completedDraws, key = { it.id }) { result ->
                    CompletedDrawCard(result = result, strings = strings)
                }
            }
        }
    }
}

@Composable
private fun UpcomingDrawCard(schedule: DrawSchedule, nowEpochMs: Long, strings: AppStrings, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CarPhoto(imageRes = schedule.car.imageRes, contentDescription = schedule.car.name, aspectRatioValue = 1.2f, modifier = Modifier.width(108.dp).clip(RoundedCornerShape(14.dp)))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(text = schedule.car.shortName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(13.dp))
                    Text(text = schedule.drawDateLabel, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
                Surface(color = CobaltBlueSoft, shape = RoundedCornerShape(10.dp)) {
                    Text(text = formatCountdown(schedule.drawDateEpochMs, nowEpochMs, strings), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CobaltBlue, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
        }
    }
}

@Composable
private fun CompletedDrawCard(result: DrawResult, strings: AppStrings) {
    Surface(shape = RoundedCornerShape(20.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CarPhoto(imageRes = result.car.imageRes, contentDescription = result.car.name, aspectRatioValue = 1.2f, modifier = Modifier.width(108.dp).clip(RoundedCornerShape(14.dp)))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(text = result.car.shortName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Surface(color = SunOrangeSoft, shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunOrange, modifier = Modifier.size(14.dp))
                        Text(text = "${strings.winningNumberLabel} #${result.winningTicketNumber}", style = MaterialTheme.typography.labelLarge, color = SunOrange)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(13.dp))
                    Text(text = "${result.winnerMaskedName} · ${result.winnerCity}", style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(text = result.drawDateLabel, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
            }
        }
    }
}
