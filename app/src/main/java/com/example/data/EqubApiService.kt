package com.example.data

import com.example.model.AppNotification
import com.example.model.CarCampaign
import com.example.model.CustomerTicket
import com.example.model.DrawResult
import com.example.model.DrawSchedule
import com.example.model.NotificationPreferences
import com.example.model.PaymentGatewaySession
import com.example.model.PaymentMethod
import com.example.model.PaymentMethodConfig
import com.example.model.PaymentRecord
import com.example.model.Reservation
import com.example.model.TicketCheckOutcome
import com.example.model.TicketNumberItem
import com.example.model.TicketRangeBucket
import com.example.model.UserProfile

interface EqubApiService {
    suspend fun getCurrentUser(): Result<UserProfile>
    suspend fun updateUserProfile(fullName: String, phoneNumber: String): Result<UserProfile>

    suspend fun fetchActiveCampaigns(): Result<List<CarCampaign>>
    suspend fun fetchTicketRangeBuckets(campaignId: String): Result<List<TicketRangeBucket>>
    suspend fun fetchTicketsInRange(campaignId: String, start: Int, end: Int): Result<List<TicketNumberItem>>
    suspend fun pickRandomAvailableNumber(campaignId: String): Result<Int>

    suspend fun reserveTicket(campaignId: String, ticketNumber: Int): Result<Reservation>
    suspend fun releaseReservation(reservationId: String): Result<Unit>

    suspend fun fetchPaymentConfigs(): Result<List<PaymentMethodConfig>>
    suspend fun initiateOnlinePayment(
        reservationId: String,
        method: PaymentMethod,
        idempotencyKey: String,
    ): Result<PaymentGatewaySession>
    suspend fun verifyOnlinePayment(paymentId: String): Result<PaymentRecord>

    suspend fun fetchCustomerTickets(): Result<List<CustomerTicket>>
    suspend fun fetchUpcomingDraws(): Result<List<DrawSchedule>>
    suspend fun fetchCompletedDrawResults(): Result<List<DrawResult>>
    suspend fun checkTicketAgainstResults(ticketNumber: Int): Result<List<TicketCheckOutcome>>

    suspend fun fetchNotifications(): Result<List<AppNotification>>
    suspend fun markAllNotificationsRead(): Result<List<AppNotification>>
    suspend fun fetchNotificationPreferences(): Result<NotificationPreferences>
    suspend fun updateNotificationPreferences(prefs: NotificationPreferences): Result<NotificationPreferences>
}
