package com.example.data

import com.example.model.PaymentGatewaySession
import com.example.model.PaymentMethod
import com.example.model.PaymentRecord
import com.example.model.PaymentStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface PaymentGatewayService {
    suspend fun initiatePayment(
        reservationId: String,
        campaignId: String,
        ticketNumber: Int,
        amountBirr: Int,
        method: PaymentMethod,
        idempotencyKey: String,
        returnUri: String = PAYMENT_RETURN_DEEP_LINK,
    ): Result<PaymentGatewaySession>

    suspend fun verifyPayment(paymentId: String): Result<PaymentRecord>

    companion object {
        const val PAYMENT_RETURN_DEEP_LINK = "fetancarequb://payment/return"
    }
}

class BackendReadyPaymentGatewayService : PaymentGatewayService {

    private val sessionsByIdempotencyKey = mutableMapOf<String, PaymentGatewaySession>()
    private val sessionsByPaymentId = mutableMapOf<String, PaymentGatewaySession>()
    private val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.US)

    override suspend fun initiatePayment(
        reservationId: String,
        campaignId: String,
        ticketNumber: Int,
        amountBirr: Int,
        method: PaymentMethod,
        idempotencyKey: String,
        returnUri: String,
    ): Result<PaymentGatewaySession> {
        sessionsByIdempotencyKey[idempotencyKey]?.let { existing ->
            if (existing.method == method) {
                return Result.success(existing)
            }
        }

        val now = System.currentTimeMillis()
        val paymentId = "pay_${UUID.randomUUID().toString().take(8)}"
        val session = PaymentGatewaySession(
            paymentId = paymentId,
            reservationId = reservationId,
            campaignId = campaignId,
            ticketNumber = ticketNumber,
            method = method,
            amountBirr = amountBirr,
            idempotencyKey = idempotencyKey,
            checkoutUrl = null,
            status = PaymentStatus.PAYMENT_PROCESSING,
            createdAtEpochMs = now,
            isLiveGatewayConfigured = false,
        )
        sessionsByIdempotencyKey[idempotencyKey] = session
        sessionsByPaymentId[paymentId] = session
        return Result.success(session)
    }

    override suspend fun verifyPayment(paymentId: String): Result<PaymentRecord> {
        val session = sessionsByPaymentId[paymentId]
            ?: return Result.failure(IllegalStateException("Payment session not found"))
        val now = System.currentTimeMillis()
        return Result.success(
            PaymentRecord(
                id = session.paymentId,
                reservationId = session.reservationId,
                campaignId = session.campaignId,
                ticketNumber = session.ticketNumber,
                method = session.method,
                amountBirr = session.amountBirr,
                transactionReference = "Pending verification",
                purchaseDateLabel = dateFormatter.format(Date(now)),
                status = PaymentStatus.PAYMENT_PROCESSING,
                initiatedAtEpochMs = session.createdAtEpochMs,
                verifiedAtEpochMs = null,
            )
        )
    }
}
