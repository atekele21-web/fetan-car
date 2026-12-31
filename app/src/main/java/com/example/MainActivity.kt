package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.localization.stringsFor
import com.example.model.PaymentStatus
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.screens.CarDetailsScreen
import com.example.ui.screens.DrawsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoTextScreen
import com.example.ui.screens.LanguageScreen
import com.example.ui.screens.MyDetailsScreen
import com.example.ui.screens.MyTicketsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TicketConfirmationScreen
import com.example.ui.screens.TicketSelectionScreen
import com.example.ui.theme.FetanCarEqubTheme
import com.example.ui.theme.StudioCanvas
import com.example.viewmodel.AppRoute
import com.example.viewmodel.BottomTab
import com.example.viewmodel.EqubViewModel

class MainActivity : ComponentActivity() {

    private val equbViewModel: EqubViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.White.toArgb(), Color.White.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
        )
        handlePaymentReturnIntent(intent)
        setContent {
            FetanCarEqubTheme {
                FetanCarEqubApp(viewModel = equbViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handlePaymentReturnIntent(intent)
    }

    private fun handlePaymentReturnIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "fetancarequb" && data.host == "payment") {
            val paymentId = data.getQueryParameter("payment_id")
            equbViewModel.onReturnedFromPaymentGateway(paymentId)
        }
    }
}

