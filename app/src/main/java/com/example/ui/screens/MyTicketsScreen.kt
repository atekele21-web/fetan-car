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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.CustomerTicket
import com.example.model.PaymentStatus
import com.example.ui.components.CarPhoto
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.formatMinuteTimer
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusReservedInk
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite
import com.example.ui.theme.SunOrange

@Composable
fun MyTicketsScreen(
    tickets: List<CustomerTicket>,
    nowEpochMs: Long,
    strings: AppStrings,
    onBrowseCars: () -> Unit,
    onOpenTicket: (CustomerTicket) -> Unit,
    onPayTicket: (CustomerTicket) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 840.dp).align(Alignment.CenterHorizontally).padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = strings.myTicketsTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                if (tickets.isNotEmpty()) {
                    Surface(color = CobaltBlueSoft, shape = RoundedCornerShape(50)) {
                        Text(text = "${tickets.size}", style = MaterialTheme.typography.labelLarge, color = CobaltBlue, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                }
            }
        }
        if (tickets.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(modifier = Modifier.size(76.dp).clip(CircleShape).background(CobaltBlueSoft), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = CobaltBlue, modifier = Modifier.size(38.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = strings.noTicketsTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = strings.noTicketsBody, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                Spacer(modifier = Modifier.height(22.dp))
                OrangePrimaryButton(text = strings.browseCars, onClick = onBrowseCars, modifier = Modifier.widthIn(min = 190.dp), testTag = "empty_browse_cars_button")
            }
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).testTag("my_tickets_list"),
                ) {
                    items(tickets, key = { it.id }) { ticket ->
                        DigitalTicketCard(ticket = ticket, nowEpochMs = nowEpochMs, strings = strings, onClick = { onOpenTicket(ticket) }, onPayClick = { onPayTicket(ticket) })
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitalTicketCard(ticket: CustomerTicket, nowEpochMs: Long, strings: AppStrings, onClick: () -> Unit, onPayClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StudioWhite,
        border = BorderStroke(1.dp, StudioOutline),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(20.dp), ambientColor = CobaltBlue.copy(alpha = 0.08f), spotColor = CobaltBlue.copy(alpha = 0.08f))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("ticket_card_${ticket.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CarPhoto(imageRes = ticket.car.imageRes, contentDescription = ticket.car.name, aspectRatioValue = 1.15f, modifier = Modifier.width(104.dp).clip(RoundedCornerShape(14.dp)))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(text = ticket.car.shortName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = "${strings.ticketNumberShort} #${ticket.ticketNumber}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = SunOrange)
                    PaymentStatusBadge(status = ticket.paymentStatus, strings = strings)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(12.dp))
                        Text(text = "${strings.drawPrefix}: ${ticket.drawDateLabel}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                }
            }
            if (ticket.paymentStatus == PaymentStatus.WAITING_FOR_PAYMENT && ticket.reservationExpiresAtEpochMs != null) {
                Surface(color = StudioCanvas, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = StatusReservedInk, modifier = Modifier.size(15.dp))
                            Text(text = "${strings.expiresInLabel} ${formatMinuteTimer(ticket.reservationExpiresAtEpochMs, nowEpochMs)}", style = MaterialTheme.typography.labelMedium, color = StatusReservedInk)
                        }
                        OrangePrimaryButton(text = strings.payNow, onClick = onPayClick, height = 40.dp, testTag = "ticket_pay_now_${ticket.id}")
                    }
                }
            }
        }
    }
}
