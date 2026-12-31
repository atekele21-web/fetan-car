package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EqubApiService
import com.example.data.PreviewEqubApiService
import com.example.model.AppLanguage
import com.example.model.AppNotification
import com.example.model.CarCampaign
import com.example.model.CustomerTicket
import com.example.model.DrawResult
import com.example.model.DrawSchedule
import com.example.model.NotificationPreferences
import com.example.model.PaymentGatewaySession
import com.example.model.PaymentMethod
import com.example.model.PaymentMethodConfig
import com.example.model.PaymentStatus
import com.example.model.PaymentUiPhase
import com.example.model.Reservation
import com.example.model.TicketCheckOutcome
import com.example.model.TicketNumberItem
import com.example.model.TicketRangeBucket
import com.example.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class BottomTab(val index: Int) {
    HOME(0),
    MY_TICKETS(1),
    DRAWS(2),
    PROFILE(3),
}

sealed interface AppRoute {
    data object Home : AppRoute
    data object MyTickets : AppRoute
    data object Draws : AppRoute
    data object Profile : AppRoute
    data class CarDetails(val campaignId: String) : AppRoute
    data class TicketSelection(val campaignId: String) : AppRoute
    data class Payment(val reservationId: String) : AppRoute
    data class TicketConfirmation(val ticketId: String, val justSubmitted: Boolean = false) : AppRoute
    data object Notifications : AppRoute
    data object MyDetails : AppRoute
    data object LanguageSettings : AppRoute
    data object Help : AppRoute
    data object Terms : AppRoute
    data object Privacy : AppRoute
}

data class EqubUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val user: UserProfile = UserProfile("usr_001", "Dawit Bekele", "+251 911 59 88 30"),
    val backStack: List<AppRoute> = listOf(AppRoute.Home),
    val nowEpochMs: Long = System.currentTimeMillis(),

    val isLoadingCampaigns: Boolean = true,
    val campaigns: List<CarCampaign> = emptyList(),
    val errorMessage: String? = null,

    val activeSelectionCampaignId: String? = null,
    val rangeBuckets: List<TicketRangeBucket> = emptyList(),
    val selectedRangeBucket: TicketRangeBucket? = null,
    val ticketsInRange: List<TicketNumberItem> = emptyList(),
    val selectedTicketNumber: Int? = null,
    val isLoadingTickets: Boolean = false,
    val isReserving: Boolean = false,

    val currentReservation: Reservation? = null,
    val paymentConfigs: List<PaymentMethodConfig> = emptyList(),
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.TELEBIRR,
    val paymentPhase: PaymentUiPhase = PaymentUiPhase.SELECT_METHOD,
    val activePaymentSession: PaymentGatewaySession? = null,
    val pendingCheckoutUrl: String? = null,
    val paymentIdempotencyKey: String? = null,
    val paymentErrorMessage: String? = null,
    val isVerifyingPayment: Boolean = false,

    val customerTickets: List<CustomerTicket> = emptyList(),
    val upcomingDraws: List<DrawSchedule> = emptyList(),
    val completedDraws: List<DrawResult> = emptyList(),
    val checkQuery: String = "",
    val checkOutcomes: List<TicketCheckOutcome> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val notificationPrefs: NotificationPreferences = NotificationPreferences(),

    val snackbarMessage: String? = null,
) {
    val currentRoute: AppRoute get() = backStack.lastOrNull() ?: AppRoute.Home

    val activeTab: BottomTab
        get() = when (currentRoute) {
            AppRoute.Home -> BottomTab.HOME
            AppRoute.MyTickets -> BottomTab.MY_TICKETS
            AppRoute.Draws -> BottomTab.DRAWS
            AppRoute.Profile -> BottomTab.PROFILE
            else -> when (backStack.lastOrNull {
                it is AppRoute.Home || it is AppRoute.MyTickets || it is AppRoute.Draws || it is AppRoute.Profile
            }) {
                AppRoute.MyTickets -> BottomTab.MY_TICKETS
                AppRoute.Draws -> BottomTab.DRAWS
                AppRoute.Profile -> BottomTab.PROFILE
                else -> BottomTab.HOME
            }
        }

    val isBottomBarVisible: Boolean
        get() = currentRoute is AppRoute.Home ||
            currentRoute is AppRoute.MyTickets ||
            currentRoute is AppRoute.Draws ||
            currentRoute is AppRoute.Profile

    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }
}

