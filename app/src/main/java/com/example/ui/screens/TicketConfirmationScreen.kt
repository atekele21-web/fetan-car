package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.localization.formatBirr
import com.example.model.CustomerTicket
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.ui.components.CarPhoto
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusConfirmedBg
import com.example.ui.theme.StatusConfirmedInk
import com.example.ui.theme.StatusRejectedBg
import com.example.ui.theme.StatusRejectedInk
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite
import com.example.ui.theme.SunOrange

@Composable
fun TicketConfirmationScreen(
    ticket: CustomerTicket,
    justSubmitted: Boolean,
    strings: AppStrings,
    onBack: () -> Unit,
    onViewMyTickets: () -> Unit,
    onBackHome: () -> Unit,
    onPayNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val isConfirmed = ticket.paymentStatus == PaymentStatus.CONFIRMED
    val isFailed = ticket.paymentStatus == PaymentStatus.FAILED
    val heroColor = when {
        isConfirmed -> StatusConfirmedInk
        isFailed -> StatusRejectedInk
        else -> CobaltBlue
    }
    val heroBg = when {
        isConfirmed -> StatusConfirmedBg
        isFailed -> StatusRejectedBg
        else -> CobaltBlueSoft
    }
    val heroIcon = when {
        isConfirmed -> Icons.Rounded.CheckCircle
        isFailed -> Icons.Rounded.ErrorOutline
        else -> Icons.Rounded.HourglassTop
    }
    val headerTitle = when {
        isConfirmed -> strings.paymentSuccessfulTitle
        isFailed -> strings.paymentFailedTitle
        else -> strings.statusProcessing
    }
    val subtitleText = when {
        isConfirmed -> strings.confirmationSubtitleConfirmed
        isFailed -> strings.confirmationSubtitleFailed
        else -> strings.confirmationSubtitleProcessing
    }

    Column(modifier = modifier.fillMaxSize().background(StudioCanvas)) {
        SubScreenHeader(title = headerTitle, onBack = onBack)
        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(heroBg), contentAlignment = Alignment.Center) {
                    Icon(imageVector = heroIcon, contentDescription = null, tint = heroColor, modifier = Modifier.size(40.dp))
                }
                Text(text = headerTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary, textAlign = TextAlign.Center)
                Text(text = subtitleText, style = MaterialTheme.typography.bodyMedium, color = InkSecondary, textAlign = TextAlign.Center)

                Surface(shape = RoundedCornerShape(24.dp), color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth().background(CobaltBlue).padding(horizontal = 18.dp, vertical = 12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(text = strings.digitalTicketHeader, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = StudioWhite)
                                Text(text = strings.appName, style = MaterialTheme.typography.labelSmall, color = StudioWhite.copy(alpha = 0.8f))
                            }
                        }
                        CarPhoto(imageRes = ticket.car.imageRes, contentDescription = ticket.car.name, aspectRatioValue = 16f / 10f)
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = ticket.car.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(6.dp))
                            PaymentStatusBadge(status = ticket.paymentStatus, strings = strings)
                            Spacer(modifier = Modifier.height(14.dp))
                            Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                                drawLine(color = StudioOutline, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f))
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(text = strings.ticketNumberShort.uppercase(), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp), color = InkSecondary)
                            Text(text = "#${ticket.ticketNumber}", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 38.sp), color = SunOrange)
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TicketMetaColumn(strings.ticketPriceLabel, formatBirr(ticket.ticketPriceBirr, strings.birrSuffix))
                                TicketMetaColumn(strings.drawDateLabel, ticket.drawDateLabel, alignEnd = true)
                            }
                            if (ticket.paymentRecord != null) {
                                val methodLabel = when (ticket.paymentRecord.method) {
                                    PaymentMethod.TELEBIRR -> strings.telebirr
                                    PaymentMethod.BANK_PAYMENT -> strings.bankPayment
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TicketMetaColumn(strings.paymentMethodLabel, methodLabel)
                                    TicketMetaColumn(strings.purchaseDateLabel, ticket.paymentRecord.purchaseDateLabel, alignEnd = true)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TicketMetaColumn(strings.transactionRefLabel, ticket.paymentRecord.transactionReference)
                                }
                            }
                        }
                    }
                }
            }
        }
        Surface(color = StudioWhite, border = BorderStroke(1.dp, StudioOutline), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (ticket.paymentStatus == PaymentStatus.WAITING_FOR_PAYMENT || ticket.paymentStatus == PaymentStatus.FAILED) {
                    OrangePrimaryButton(text = strings.payNow, onClick = onPayNow, modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp), testTag = "complete_payment_button")
                } else {
                    OrangePrimaryButton(text = strings.viewMyTicket, onClick = onViewMyTickets, modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp), testTag = "view_my_ticket_button")
                }
                if (justSubmitted) {
                    TextButton(onClick = onBackHome) { Text(strings.backToHome, color = CobaltBlue) }
                }
            }
        }
    }
}

@Composable
private fun TicketMetaColumn(label: String, value: String, alignEnd: Boolean = false) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
    }
}
