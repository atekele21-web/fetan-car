package com.example.data

import com.example.R
import com.example.model.AppNotification
import com.example.model.CampaignStatus
import com.example.model.Car
import com.example.model.CarCampaign
import com.example.model.CustomerTicket
import com.example.model.DrawResult
import com.example.model.DrawSchedule
import com.example.model.NotificationCategory
import com.example.model.NotificationPreferences
import com.example.model.PaymentGatewaySession
import com.example.model.PaymentMethod
import com.example.model.PaymentMethodConfig
import com.example.model.PaymentRecord
import com.example.model.PaymentStatus
import com.example.model.Reservation
import com.example.model.TicketCheckOutcome
import com.example.model.TicketNumberItem
import com.example.model.TicketRangeBucket
import com.example.model.TicketStatus
import com.example.model.UserProfile
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.abs

class PreviewEqubApiService(
    private val paymentGateway: PaymentGatewayService = BackendReadyPaymentGatewayService(),
) : EqubApiService {

    companion object {
        private const val RESERVATION_TTL_MS = 30L * 60L * 1000L
        private const val HOUR_MS = 3_600_000L
        private const val DAY_MS = 24L * HOUR_MS
    }

    private val nowBase = System.currentTimeMillis()

    private var user = UserProfile(
        id = "usr_001",
        fullName = "Dawit Bekele",
        phoneNumber = "+251 911 59 88 30",
        email = "",
    )

    private val cars = listOf(
        Car(
            id = "car_mhero",
            name = "Dongfeng M-Hero (Tank)",
            shortName = "M-Hero Tank",
            category = "Luxury SUV",
            modelYear = "2025",
            fuelType = "Electric / EREV",
            transmission = "Automatic 4WD",
            colorName = "Matte Slate Grey",
            imageRes = R.drawable.img_car_mhero,
            summaryEn = "Heavy-duty armored luxury SUV with quad-motor off-road capability and premium cabin.",
            summaryAm = "ዘመናዊና ጠንካራ የኤሌክትሪክ SUV መኪና፣ ከፍተኛ የመንገድ አቅምና ምቹ ውስጣዊ ክፍል ያለው።",
        ),
        Car(
            id = "car_byd",
            name = "BYD Qin Plus Hybrid",
            shortName = "BYD Qin Plus",
            category = "Hybrid Sedan",
            modelYear = "2025",
            fuelType = "Plug-in Hybrid",
            transmission = "E-CVT Auto",
            colorName = "Pearl White",
            imageRes = R.drawable.img_car_byd,
            summaryEn = "Sleek, ultra-efficient pearl white executive hybrid sedan ideal for Addis Ababa city driving.",
            summaryAm = "ነዳጅ ቆጣቢና ዘመናዊ ነጭ ሃይብሪድ ሴዳን፣ ለከተማ ጉዞ እጅግ ተስማሚ።",
        ),
        Car(
            id = "car_sino",
            name = "Sino Cassoni (Howo)",
            shortName = "Sino Cassoni",
            category = "Commercial Truck",
            modelYear = "2025",
            fuelType = "Diesel Turbo",
            transmission = "Manual 10-Speed",
            colorName = "White & Silver",
            imageRes = R.drawable.img_car_sino,
            summaryEn = "Brand new 3-axle Sinotruk Howo heavy-duty tipper truck built for commercial transport & construction.",
            summaryAm = "አዲስ ባለ 3 አክስል ሲኖትራክ ሃዎ ገልባጭ መኪና፣ ለንግድና ለኮንስትራክሽን ስራ ዝግጁ።",
        ),
        Car(
            id = "car_hiace",
            name = "Toyota Hiace 2018",
            shortName = "Toyota Hiace",
            category = "High-Roof Van",
            modelYear = "2018",
            fuelType = "Diesel",
            transmission = "Manual",
            colorName = "Super White",
            imageRes = R.drawable.img_car_hiace,
            summaryEn = "Reliable high-roof passenger commuter minibus ready for immediate business operation.",
            summaryAm = "አስተማማኝ ሀይሩፍ የህዝብ ማመላለሻ ሚኒባስ፣ ለስራ ዝግጁ የሆነ።",
        ),
    )

    private val campaigns = mutableListOf(
        CarCampaign(
            id = "cmp_mhero_01",
            car = cars[0],
            ticketPriceBirr = 7000,
            totalTickets = 4500,
            soldTickets = 2923,
            reservedTickets = 14,
            drawDateEpochMs = nowBase + 2 * DAY_MS + 14 * HOUR_MS + 8 * 60_000L,
            drawDateLabel = "Jan 2, 2027",
            status = CampaignStatus.DRAWING_SOON,
        ),
        CarCampaign(
            id = "cmp_byd_02",
            car = cars[1],
            ticketPriceBirr = 5000,
            totalTickets = 4500,
            soldTickets = 1840,
            reservedTickets = 9,
            drawDateEpochMs = nowBase + 2 * DAY_MS + 19 * HOUR_MS,
            drawDateLabel = "Jan 2, 2027",
            status = CampaignStatus.ACTIVE,
        ),
        CarCampaign(
            id = "cmp_sino_03",
            car = cars[2],
            ticketPriceBirr = 9000,
            totalTickets = 4500,
            soldTickets = 2213,
            reservedTickets = 11,
            drawDateEpochMs = nowBase + 3 * DAY_MS + 14 * HOUR_MS,
            drawDateLabel = "Jan 3, 2027",
            status = CampaignStatus.ACTIVE,
        ),
        CarCampaign(
            id = "cmp_hiace_04",
            car = cars[3],
            ticketPriceBirr = 4000,
            totalTickets = 4500,
            soldTickets = 1116,
            reservedTickets = 6,
            drawDateEpochMs = nowBase + 3 * DAY_MS + 18 * HOUR_MS,
            drawDateLabel = "Jan 3, 2027",
            status = CampaignStatus.ACTIVE,
        ),
    )

    private val completedResults = listOf(
        DrawResult(
            id = "res_prev_101",
            campaignId = "cmp_archive_byd",
            car = cars[1],
            drawDateLabel = "Dec 18, 2026",
            winningTicketNumber = 1482,
            winnerMaskedName = "S. Tadesse",
            winnerCity = "Addis Ababa",
            isPreviewRecord = true,
        ),
        DrawResult(
            id = "res_prev_102",
            campaignId = "cmp_archive_hiace",
            car = cars[3],
            drawDateLabel = "Dec 04, 2026",
            winningTicketNumber = 3074,
            winnerMaskedName = "M. Haile",
            winnerCity = "Hawassa",
            isPreviewRecord = true,
        ),
    )

    private val activeReservations = mutableMapOf<String, Reservation>()
    private val paymentRecords = mutableMapOf<String, PaymentRecord>()
    private val customerTickets = mutableListOf<CustomerTicket>()

    private var notificationPrefs = NotificationPreferences()
    private var notifications = listOf(
        AppNotification(
            id = "ntf_01",
            category = NotificationCategory.NEW_CAR,
            titleEn = "New Dongfeng M-Hero Open",
            titleAm = "አዲስ ዶንግፌንግ ኤም-ሂሮ ተከፍቷል",
            bodyEn = "Ticket price 7,000 Birr · Draw in 2 days. Reserve your preferred number now.",
            bodyAm = "የቲኬት ዋጋ 7,000 ብር · ዕጣው በ2 ቀናት ውስጥ ይወጣል።",
            timestampLabel = "Today, 09:30",
            isRead = false,
            relatedCampaignId = "cmp_mhero_01",
        ),
        AppNotification(
            id = "ntf_02",
            category = NotificationCategory.DRAW_REMINDER,
            titleEn = "Upcoming Draw Reminder",
            titleAm = "የዕጣ ማስታወሻ",
            bodyEn = "BYD Qin Plus Hybrid and Dongfeng M-Hero draws are scheduled for Jan 2.",
            bodyAm = "የBYD እና የዶንግፌንግ ዕጣዎች በቀን Jan 2 ይካሄዳሉ።",
            timestampLabel = "Today, 08:00",
            isRead = false,
            relatedCampaignId = "cmp_byd_02",
        ),
        AppNotification(
            id = "ntf_03",
            category = NotificationCategory.DRAW_RESULT,
            titleEn = "Previous Draw Result Published",
            titleAm = "ያለፈው ዕጣ ውጤት ይፋ ሆኗል",
            bodyEn = "Check ticket #1482 in the Draws tab for full archive details.",
            bodyAm = "ዝርዝሩን ለማየት በዕጣዎች ገጽ ቁጥር #1482 ይመልከቱ።",
            timestampLabel = "Dec 18",
            isRead = true,
        ),
    )

    override suspend fun getCurrentUser(): Result<UserProfile> = Result.success(user)

    override suspend fun updateUserProfile(fullName: String, phoneNumber: String): Result<UserProfile> {
        user = user.copy(fullName = fullName.trim(), phoneNumber = phoneNumber.trim())
        return Result.success(user)
    }

    override suspend fun fetchActiveCampaigns(): Result<List<CarCampaign>> {
        delay(220)
        return Result.success(campaigns.toList())
    }

    private fun deterministicStatus(campaignId: String, number: Int): TicketStatus {
        val activeUserRes = activeReservations.values.firstOrNull {
            it.isActive && it.campaignId == campaignId && it.ticketNumber == number && it.expiresAtEpochMs > System.currentTimeMillis()
        }
        if (activeUserRes != null) return TicketStatus.RESERVED

        val submitted = customerTickets.firstOrNull {
            it.campaignId == campaignId && it.ticketNumber == number
        }
        if (submitted != null) {
            return when (submitted.paymentStatus) {
                PaymentStatus.CONFIRMED -> TicketStatus.SOLD
                PaymentStatus.WAITING_FOR_PAYMENT,
                PaymentStatus.PAYMENT_PROCESSING -> TicketStatus.RESERVED
                PaymentStatus.FAILED -> TicketStatus.AVAILABLE
            }
        }

        val hash = abs((campaignId.hashCode() * 31 + number * 17) xor (number * 7)) % 100
        return when {
            hash < 34 -> TicketStatus.SOLD
            hash in 34..39 -> TicketStatus.RESERVED
            else -> TicketStatus.AVAILABLE
        }
    }

    override suspend fun fetchTicketRangeBuckets(campaignId: String): Result<List<TicketRangeBucket>> {
        val campaign = campaigns.find { it.id == campaignId } ?: return Result.failure(IllegalArgumentException("Campaign not found"))
        val bucketSize = 100
        val buckets = mutableListOf<TicketRangeBucket>()
        var start = 100
        while (start < campaign.totalTickets) {
            val end = (start + bucketSize - 1).coerceAtMost(campaign.totalTickets - 1)
            var avail = 0
            for (n in start..end) {
                if (deterministicStatus(campaignId, n) == TicketStatus.AVAILABLE) avail++
            }
            buckets.add(TicketRangeBucket(start, end, avail, end - start + 1))
            start += bucketSize
        }
        return Result.success(buckets)
    }

    override suspend fun fetchTicketsInRange(campaignId: String, start: Int, end: Int): Result<List<TicketNumberItem>> {
        val items = (start..end).map { num ->
            val st = deterministicStatus(campaignId, num)
            val myRes = activeReservations.values.firstOrNull {
                it.isActive && it.campaignId == campaignId && it.ticketNumber == num
            }
            TicketNumberItem(
                id = "${campaignId}_$num",
                campaignId = campaignId,
                number = num,
                status = st,
                reservedByUserId = myRes?.userId,
                reservationExpiresAtEpochMs = myRes?.expiresAtEpochMs,
            )
        }
        return Result.success(items)
    }

    override suspend fun pickRandomAvailableNumber(campaignId: String): Result<Int> {
        val campaign = campaigns.find { it.id == campaignId }
            ?: return Result.failure(IllegalArgumentException("Campaign not found"))
        val candidates = (100 until campaign.totalTickets).filter {
            deterministicStatus(campaignId, it) == TicketStatus.AVAILABLE
        }
        return if (candidates.isNotEmpty()) {
            Result.success(candidates.random())
        } else {
            Result.failure(IllegalStateException("No available tickets"))
        }
    }

    override suspend fun reserveTicket(campaignId: String, ticketNumber: Int): Result<Reservation> {
        val campaignIndex = campaigns.indexOfFirst { it.id == campaignId }
        if (campaignIndex < 0) return Result.failure(IllegalArgumentException("Campaign not found"))
        if (deterministicStatus(campaignId, ticketNumber) != TicketStatus.AVAILABLE) {
            return Result.failure(IllegalStateException("Ticket #$ticketNumber is no longer available"))
        }
        val campaign = campaigns[campaignIndex]
        val now = System.currentTimeMillis()
        val resId = "res_${UUID.randomUUID().toString().take(8)}"
        val reservation = Reservation(
            id = resId,
            campaignId = campaignId,
            ticketNumber = ticketNumber,
            userId = user.id,
            amountBirr = campaign.ticketPriceBirr,
            createdAtEpochMs = now,
            expiresAtEpochMs = now + RESERVATION_TTL_MS,
            isActive = true,
        )
        activeReservations[resId] = reservation
        campaigns[campaignIndex] = campaign.copy(reservedTickets = campaign.reservedTickets + 1)

        customerTickets.add(
            0,
            CustomerTicket(
                id = "tkt_$resId",
                campaignId = campaignId,
                car = campaign.car,
                ticketNumber = ticketNumber,
                ticketPriceBirr = campaign.ticketPriceBirr,
                paymentStatus = PaymentStatus.WAITING_FOR_PAYMENT,
                reservationId = resId,
                reservationExpiresAtEpochMs = reservation.expiresAtEpochMs,
                drawDateEpochMs = campaign.drawDateEpochMs,
                drawDateLabel = campaign.drawDateLabel,
                issuedAtEpochMs = now,
            )
        )
        return Result.success(reservation)
    }

    override suspend fun releaseReservation(reservationId: String): Result<Unit> {
        val existing = activeReservations.remove(reservationId) ?: return Result.success(Unit)
        val idx = campaigns.indexOfFirst { it.id == existing.campaignId }
        if (idx >= 0) {
            val cmp = campaigns[idx]
            campaigns[idx] = cmp.copy(reservedTickets = (cmp.reservedTickets - 1).coerceAtLeast(0))
        }
        customerTickets.removeAll { it.reservationId == reservationId && it.paymentStatus == PaymentStatus.WAITING_FOR_PAYMENT }
        return Result.success(Unit)
    }

    override suspend fun fetchPaymentConfigs(): Result<List<PaymentMethodConfig>> = Result.success(
        listOf(
            PaymentMethodConfig(
                method = PaymentMethod.TELEBIRR,
                providerNameEn = "Telebirr",
                providerNameAm = "ቴሌብር",
                subtitleEn = "Direct mobile checkout",
                subtitleAm = "ቀጥታ የሞባይል ክፍያ",
                isLiveGatewayConfigured = false,
            ),
            PaymentMethodConfig(
                method = PaymentMethod.BANK_PAYMENT,
                providerNameEn = "Bank Payment",
                providerNameAm = "የባንክ ክፍያ",
                subtitleEn = "Online bank gateway",
                subtitleAm = "ቀጥታ የባንክ ክፍያ",
                isLiveGatewayConfigured = false,
            ),
        )
    )

    override suspend fun initiateOnlinePayment(
        reservationId: String,
        method: PaymentMethod,
        idempotencyKey: String,
    ): Result<PaymentGatewaySession> {
        delay(280)
        val reservation = activeReservations[reservationId]
            ?: return Result.failure(IllegalStateException("Reservation expired or not found"))

        val existingTicket = customerTickets.firstOrNull { it.reservationId == reservationId }
        if (existingTicket?.paymentStatus == PaymentStatus.CONFIRMED) {
            return Result.failure(IllegalStateException("Ticket is already confirmed"))
        }

        val sessionResult = paymentGateway.initiatePayment(
            reservationId = reservation.id,
            campaignId = reservation.campaignId,
            ticketNumber = reservation.ticketNumber,
            amountBirr = reservation.amountBirr,
            method = method,
            idempotencyKey = idempotencyKey,
        )

        sessionResult.onSuccess { session ->
            val ticketIdx = customerTickets.indexOfFirst { it.reservationId == reservationId }
            if (ticketIdx >= 0 && customerTickets[ticketIdx].paymentStatus != PaymentStatus.CONFIRMED) {
                customerTickets[ticketIdx] = customerTickets[ticketIdx].copy(
                    paymentStatus = session.status,
                )
            }
        }
        return sessionResult
    }

    override suspend fun verifyOnlinePayment(paymentId: String): Result<PaymentRecord> {
        delay(320)
        val verifyResult = paymentGateway.verifyPayment(paymentId)
        verifyResult.onSuccess { record ->
            paymentRecords[record.id] = record
            val ticketIdx = customerTickets.indexOfFirst { it.reservationId == record.reservationId }
            if (ticketIdx >= 0) {
                val existing = customerTickets[ticketIdx]
                if (existing.paymentStatus != PaymentStatus.CONFIRMED) {
                    customerTickets[ticketIdx] = existing.copy(
                        paymentStatus = record.status,
                        paymentRecord = record,
                    )
                    if (record.status == PaymentStatus.CONFIRMED) {
                        activeReservations.remove(record.reservationId)
                        val cmpIdx = campaigns.indexOfFirst { it.id == existing.campaignId }
                        if (cmpIdx >= 0) {
                            val cmp = campaigns[cmpIdx]
                            campaigns[cmpIdx] = cmp.copy(
                                soldTickets = cmp.soldTickets + 1,
                                reservedTickets = (cmp.reservedTickets - 1).coerceAtLeast(0),
                            )
                        }
                        val notifId = "ntf_confirmed_${record.id}"
                        if (notifications.none { it.id == notifId }) {
                            notifications = listOf(
                                AppNotification(
                                    id = notifId,
                                    category = NotificationCategory.TICKET_CONFIRMATION,
                                    titleEn = "Payment Successful",
                                    titleAm = "ክፍያው ተሳክቷል",
                                    bodyEn = "Ticket #${record.ticketNumber} (${existing.car.shortName}) is confirmed.",
                                    bodyAm = "ቲኬት #${record.ticketNumber} (${existing.car.shortName}) ተረጋግጧል።",
                                    timestampLabel = "Just now",
                                    isRead = false,
                                    relatedCampaignId = existing.campaignId,
                                )
                            ) + notifications
                        }
                    }
                }
            }
        }
        return verifyResult
    }

    override suspend fun fetchCustomerTickets(): Result<List<CustomerTicket>> = Result.success(customerTickets.toList())

    override suspend fun fetchUpcomingDraws(): Result<List<DrawSchedule>> = Result.success(
        campaigns.map {
            DrawSchedule(
                id = "drw_${it.id}",
                campaignId = it.id,
                car = it.car,
                drawDateEpochMs = it.drawDateEpochMs,
                drawDateLabel = it.drawDateLabel,
                totalTickets = it.totalTickets,
                soldTickets = it.soldTickets,
            )
        }
    )

    override suspend fun fetchCompletedDrawResults(): Result<List<DrawResult>> = Result.success(completedResults)

    override suspend fun checkTicketAgainstResults(ticketNumber: Int): Result<List<TicketCheckOutcome>> = Result.success(
        completedResults.map { res ->
            TicketCheckOutcome(
                campaignName = res.car.shortName,
                ticketNumber = ticketNumber,
                isWinner = res.winningTicketNumber == ticketNumber,
                winningNumber = res.winningTicketNumber,
            )
        }
    )

    override suspend fun fetchNotifications(): Result<List<AppNotification>> = Result.success(notifications)

    override suspend fun markAllNotificationsRead(): Result<List<AppNotification>> {
        notifications = notifications.map { it.copy(isRead = true) }
        return Result.success(notifications)
    }

    override suspend fun fetchNotificationPreferences(): Result<NotificationPreferences> = Result.success(notificationPrefs)

    override suspend fun updateNotificationPreferences(prefs: NotificationPreferences): Result<NotificationPreferences> {
        notificationPrefs = prefs
        return Result.success(notificationPrefs)
    }
}
