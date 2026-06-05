package com.utility.billing.bill.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.bill.Bill;
import com.utility.billing.bill.BillStatus;

import io.swagger.v3.oas.annotations.media.Schema;

/** Full API response for a utility bill. */
@Schema(description = "Utility bill details with payment summary")
public record BillResponse(

		@Schema(example = "1") Long id,
		@Schema(example = "BILL-202606-000001") String billReference,

		@Schema(example = "1") Long customerId,
		@Schema(example = "John Doe") String customerFullNames,
		@Schema(example = "john@example.com") String customerEmail,

		@Schema(example = "1") Long meterId,
		@Schema(example = "MTR-001") String meterNumber,

		@Schema(example = "1") Long meterReadingId,
		@Schema(example = "1") Long tariffVersionId,
		@Schema(example = "WATER v2") String tariffDescription,

		@Schema(example = "6") int billingMonth,
		@Schema(example = "2026") int billingYear,

		@Schema(example = "5000.00") BigDecimal consumptionCharge,
		@Schema(example = "500.00") BigDecimal serviceChargesTotal,
		@Schema(example = "990.00") BigDecimal taxTotal,
		@Schema(example = "6490.00") BigDecimal totalAmount,
		@Schema(example = "0.00") BigDecimal amountPaid,
		@Schema(example = "6490.00") BigDecimal outstandingBalance,

		@Schema(example = "PENDING") BillStatus status,
		@Schema(example = "2026-07-05") LocalDate dueDate,

		@Schema(example = "1") Long generatedById,
		@Schema(example = "System Administrator") String generatedByName,
		@Schema(example = "2026-06-05T10:00:00Z") Instant createdAt) {

	public static BillResponse from(Bill b) {
		return new BillResponse(
				b.getId(),
				b.getBillReference(),
				b.getCustomer().getId(),
				b.getCustomer().getFullNames(),
				b.getCustomer().getEmail(),
				b.getMeter().getId(),
				b.getMeter().getMeterNumber(),
				b.getMeterReading().getId(),
				b.getTariffVersion().getId(),
				b.getMeter().getMeterType() + " v" + b.getTariffVersion().getVersionNumber(),
				b.getBillingMonth(),
				b.getBillingYear(),
				b.getConsumptionCharge(),
				b.getServiceChargesTotal(),
				b.getTaxTotal(),
				b.getTotalAmount(),
				b.getAmountPaid(),
				b.getOutstandingBalance(),
				b.getStatus(),
				b.getDueDate(),
				b.getGeneratedBy().getId(),
				b.getGeneratedBy().getFullNames(),
				b.getCreatedAt());
	}
}