@Composable
fun FetanCarEqubApp(viewModel: EqubViewModel) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsFor(state.language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.pendingCheckoutUrl) {
        val checkoutUrl = state.pendingCheckoutUrl
        if (!checkoutUrl.isNullOrBlank() && checkoutUrl.startsWith("https://", ignoreCase = true)) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl)))
            }.onFailure {
                viewModel.showMessage(strings.paymentFailedBody)
            }
            viewModel.onCheckoutLaunched()
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    val pendingTicketsCount = remember(state.customerTickets) {
        state.customerTickets.count {
            it.paymentStatus == PaymentStatus.WAITING_FOR_PAYMENT ||
                it.paymentStatus == PaymentStatus.PAYMENT_PROCESSING
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioCanvas).statusBarsPadding()) {
        AnimatedContent(
            targetState = state.currentRoute,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "route_transition",
            modifier = Modifier.fillMaxSize(),
        ) { route ->
            when (route) {
                AppRoute.Home -> HomeScreen(
                    campaigns = state.campaigns,
                    isLoading = state.isLoadingCampaigns,
                    unreadCount = state.unreadNotificationCount,
                    nowEpochMs = state.nowEpochMs,
                    strings = strings,
                    onOpenNotifications = { viewModel.navigateTo(AppRoute.Notifications) },
                    onRefresh = viewModel::refreshCampaigns,
                    onSelectCampaign = { viewModel.openCarDetails(it.id) },
                )

                AppRoute.MyTickets -> MyTicketsScreen(
                    tickets = state.customerTickets,
                    nowEpochMs = state.nowEpochMs,
                    strings = strings,
                    onBrowseCars = { viewModel.selectTab(BottomTab.HOME) },
                    onOpenTicket = { ticket -> viewModel.navigateTo(AppRoute.TicketConfirmation(ticket.id, justSubmitted = false)) },
                    onPayTicket = viewModel::openPaymentForExistingTicket,
                )

                AppRoute.Draws -> DrawsScreen(
                    upcomingDraws = state.upcomingDraws,
                    completedDraws = state.completedDraws,
                    checkQuery = state.checkQuery,
                    checkOutcomes = state.checkOutcomes,
                    nowEpochMs = state.nowEpochMs,
                    strings = strings,
                    onCheckQueryChange = viewModel::updateCheckQuery,
                    onRunCheck = viewModel::runTicketCheck,
                    onOpenCampaign = viewModel::openCarDetails,
                )

                AppRoute.Profile -> ProfileScreen(
                    user = state.user,
                    language = state.language,
                    strings = strings,
                    onOpenMyDetails = { viewModel.navigateTo(AppRoute.MyDetails) },
                    onOpenMyTickets = { viewModel.selectTab(BottomTab.MY_TICKETS) },
                    onOpenNotifications = { viewModel.navigateTo(AppRoute.Notifications) },
                    onOpenLanguage = { viewModel.navigateTo(AppRoute.LanguageSettings) },
                    onOpenHelp = { viewModel.navigateTo(AppRoute.Help) },
                    onOpenTerms = { viewModel.navigateTo(AppRoute.Terms) },
                    onOpenPrivacy = { viewModel.navigateTo(AppRoute.Privacy) },
                    onLogoutConfirmed = { viewModel.showMessage("Signed out (preview mode)") },
                )

                is AppRoute.CarDetails -> {
                    val campaign = viewModel.findCampaign(route.campaignId) ?: state.campaigns.firstOrNull()
                    if (campaign != null) {
                        CarDetailsScreen(
                            campaign = campaign,
                            language = state.language,
                            nowEpochMs = state.nowEpochMs,
                            strings = strings,
                            onBack = { viewModel.navigateBack() },
                            onChooseNumber = { viewModel.openTicketSelection(campaign.id) },
                        )
                    }
                }

                is AppRoute.TicketSelection -> {
                    val campaign = viewModel.findCampaign(route.campaignId) ?: state.campaigns.firstOrNull()
                    if (campaign != null) {
                        TicketSelectionScreen(
                            campaign = campaign,
                            buckets = state.rangeBuckets,
                            selectedBucket = state.selectedRangeBucket,
                            tickets = state.ticketsInRange,
                            selectedTicketNumber = state.selectedTicketNumber,
                            isLoading = state.isLoadingTickets,
                            isReserving = state.isReserving,
                            strings = strings,
                            onBack = { viewModel.navigateBack() },
                            onSelectBucket = viewModel::selectRangeBucket,
                            onSelectTicket = viewModel::selectTicketNumber,
                            onQuickPick = viewModel::quickPickAvailableNumber,
                            onContinue = viewModel::reserveSelectedTicket,
                        )
                    }
                }

                is AppRoute.Payment -> {
                    val reservation = state.currentReservation
                    if (reservation != null) {
                        val campaign = viewModel.findCampaign(reservation.campaignId)
                        PaymentScreen(
                            reservation = reservation,
                            campaign = campaign,
                            paymentConfigs = state.paymentConfigs,
                            selectedMethod = state.selectedPaymentMethod,
                            paymentPhase = state.paymentPhase,
                            errorMessage = state.paymentErrorMessage,
                            isVerifying = state.isVerifyingPayment,
                            nowEpochMs = state.nowEpochMs,
                            language = state.language,
                            strings = strings,
                            onBack = { viewModel.navigateBack() },
                            onSelectMethod = viewModel::selectPaymentMethod,
                            onPayNow = viewModel::initiateDirectPayment,
                            onCheckStatus = { viewModel.checkPaymentStatus() },
                            onRetry = viewModel::retryPayment,
                            onCancelReservation = { viewModel.cancelActiveReservation(reservation.id) },
                        )
                    }
                }

                is AppRoute.TicketConfirmation -> {
                    val ticket = viewModel.findTicket(route.ticketId)
                    if (ticket != null) {
                        TicketConfirmationScreen(
                            ticket = ticket,
                            justSubmitted = route.justSubmitted,
                            strings = strings,
                            onBack = { viewModel.navigateBack() },
                            onViewMyTickets = { viewModel.selectTab(BottomTab.MY_TICKETS) },
                            onBackHome = { viewModel.selectTab(BottomTab.HOME) },
                            onPayNow = { viewModel.openPaymentForExistingTicket(ticket) },
                        )
                    }
                }

                AppRoute.Notifications -> NotificationsScreen(
                    notifications = state.notifications,
                    preferences = state.notificationPrefs,
                    language = state.language,
                    strings = strings,
                    onBack = { viewModel.navigateBack() },
                    onMarkAllRead = viewModel::markAllNotificationsRead,
                    onUpdatePreferences = viewModel::updateNotificationPrefs,
                )

                AppRoute.MyDetails -> MyDetailsScreen(
                    user = state.user,
                    strings = strings,
                    onBack = { viewModel.navigateBack() },
                    onSave = viewModel::updateUserDetails,
                )

                AppRoute.LanguageSettings -> LanguageScreen(
                    currentLanguage = state.language,
                    strings = strings,
                    onBack = { viewModel.navigateBack() },
                    onSelectLanguage = {
                        viewModel.updateLanguage(it)
                        viewModel.navigateBack()
                    },
                )

                AppRoute.Help -> InfoTextScreen(
                    title = strings.helpItem,
                    bodyLines = listOf(
                        "1. Pick an available car on Home and tap BUY.",
                        "2. Choose a number range and tap an available ticket number (or tap Any Free #).",
                        "3. Your selected number is reserved for 30 minutes while you pay directly via Telebirr or Bank Payment.",
                        "4. After authorization, return to Fetan Car Equb. Payment is verified automatically with your provider.",
                        "5. Once confirmed by the backend, your ticket appears immediately in My Tickets.",
                    ),
                    onBack = { viewModel.navigateBack() },
                )

                AppRoute.Terms -> InfoTextScreen(
                    title = strings.termsItem,
                    bodyLines = listOf(
                        "Reservations are held for a limited backend-controlled duration. Unpaid reservations automatically expire and return to the pool.",
                        "A ticket number is officially confirmed only after backend verification from Telebirr or the configured bank payment gateway.",
                        "Duplicate payments and duplicate ticket confirmations are blocked through server-side transaction verification.",
                    ),
                    onBack = { viewModel.navigateBack() },
                )

                AppRoute.Privacy -> InfoTextScreen(
                    title = strings.privacyItem,
                    bodyLines = listOf(
                        "Your phone number is collected strictly to reach you regarding ticket confirmations and draw results.",
                        "Published draw winner names are masked to protect customer privacy.",
                        "Payment credentials are never stored in this mobile app.",
                    ),
                    onBack = { viewModel.navigateBack() },
                )
            }
        }

        AnimatedVisibility(
            visible = state.isBottomBarVisible,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(200)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            LiquidGlassBottomBar(
                activeTab = state.activeTab,
                strings = strings,
                ticketBadgeCount = pendingTicketsCount,
                onSelectTab = viewModel::selectTab,
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (state.isBottomBarVisible) 96.dp else 18.dp, start = 16.dp, end = 16.dp),
        )
    }
}