class EqubViewModel(
    private val api: EqubApiService = PreviewEqubApiService(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(EqubUiState())
    val uiState: StateFlow<EqubUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
        startClockTicker()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(nowEpochMs = System.currentTimeMillis()) }
            }
        }
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCampaigns = true, errorMessage = null) }
            val user = api.getCurrentUser().getOrNull()
            val campaigns = api.fetchActiveCampaigns().getOrDefault(emptyList())
            val paymentConfigs = api.fetchPaymentConfigs().getOrDefault(emptyList())
            val tickets = api.fetchCustomerTickets().getOrDefault(emptyList())
            val upcoming = api.fetchUpcomingDraws().getOrDefault(emptyList())
            val completed = api.fetchCompletedDrawResults().getOrDefault(emptyList())
            val notifications = api.fetchNotifications().getOrDefault(emptyList())
            val prefs = api.fetchNotificationPreferences().getOrDefault(NotificationPreferences())
            _uiState.update { state ->
                state.copy(
                    user = user ?: state.user,
                    campaigns = campaigns,
                    paymentConfigs = paymentConfigs,
                    customerTickets = tickets,
                    upcomingDraws = upcoming,
                    completedDraws = completed,
                    notifications = notifications,
                    notificationPrefs = prefs,
                    isLoadingCampaigns = false,
                )
            }
        }
    }

    fun refreshCampaigns() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCampaigns = true) }
            val campaigns = api.fetchActiveCampaigns().getOrDefault(emptyList())
            val upcoming = api.fetchUpcomingDraws().getOrDefault(emptyList())
            _uiState.update {
                it.copy(campaigns = campaigns, upcomingDraws = upcoming, isLoadingCampaigns = false)
            }
        }
    }

    fun selectTab(tab: BottomTab) {
        val rootRoute = when (tab) {
            BottomTab.HOME -> AppRoute.Home
            BottomTab.MY_TICKETS -> AppRoute.MyTickets
            BottomTab.DRAWS -> AppRoute.Draws
            BottomTab.PROFILE -> AppRoute.Profile
        }
        _uiState.update { it.copy(backStack = listOf(rootRoute)) }
    }

    fun navigateTo(route: AppRoute) {
        _uiState.update { it.copy(backStack = it.backStack + route) }
    }

    fun navigateBack(): Boolean {
        val stack = _uiState.value.backStack
        if (stack.size <= 1) return false
        _uiState.update { it.copy(backStack = stack.dropLast(1)) }
        return true
    }

    fun openCarDetails(campaignId: String) {
        navigateTo(AppRoute.CarDetails(campaignId))
    }

    fun openTicketSelection(campaignId: String) {
        navigateTo(AppRoute.TicketSelection(campaignId))
        viewModelScope.launch {
            _uiState.update {
                it.copy(activeSelectionCampaignId = campaignId, isLoadingTickets = true, selectedTicketNumber = null)
            }
            val buckets = api.fetchTicketRangeBuckets(campaignId).getOrDefault(emptyList())
            val firstBucket = buckets.firstOrNull { it.availableCount > 0 } ?: buckets.firstOrNull()
            val items = if (firstBucket != null) {
                api.fetchTicketsInRange(campaignId, firstBucket.start, firstBucket.end).getOrDefault(emptyList())
            } else {
                emptyList()
            }
            _uiState.update {
                it.copy(rangeBuckets = buckets, selectedRangeBucket = firstBucket, ticketsInRange = items, isLoadingTickets = false)
            }
        }
    }

    fun selectRangeBucket(bucket: TicketRangeBucket) {
        val campaignId = _uiState.value.activeSelectionCampaignId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(selectedRangeBucket = bucket, isLoadingTickets = true) }
            val items = api.fetchTicketsInRange(campaignId, bucket.start, bucket.end).getOrDefault(emptyList())
            _uiState.update { it.copy(ticketsInRange = items, isLoadingTickets = false) }
        }
    }

    fun selectTicketNumber(number: Int) {
        _uiState.update { state ->
            val next = if (state.selectedTicketNumber == number) null else number
            state.copy(selectedTicketNumber = next)
        }
    }

    fun quickPickAvailableNumber() {
        val campaignId = _uiState.value.activeSelectionCampaignId ?: return
        viewModelScope.launch {
            api.pickRandomAvailableNumber(campaignId).onSuccess { number ->
                val bucket = _uiState.value.rangeBuckets.firstOrNull { number in it.start..it.end }
                if (bucket != null) {
                    val items = api.fetchTicketsInRange(campaignId, bucket.start, bucket.end).getOrDefault(emptyList())
                    _uiState.update {
                        it.copy(selectedRangeBucket = bucket, ticketsInRange = items, selectedTicketNumber = number)
                    }
                } else {
                    _uiState.update { it.copy(selectedTicketNumber = number) }
                }
            }
        }
    }

    fun reserveSelectedTicket() {
        val campaignId = _uiState.value.activeSelectionCampaignId ?: return
        val number = _uiState.value.selectedTicketNumber ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isReserving = true) }
            api.reserveTicket(campaignId, number).fold(
                onSuccess = { reservation ->
                    val refreshedCampaigns = api.fetchActiveCampaigns().getOrDefault(_uiState.value.campaigns)
                    val refreshedTickets = api.fetchCustomerTickets().getOrDefault(_uiState.value.customerTickets)
                    _uiState.update {
                        it.copy(
                            isReserving = false,
                            currentReservation = reservation,
                            campaigns = refreshedCampaigns,
                            customerTickets = refreshedTickets,
                            selectedPaymentMethod = PaymentMethod.TELEBIRR,
                            paymentPhase = PaymentUiPhase.SELECT_METHOD,
                            activePaymentSession = null,
                            pendingCheckoutUrl = null,
                            paymentIdempotencyKey = "idem_${reservation.id}",
                            paymentErrorMessage = null,
                            isVerifyingPayment = false,
                        )
                    }
                    navigateTo(AppRoute.Payment(reservation.id))
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(isReserving = false, snackbarMessage = err.message ?: "Unable to reserve ticket")
                    }
                },
            )
        }
    }

    fun openPaymentForExistingTicket(ticket: CustomerTicket) {
        val resId = ticket.reservationId ?: return
        val reservation = Reservation(
            id = resId,
            campaignId = ticket.campaignId,
            ticketNumber = ticket.ticketNumber,
            userId = _uiState.value.user.id,
            amountBirr = ticket.ticketPriceBirr,
            createdAtEpochMs = ticket.issuedAtEpochMs,
            expiresAtEpochMs = ticket.reservationExpiresAtEpochMs ?: (System.currentTimeMillis() + 30 * 60_000L),
            isActive = true,
        )
        val initialPhase = when (ticket.paymentStatus) {
            PaymentStatus.PAYMENT_PROCESSING -> PaymentUiPhase.PROCESSING
            PaymentStatus.FAILED -> PaymentUiPhase.FAILED
            else -> PaymentUiPhase.SELECT_METHOD
        }
        _uiState.update {
            it.copy(
                currentReservation = reservation,
                paymentPhase = initialPhase,
                pendingCheckoutUrl = null,
                paymentIdempotencyKey = "idem_${reservation.id}",
                paymentErrorMessage = null,
                isVerifyingPayment = false,
            )
        }
        navigateTo(AppRoute.Payment(resId))
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { state ->
            if (state.paymentPhase == PaymentUiPhase.INITIATING) {
                state
            } else {
                state.copy(
                    selectedPaymentMethod = method,
                    paymentPhase = if (state.paymentPhase == PaymentUiPhase.GATEWAY_NOT_CONFIGURED) {
                        PaymentUiPhase.SELECT_METHOD
                    } else {
                        state.paymentPhase
                    },
                    paymentErrorMessage = null,
                )
            }
        }
    }

    fun cancelActiveReservation(reservationId: String) {
        viewModelScope.launch {
            api.releaseReservation(reservationId)
            val campaigns = api.fetchActiveCampaigns().getOrDefault(_uiState.value.campaigns)
            val tickets = api.fetchCustomerTickets().getOrDefault(_uiState.value.customerTickets)
            _uiState.update {
                it.copy(
                    currentReservation = null,
                    activePaymentSession = null,
                    pendingCheckoutUrl = null,
                    paymentPhase = PaymentUiPhase.SELECT_METHOD,
                    campaigns = campaigns,
                    customerTickets = tickets,
                    backStack = listOf(AppRoute.Home),
                    snackbarMessage = "Number released",
                )
            }
        }
    }

    fun initiateDirectPayment() {
        val state = _uiState.value
        val reservation = state.currentReservation ?: return
        if (state.paymentPhase == PaymentUiPhase.INITIATING) return
        val idempotencyKey = state.paymentIdempotencyKey ?: "idem_${reservation.id}"

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    paymentPhase = PaymentUiPhase.INITIATING,
                    paymentErrorMessage = null,
                    paymentIdempotencyKey = idempotencyKey,
                )
            }
            api.initiateOnlinePayment(
                reservationId = reservation.id,
                method = state.selectedPaymentMethod,
                idempotencyKey = idempotencyKey,
            ).fold(
                onSuccess = { session ->
                    val tickets = api.fetchCustomerTickets().getOrDefault(_uiState.value.customerTickets)
                    val safeUrl = session.checkoutUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
                    val nextPhase = when {
                        safeUrl != null -> PaymentUiPhase.PROCESSING
                        !session.isLiveGatewayConfigured -> PaymentUiPhase.GATEWAY_NOT_CONFIGURED
                        session.status == PaymentStatus.FAILED -> PaymentUiPhase.FAILED
                        else -> PaymentUiPhase.PROCESSING
                    }
                    _uiState.update {
                        it.copy(
                            activePaymentSession = session,
                            pendingCheckoutUrl = safeUrl,
                            paymentPhase = nextPhase,
                            customerTickets = tickets,
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(paymentPhase = PaymentUiPhase.FAILED, paymentErrorMessage = err.message)
                    }
                },
            )
        }
    }

    fun onCheckoutLaunched() {
        _uiState.update { it.copy(pendingCheckoutUrl = null) }
    }

    fun onReturnedFromPaymentGateway(paymentIdFromUri: String? = null) {
        val paymentId = paymentIdFromUri ?: _uiState.value.activePaymentSession?.paymentId ?: return
        _uiState.update { it.copy(paymentPhase = PaymentUiPhase.PROCESSING) }
        checkPaymentStatus(paymentId)
    }

    fun checkPaymentStatus(explicitPaymentId: String? = null) {
        val paymentId = explicitPaymentId ?: _uiState.value.activePaymentSession?.paymentId ?: return
        if (_uiState.value.isVerifyingPayment) return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingPayment = true) }
            api.verifyOnlinePayment(paymentId).fold(
                onSuccess = { record ->
                    val tickets = api.fetchCustomerTickets().getOrDefault(_uiState.value.customerTickets)
                    val campaigns = api.fetchActiveCampaigns().getOrDefault(_uiState.value.campaigns)
                    val notifications = api.fetchNotifications().getOrDefault(_uiState.value.notifications)
                    when (record.status) {
                        PaymentStatus.CONFIRMED -> {
                            val ticket = tickets.firstOrNull { it.reservationId == record.reservationId }
                            _uiState.update {
                                it.copy(
                                    isVerifyingPayment = false,
                                    customerTickets = tickets,
                                    campaigns = campaigns,
                                    notifications = notifications,
                                    currentReservation = null,
                                    activePaymentSession = null,
                                    paymentPhase = PaymentUiPhase.SELECT_METHOD,
                                    backStack = listOf(
                                        AppRoute.Home,
                                        AppRoute.TicketConfirmation(
                                            ticketId = ticket?.id ?: "tkt_${record.reservationId}",
                                            justSubmitted = true,
                                        ),
                                    ),
                                )
                            }
                        }
                        PaymentStatus.FAILED -> {
                            _uiState.update {
                                it.copy(
                                    isVerifyingPayment = false,
                                    customerTickets = tickets,
                                    paymentPhase = PaymentUiPhase.FAILED,
                                    paymentErrorMessage = record.failureReasonEn,
                                )
                            }
                        }
                        PaymentStatus.PAYMENT_PROCESSING,
                        PaymentStatus.WAITING_FOR_PAYMENT -> {
                            _uiState.update {
                                it.copy(
                                    isVerifyingPayment = false,
                                    customerTickets = tickets,
                                    paymentPhase = PaymentUiPhase.PROCESSING,
                                )
                            }
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isVerifyingPayment = false,
                            paymentPhase = PaymentUiPhase.FAILED,
                            paymentErrorMessage = err.message,
                        )
                    }
                },
            )
        }
    }

    fun retryPayment() {
        val reservation = _uiState.value.currentReservation ?: return
        _uiState.update {
            it.copy(
                paymentPhase = PaymentUiPhase.SELECT_METHOD,
                activePaymentSession = null,
                pendingCheckoutUrl = null,
                paymentErrorMessage = null,
                paymentIdempotencyKey = "idem_${reservation.id}_${UUID.randomUUID().toString().take(6)}",
            )
        }
    }

    fun updateCheckQuery(query: String) {
        _uiState.update { it.copy(checkQuery = query.filter { ch -> ch.isDigit() }.take(5)) }
    }

    fun runTicketCheck() {
        val num = _uiState.value.checkQuery.toIntOrNull() ?: return
        viewModelScope.launch {
            val outcomes = api.checkTicketAgainstResults(num).getOrDefault(emptyList())
            _uiState.update { it.copy(checkOutcomes = outcomes) }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            val updated = api.markAllNotificationsRead().getOrDefault(_uiState.value.notifications)
            _uiState.update { it.copy(notifications = updated) }
        }
    }

    fun updateNotificationPrefs(prefs: NotificationPreferences) {
        viewModelScope.launch {
            val saved = api.updateNotificationPreferences(prefs).getOrDefault(prefs)
            _uiState.update { it.copy(notificationPrefs = saved) }
        }
    }

    fun updateLanguage(language: AppLanguage) {
        _uiState.update {
            it.copy(language = language, user = it.user.copy(preferredLanguage = language))
        }
    }

    fun updateUserDetails(fullName: String, phoneNumber: String) {
        viewModelScope.launch {
            api.updateUserProfile(fullName, phoneNumber).onSuccess { updated ->
                _uiState.update { it.copy(user = updated, snackbarMessage = "Profile saved") }
                navigateBack()
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun findCampaign(id: String): CarCampaign? = _uiState.value.campaigns.firstOrNull { it.id == id }
    fun findTicket(id: String): CustomerTicket? = _uiState.value.customerTickets.firstOrNull { it.id == id }
}
