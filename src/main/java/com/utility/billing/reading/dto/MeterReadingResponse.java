package com.utility.billing.reading.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.reading.MeterReading;

import io.swagger.v3.oas.annotations.media.Schema;

/** API response DTO for a captured meter reading. */
@Schema(description = "Meter reading details response")
public record MeterReadingResponse(

		@Schema(example = "1") Long id,
		@Schema(example = "1") Long meterId,
		@Schema(example = "MTR-2024-001") String meterNumber,
		@Schema(example = "Jean Baptiste Uwimana") String customerFullNames,
		@Schema(example = "1250.50") BigDecimal previousReading,
		@Schema(example = "1340.75") BigDecimal currentReading,
		@Schema(example = "90.25") BigDecimal unitsConsumed,
		@Schema(example = "2026-06-01") LocalDate readingDate,
		@Schema(example = "6") int billingMonth,
		@Schema(example = "2026") int billingYear,
		@Schema(example = "1") Long capturedById,
		@Schema(example = "Jane Operator") String capturedByFullNames,
		@Schema(example = "2026-06-05T09:00:00Z") Instant createdAt) {

	public static MeterReadingResponse from(MeterReading reading) {
		return new MeterReadingResponse(
				reading.getId(),
				reading.getMeter().getId(),
				reading.getMeter().getMeterNumber(),
				reading.getMeter().getCustomer().getFullNames(),
				reading.getPreviousReading(),
				reading.getCurrentReading(),
				reading.getUnitsConsumed(),
				reading.getReadingDate(),
				reading.getBillingMonth(),
				reading.getBillingYear(),
				reading.getCapturedBy().getId(),
				reading.getCapturedBy().getFullNames(),
				reading.getCreatedAt());
	}
}
