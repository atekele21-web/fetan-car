package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.localization.formatBirr
import com.example.localization.formatCount
import com.example.model.CarCampaign
import com.example.ui.components.CarPhoto
import com.example.ui.components.CobaltSecondaryButton
import com.example.ui.components.FetanLogoMark
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.formatCountdown
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.StudioWhite
import com.example.ui.theme.SunOrange

@Composable
fun HomeScreen(
    campaigns: List<CarCampaign>,
    isLoading: Boolean,
    unreadCount: Int,
    nowEpochMs: Long,
    strings: AppStrings,
    onOpenNotifications: () -> Unit,
    onRefresh: () -> Unit,
    onSelectCampaign: (CarCampaign) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FetanLogoMark(size = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = strings.appName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.2.sp), color = CobaltBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = strings.welcomeShort, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("home_notifications_button")) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(CobaltBlueSoft), contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Outlined.Notifications, contentDescription = strings.notificationsTitle, tint = CobaltBlue, modifier = Modifier.size(21.dp))
                        }
                        if (unreadCount > 0) {
                            Box(modifier = Modifier.offset(x = (-2).dp, y = 2.dp).size(10.dp).clip(CircleShape).background(SunOrange).border(1.5.dp, StudioWhite, CircleShape))
                        }
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            val columnCount = if (maxWidth >= 700.dp) 3 else 2
            when {
                isLoading -> LoadingCarGrid(columns = columnCount, strings = strings)
                campaigns.isEmpty() -> EmptyCampaignsState(strings = strings, onRefresh = onRefresh)
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 112.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize().widthIn(max = 920.dp).testTag("campaigns_grid"),
                    ) {
                        item(span = { GridItemSpan(columnCount) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = strings.availableCars, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                                Surface(color = CobaltBlueSoft, shape = RoundedCornerShape(50)) {
                                    Text(text = "${campaigns.size} ${strings.carsLiveBadge}", style = MaterialTheme.typography.labelMedium, color = CobaltBlue, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                        items(campaigns, key = { it.id }) { campaign ->
                            CarCampaignGridCard(campaign = campaign, nowEpochMs = nowEpochMs, strings = strings, onClick = { onSelectCampaign(campaign) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarCampaignGridCard(
    campaign: CarCampaign,
    nowEpochMs: Long,
    strings: AppStrings,
    onClick: () -> Unit,
) {
    val countdown = remember(campaign.drawDateEpochMs, nowEpochMs / 60_000L, strings) {
        formatCountdown(campaign.drawDateEpochMs, nowEpochMs, strings)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StudioWhite,
        border = BorderStroke(1.dp, StudioOutline),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = CobaltBlue.copy(alpha = 0.08f), spotColor = CobaltBlue.copy(alpha = 0.08f))
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = ripple(color = CobaltBlue.copy(alpha = 0.12f)),
                onClick = onClick,
            )
            .testTag("campaign_card_${campaign.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().background(StudioSurfaceVariant)) {
                CarPhoto(imageRes = campaign.car.imageRes, contentDescription = campaign.car.name, aspectRatioValue = 1.05f)
                Surface(color = InkPrimary.copy(alpha = 0.72f), shape = RoundedCornerShape(50), modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                    Text(text = countdown, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = StudioWhite, maxLines = 1, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)) {
                Text(text = campaign.car.shortName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = formatBirr(campaign.ticketPriceBirr, strings.birrSuffix), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp), color = CobaltBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(progress = { campaign.progressFraction.coerceIn(0f, 1f) }, color = CobaltBlue, trackColor = CobaltBlueSoft, strokeCap = StrokeCap.Round, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape))
                Spacer(modifier = Modifier.height(5.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(imageVector = Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(12.dp))
                    Text(text = "${formatCount(campaign.availableTickets)} ${strings.leftLabel}", style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(imageVector = Icons.Rounded.CalendarToday, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(11.dp))
                    Text(text = "${strings.drawPrefix}: ${campaign.drawDateLabel}", style = MaterialTheme.typography.labelSmall, color = InkTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OrangePrimaryButton(text = strings.buyButton, onClick = onClick, height = 48.dp, modifier = Modifier.fillMaxWidth(), testTag = "buy_button_${campaign.id}")
            }
        }
    }
}

@Composable
private fun LoadingCarGrid(columns: Int, strings: AppStrings) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(columns) }) {
            Text(text = strings.loadingCampaigns, style = MaterialTheme.typography.titleMedium, color = InkSecondary)
        }
        items(4) {
            Surface(shape = RoundedCornerShape(20.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(145.dp).background(StudioSurfaceVariant))
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.fillMaxWidth(0.75f).height(14.dp).clip(RoundedCornerShape(6.dp)).background(StudioSurfaceVariant))
                        Box(modifier = Modifier.fillMaxWidth(0.5f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(StudioSurfaceVariant))
                        Box(modifier = Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(14.dp)).background(StudioSurfaceVariant))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCampaignsState(strings: AppStrings, onRefresh: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(CobaltBlueSoft), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Rounded.DirectionsCar, contentDescription = null, tint = CobaltBlue, modifier = Modifier.size(36.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = strings.emptyCampaignsTitle, style = MaterialTheme.typography.titleLarge, color = InkPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = strings.emptyCampaignsBody, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        Spacer(modifier = Modifier.height(20.dp))
        CobaltSecondaryButton(text = strings.refreshLabel, onClick = onRefresh, testTag = "refresh_campaigns_button")
    }
}
