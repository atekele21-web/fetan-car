package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.localization.formatBirr
import com.example.model.AppLanguage
import com.example.model.CarCampaign
import com.example.model.PaymentMethod
import com.example.model.PaymentMethodConfig
import com.example.model.PaymentStatus
import com.example.model.PaymentUiPhase
import com.example.model.Reservation
import com.example.ui.components.CobaltSecondaryButton
import com.example.ui.components.OrangePrimaryButton
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.formatMinuteTimer
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CobaltBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusRejectedBg
import com.example.ui.theme.StatusRejectedInk
import com.example.ui.theme.StatusReservedBg
import com.example.ui.theme.StatusReservedBorder
import com.example.ui.theme.StatusReservedInk
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioWhite

@Composable
fun PaymentScreen(
    reservation: Reservation,
    campaign: CarCampaign?,
    paymentConfigs: List<PaymentMethodConfig>,
    selectedMethod: PaymentMethod,
    paymentPhase: PaymentUiPhase,
    errorMessage: String?,
    isVerifying: Boolean,
    nowEpochMs: Long,
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit,
    onSelectMethod: (PaymentMethod) -> Unit,
    onPayNow: () -> Unit,
    onCheckStatus: () -> Unit,
    onRetry: () -> Unit,
    onCancelReservation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val statusForBadge = when (paymentPhase) {
        PaymentUiPhase.PROCESSING,
        PaymentUiPhase.INITIATING,
        PaymentUiPhase.GATEWAY_NOT_CONFIGURED -> PaymentStatus.PAYMENT_PROCESSING
        PaymentUiPhase.FAILED -> PaymentStatus.FAILED
        PaymentUiPhase.SELECT_METHOD -> PaymentStatus.WAITING_FOR_PAYMENT
    }

    val primaryButtonText = when (selectedMethod) {
        PaymentMethod.TELEBIRR -> strings.payWithTelebirr
        PaymentMethod.BANK_PAYMENT -> strings.payWithBank
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas),
    ) {
        SubScreenHeader(
            title = strings.paymentTitle,
            onBack = onBack,
            trailing = {
                PaymentStatusBadge(
                    status = statusForBadge,
                    strings = strings,
                    modifier = Modifier.padding(end = 10.dp),
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Reservation summary pill
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StatusReservedBg,
                    border = BorderStroke(1.dp, StatusReservedBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = StatusReservedInk,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.ticketNumberShort} #${reservation.ticketNumber} · ${campaign?.car?.shortName.orEmpty()}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${strings.reservationHeldFor} ${formatMinuteTimer(reservation.expiresAtEpochMs, nowEpochMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusReservedInk,
                            )
                        }
                        Text(
                            text = formatBirr(reservation.amountBirr, strings.birrSuffix),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary,
                        )
                    }
                }

                // Two simple direct payment options: Telebirr & Bank Payment
                Text(
                    text = strings.choosePaymentMethod,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                )

                val telebirrConfig = paymentConfigs.firstOrNull { it.method == PaymentMethod.TELEBIRR }
                val bankConfig = paymentConfigs.firstOrNull { it.method == PaymentMethod.BANK_PAYMENT }

                PaymentOptionRow(
                    title = if (language == AppLanguage.AMHARIC) telebirrConfig?.providerNameAm ?: strings.telebirr else telebirrConfig?.providerNameEn ?: strings.telebirr,
                    subtitle = if (language == AppLanguage.AMHARIC) telebirrConfig?.subtitleAm.orEmpty() else telebirrConfig?.subtitleEn.orEmpty(),
                    icon = Icons.Rounded.PhoneAndroid,
                    selected = selectedMethod == PaymentMethod.TELEBIRR,
                    enabled = paymentPhase != PaymentUiPhase.INITIATING && paymentPhase != PaymentUiPhase.PROCESSING,
                    onClick = { onSelectMethod(PaymentMethod.TELEBIRR) },
                    testTag = "method_telebirr",
                )

                PaymentOptionRow(
                    title = if (language == AppLanguage.AMHARIC) bankConfig?.providerNameAm ?: strings.bankPayment else bankConfig?.providerNameEn ?: strings.bankPayment,
                    subtitle = if (language == AppLanguage.AMHARIC) bankConfig?.subtitleAm.orEmpty() else bankConfig?.subtitleEn.orEmpty(),
                    icon = Icons.Rounded.AccountBalance,
                    selected = selectedMethod == PaymentMethod.BANK_PAYMENT,
                    enabled = paymentPhase != PaymentUiPhase.INITIATING && paymentPhase != PaymentUiPhase.PROCESSING,
                    onClick = { onSelectMethod(PaymentMethod.BANK_PAYMENT) },
                    testTag = "method_bank_payment",
                )

                // Direct payment status feedback card (Processing / Failed / Gateway Not Configured)
                when (paymentPhase) {
                    PaymentUiPhase.PROCESSING -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CobaltBlueSoft,
                            border = BorderStroke(1.dp, CobaltBlue.copy(alpha = 0.25f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isVerifying) {
                                        CircularProgressIndicator(
                                            color = CobaltBlue,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.HourglassTop,
                                            contentDescription = null,
                                            tint = CobaltBlue,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = strings.statusProcessing,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CobaltBlue,
                                    )
                                }
                                Text(
                                    text = strings.paymentProcessingBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                                CobaltSecondaryButton(
                                    text = strings.checkStatus,
                                    onClick = onCheckStatus,
                                    enabled = !isVerifying,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "check_payment_status_button",
                                )
                            }
                        }
                    }

                    PaymentUiPhase.FAILED -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = StatusRejectedBg,
                            border = BorderStroke(1.dp, StatusRejectedInk.copy(alpha = 0.25f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = StatusRejectedInk,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.paymentFailedTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = StatusRejectedInk,
                                    )
                                }
                                Text(
                                    text = errorMessage ?: strings.paymentFailedBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                )
                            }
                        }
                    }

                    PaymentUiPhase.GATEWAY_NOT_CONFIGURED -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CobaltBlueSoft,
                            border = BorderStroke(1.dp, CobaltBlue.copy(alpha = 0.25f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = CobaltBlue,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = strings.gatewayNotConnectedTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CobaltBlue,
                                    )
                                    Text(
                                        text = strings.gatewayNotConnectedBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                    )
                                }
                            }
                        }
                    }

                    PaymentUiPhase.SELECT_METHOD,
                    PaymentUiPhase.INITIATING -> Unit
                }

                // Cancel unpaid reservation
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(
                        onClick = onCancelReservation,
                        enabled = paymentPhase != PaymentUiPhase.INITIATING,
                        modifier = Modifier.testTag("cancel_reservation_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = StatusRejectedInk,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.cancelReservation,
                            style = MaterialTheme.typography.labelLarge,
                            color = StatusRejectedInk,
                        )
                    }
                }
            }
        }

        // Fixed bottom CTA bar
        Surface(
            color = StudioWhite,
            border = BorderStroke(1.dp, StudioOutline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (paymentPhase) {
                    PaymentUiPhase.FAILED -> {
                        OrangePrimaryButton(
                            text = strings.tryAgain,
                            onClick = onRetry,
                            height = 54.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            testTag = "retry_payment_button",
                        )
                    }

                    PaymentUiPhase.PROCESSING -> {
                        OrangePrimaryButton(
                            text = strings.checkStatus,
                            onClick = onCheckStatus,
                            loading = isVerifying,
                            height = 54.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            testTag = "bottom_check_status_button",
                        )
                    }

                    else -> {
                        OrangePrimaryButton(
                            text = primaryButtonText,
                            onClick = onPayNow,
                            loading = paymentPhase == PaymentUiPhase.INITIATING,
                            height = 54.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            testTag = "direct_pay_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) CobaltBlueSoft else StudioWhite,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CobaltBlue else StudioOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (selected) CobaltBlue else StudioCanvas),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) StudioWhite else CobaltBlue,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) CobaltBlue else InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = CobaltBlue,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
