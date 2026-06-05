package com.utility.billing.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.utility.billing.payment.PaymentMethod;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

/**
 * Request body for recording a payment against a bill.
 * Supports both partial and full payments.
 */
@Schema(description = "Request to record a customer payment")
public record RecordPaymentRequest(

		@Schema(example = "1", description = "ID of the bill being paid")
		@NotNull(message = "Bill ID is required")
		Long billId,

		@Schema(example = "3000.00", description = "Amount paid in RWF. Must be > 0.")
		@NotNull(message = "Amount paid is required")
		@DecimalMin(value = "0.01", message = "Amount paid must be greater than zero")
		BigDecimal amountPaid,

		@Schema(example = "MOBILE_MONEY", description = "CASH, BANK_TRANSFER, or MOBILE_MONEY")
		@NotNull(message = "Payment method is required")
		PaymentMethod paymentMethod,

		@Schema(example = "2026-06-05", description = "Date the payment was received. Cannot be in the future.")
		@NotNull(message = "Payment date is required")
		@PastOrPresent(message = "Payment date cannot be in the future")
		LocalDate paymentDate) {
}
