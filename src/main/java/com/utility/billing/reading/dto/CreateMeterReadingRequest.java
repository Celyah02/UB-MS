package com.utility.billing.reading.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

/**
 * Request body for capturing a monthly meter reading.
 * Business rules (current > previous, active meter, unique month/year)
 * are enforced in MeterReadingService.
 */
@Schema(description = "Request to capture a meter reading")
public record CreateMeterReadingRequest(

		@Schema(example = "1", description = "ID of the meter being read")
		@NotNull(message = "Meter ID is required")
		Long meterId,

		@Schema(example = "1250.50", description = "Meter value at the start of this billing period")
		@NotNull(message = "Previous reading is required")
		@DecimalMin(value = "0.0", inclusive = true, message = "Previous reading must be zero or greater")
		BigDecimal previousReading,

		@Schema(example = "1340.75", description = "Meter value captured today — must exceed previous reading")
		@NotNull(message = "Current reading is required")
		@DecimalMin(value = "0.0", inclusive = false, message = "Current reading must be greater than zero")
		BigDecimal currentReading,

		@Schema(example = "2026-06-01", description = "Date the reading was taken (today or in the past)")
		@NotNull(message = "Reading date is required")
		@PastOrPresent(message = "Reading date cannot be in the future")
		LocalDate readingDate) {
}
