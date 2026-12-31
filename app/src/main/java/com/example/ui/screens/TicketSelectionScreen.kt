package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.localization.formatBirr
import com.example.model.CarCampaign
import com.example.model.TicketNumberItem
import com.example.model.TicketRangeBucket
import com.example.model.TicketStatus
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusAvailableBg
import com.example.ui.theme.StatusAvailableBorder
import com.example.ui.theme.StatusAvailableInk
import com.example.ui.theme.StatusReservedBg
import com.example.ui.theme.StatusReservedBorder
import com.example.ui.theme.StatusReservedInk
import com.example.ui.theme.StatusSelectedBg
import com.example.ui.theme.StatusSelectedInk
import com.example.ui.theme.StatusSoldBg
import com.example.ui.theme.StatusSoldBorder
import com.example.ui.theme.StatusSoldInk
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite
import com.example.ui.theme.SunOrange

@Composable
fun TicketSelectionScreen(
    campaign: CarCampaign,
    buckets: List<TicketRangeBucket>,
    selectedBucket: TicketRangeBucket?,
    tickets: List<TicketNumberItem>,
    selectedTicketNumber: Int?,
    isLoading: Boolean,
    isReserving: Boolean,
    strings: AppStrings,
    onBack: () -> Unit,
    onSelectBucket: (TicketRangeBucket) -> Unit,
    onSelectTicket: (Int) -> Unit,
    onQuickPick: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        SubScreenHeader(
            title = strings.ticketSelectionTitle,
            onBack = onBack,
            trailing = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CobaltBlueSoft,
                    modifier = Modifier.padding(end = 6.dp).clip(RoundedCornerShape(50)).clickable(onClick = onQuickPick).testTag("quick_pick_button"),
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(imageVector = Icons.Rounded.Casino, contentDescription = null, tint = CobaltBlue, modifier = Modifier.size(16.dp))
                        Text(text = strings.quickPick, style = MaterialTheme.typography.labelMedium, color = CobaltBlue)
                    }
                }
            },
        )
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(buckets, key = { it.label }) { bucket ->
                        val active = bucket == selectedBucket
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) CobaltBlue else StudioCanvas,
                            border = BorderStroke(1.dp, if (active) CobaltBlue else StudioOutline),
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onSelectBucket(bucket) },
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = bucket.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = if (active) StudioWhite else InkPrimary)
                                Text(text = "${bucket.availableCount} ${strings.leftLabel}", style = MaterialTheme.typography.labelSmall, color = if (active) StudioWhite.copy(alpha = 0.85f) else InkSecondary)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(StatusAvailableBg, StatusAvailableBorder, strings.legendAvailable)
                    LegendDot(StatusSelectedBg, StatusSelectedBg, strings.legendSelected)
                    LegendDot(StatusReservedBg, StatusReservedBorder, strings.legendReserved)
                    LegendDot(StatusSoldBg, StatusSoldBorder, strings.legendSold)
                }
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator(color = CobaltBlue)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    contentPadding = PaddingValues(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).testTag("ticket_number_grid"),
                ) {
                    items(tickets, key = { it.id }) { item ->
                        val effectiveStatus = if (item.number == selectedTicketNumber) TicketStatus.SELECTED else item.status
                        TicketGridCell(number = item.number, status = effectiveStatus, onClick = { onSelectTicket(item.number) })
                    }
                }
            }
        }
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(text = strings.selectedTicketLabel, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        Text(text = if (selectedTicketNumber != null) "#$selectedTicketNumber" else "—", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = if (selectedTicketNumber != null) SunOrange else InkSecondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = strings.ticketPriceLabel, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        Text(text = formatBirr(campaign.ticketPriceBirr, strings.birrSuffix), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = strings.totalAmountLabel, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        Text(text = if (selectedTicketNumber != null) formatBirr(campaign.ticketPriceBirr, strings.birrSuffix) else "0 ${strings.birrSuffix}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = CobaltBlue)
                    }
                }
                OrangePrimaryButton(text = strings.continueButton, onClick = onContinue, enabled = selectedTicketNumber != null, loading = isReserving, height = 52.dp, modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).align(Alignment.CenterHorizontally), testTag = "ticket_continue_button")
            }
        }
    }
}

@Composable
private fun TicketGridCell(number: Int, status: TicketStatus, onClick: () -> Unit) {
    val isSelectable = status == TicketStatus.AVAILABLE || status == TicketStatus.SELECTED
    val targetBg by animateColorAsState(
        targetValue = when (status) {
            TicketStatus.AVAILABLE -> StatusAvailableBg
            TicketStatus.SELECTED -> StatusSelectedBg
            TicketStatus.RESERVED -> StatusReservedBg
            TicketStatus.SOLD -> StatusSoldBg
        },
        label = "cell_bg",
    )
    val borderColor = when (status) {
        TicketStatus.AVAILABLE -> StatusAvailableBorder
        TicketStatus.SELECTED -> StatusSelectedBg
        TicketStatus.RESERVED -> StatusReservedBorder
        TicketStatus.SOLD -> StatusSoldBorder
    }
    val textColor = when (status) {
        TicketStatus.AVAILABLE -> StatusAvailableInk
        TicketStatus.SELECTED -> StatusSelectedInk
        TicketStatus.RESERVED -> StatusReservedInk
        TicketStatus.SOLD -> StatusSoldInk
    }
    val scale by animateFloatAsState(targetValue = if (status == TicketStatus.SELECTED) 1.05f else 1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "cell_scale")

    Box(
        modifier = Modifier
            .scale(scale)
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(targetBg)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .then(if (isSelectable) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("ticket_cell_$number"),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = number.toString(), style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (status == TicketStatus.SELECTED) FontWeight.ExtraBold else FontWeight.SemiBold), color = textColor, maxLines = 1)
    }
}

@Composable
private fun LegendDot(fill: Color, border: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(fill).border(1.dp, border, CircleShape))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
