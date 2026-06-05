package com.utility.billing.payment.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.payment.Payment;
import com.utility.billing.payment.PaymentMethod;

import io.swagger.v3.oas.annotations.media.Schema;

/** API response for a recorded payment transaction. */
@Schema(description = "Payment transaction details")
public record PaymentResponse(

		@Schema(example = "1") Long id,
		@Schema(example = "1") Long billId,
		@Schema(example = "BILL-202606-000001") String billReference,
		@Schema(example = "1") Long customerId,
		@Schema(example = "John Doe") String customerFullNames,
		@Schema(example = "3000.00") BigDecimal amountPaid,
		@Schema(example = "MOBILE_MONEY") PaymentMethod paymentMethod,
		@Schema(example = "2026-06-05") LocalDate paymentDate,
		@Schema(example = "3490.00") BigDecimal outstandingBalanceAfter,
		@Schema(example = "PARTIAL") String billStatusAfter,
		@Schema(example = "1") Long recordedById,
		@Schema(example = "Finance Officer") String recordedByName,
		@Schema(example = "2026-06-05T10:00:00Z") Instant createdAt) {

	public static PaymentResponse from(Payment p) {
		return new PaymentResponse(
				p.getId(),
				p.getBill().getId(),
				p.getBill().getBillReference(),
				p.getBill().getCustomer().getId(),
				p.getBill().getCustomer().getFullNames(),
				p.getAmountPaid(),
				p.getPaymentMethod(),
				p.getPaymentDate(),
				p.getBill().getOutstandingBalance(),
				p.getBill().getStatus().name(),
				p.getRecordedBy().getId(),
				p.getRecordedBy().getFullNames(),
				p.getCreatedAt());
	}
}
