package com.example.model

import androidx.annotation.DrawableRes

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    AMHARIC("am", "አማርኛ"),
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val phoneNumber: String,
    val email: String = "",
    val preferredLanguage: AppLanguage = AppLanguage.ENGLISH,
    val isSignedIn: Boolean = true,
)

data class Car(
    val id: String,
    val name: String,
    val shortName: String,
    val category: String,
    val modelYear: String,
    val fuelType: String,
    val transmission: String,
    val colorName: String,
    @DrawableRes val imageRes: Int,
    val summaryEn: String,
    val summaryAm: String,
)

enum class CampaignStatus {
    ACTIVE,
    DRAWING_SOON,
    CLOSED,
}

data class CarCampaign(
    val id: String,
    val car: Car,
    val ticketPriceBirr: Int,
    val totalTickets: Int,
    val soldTickets: Int,
    val reservedTickets: Int,
    val drawDateEpochMs: Long,
    val drawDateLabel: String,
    val status: CampaignStatus = CampaignStatus.ACTIVE,
) {
    val availableTickets: Int
        get() = (totalTickets - soldTickets - reservedTickets).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (totalTickets == 0) 0f else (soldTickets + reservedTickets).toFloat() / totalTickets.toFloat()
}

enum class TicketStatus {
    AVAILABLE,
    SELECTED,
    RESERVED,
    SOLD,
}

data class TicketRangeBucket(
    val start: Int,
    val end: Int,
    val availableCount: Int,
    val totalInBucket: Int,
) {
    val label: String get() = "$start-$end"
}

data class TicketNumberItem(
    val id: String,
    val campaignId: String,
    val number: Int,
    val status: TicketStatus,
    val reservedByUserId: String? = null,
    val reservationExpiresAtEpochMs: Long? = null,
)

data class Reservation(
    val id: String,
    val campaignId: String,
    val ticketNumber: Int,
    val userId: String,
    val amountBirr: Int,
    val createdAtEpochMs: Long,
    val expiresAtEpochMs: Long,
    val isActive: Boolean = true,
)

enum class PaymentMethod {
    TELEBIRR,
    BANK_PAYMENT,
}

data class PaymentMethodConfig(
    val method: PaymentMethod,
    val providerNameEn: String,
    val providerNameAm: String,
    val subtitleEn: String,
    val subtitleAm: String,
    val isLiveGatewayConfigured: Boolean = false,
)

enum class PaymentStatus {
    WAITING_FOR_PAYMENT,
    PAYMENT_PROCESSING,
    CONFIRMED,
    FAILED,
}

enum class PaymentUiPhase {
    SELECT_METHOD,
    INITIATING,
    PROCESSING,
    FAILED,
    GATEWAY_NOT_CONFIGURED,
}

data class PaymentGatewaySession(
    val paymentId: String,
    val reservationId: String,
    val campaignId: String,
    val ticketNumber: Int,
    val method: PaymentMethod,
    val amountBirr: Int,
    val idempotencyKey: String,
    val checkoutUrl: String?,
    val status: PaymentStatus,
    val createdAtEpochMs: Long,
    val isLiveGatewayConfigured: Boolean = false,
)

data class PaymentRecord(
    val id: String,
    val reservationId: String,
    val campaignId: String,
    val ticketNumber: Int,
    val method: PaymentMethod,
    val amountBirr: Int,
    val transactionReference: String,
    val purchaseDateLabel: String,
    val status: PaymentStatus,
    val initiatedAtEpochMs: Long,
    val verifiedAtEpochMs: Long? = null,
    val failureReasonEn: String? = null,
    val failureReasonAm: String? = null,
)

data class CustomerTicket(
    val id: String,
    val campaignId: String,
    val car: Car,
    val ticketNumber: Int,
    val ticketPriceBirr: Int,
    val paymentStatus: PaymentStatus,
    val reservationId: String? = null,
    val reservationExpiresAtEpochMs: Long? = null,
    val paymentRecord: PaymentRecord? = null,
    val drawDateEpochMs: Long,
    val drawDateLabel: String,
    val issuedAtEpochMs: Long,
)

data class DrawSchedule(
    val id: String,
    val campaignId: String,
    val car: Car,
    val drawDateEpochMs: Long,
    val drawDateLabel: String,
    val totalTickets: Int,
    val soldTickets: Int,
)

data class DrawResult(
    val id: String,
    val campaignId: String,
    val car: Car,
    val drawDateLabel: String,
    val winningTicketNumber: Int,
    val winnerMaskedName: String,
    val winnerCity: String,
    val isPreviewRecord: Boolean = true,
)

enum class NotificationCategory {
    DAILY_UPDATE,
    NEW_CAR,
    TICKET_CONFIRMATION,
    PAYMENT_UPDATE,
    DRAW_REMINDER,
    DRAW_RESULT,
}

data class AppNotification(
    val id: String,
    val category: NotificationCategory,
    val titleEn: String,
    val titleAm: String,
    val bodyEn: String,
    val bodyAm: String,
    val timestampLabel: String,
    val isRead: Boolean = false,
    val relatedCampaignId: String? = null,
)

data class NotificationPreferences(
    val newCarAlerts: Boolean = true,
    val paymentUpdates: Boolean = true,
    val drawReminders: Boolean = true,
    val drawResults: Boolean = true,
    val dailyDigest: Boolean = false,
)

data class TicketCheckOutcome(
    val campaignName: String,
    val ticketNumber: Int,
    val isWinner: Boolean,
    val winningNumber: Int,
)
