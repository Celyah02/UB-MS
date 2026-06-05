package com.utility.billing.meter.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.meter.Meter;
import com.utility.billing.meter.MeterStatus;
import com.utility.billing.meter.MeterType;

import io.swagger.v3.oas.annotations.media.Schema;

/** API response DTO for a meter record. */
@Schema(description = "Meter details response")
public record MeterResponse(
		@Schema(example = "1") Long id,
		@Schema(example = "5") Long customerId,
		@Schema(example = "Jean Baptiste Uwimana") String customerFullNames,
		@Schema(example = "MTR-2024-001") String meterNumber,
		@Schema(example = "WATER") MeterType meterType,
		@Schema(example = "2024-01-15") LocalDate installationDate,
		@Schema(example = "ACTIVE") MeterStatus status,
		@Schema(example = "2026-06-05T10:00:00Z") Instant createdAt) {

	public static MeterResponse from(Meter meter) {
		return new MeterResponse(
				meter.getId(),
				meter.getCustomer().getId(),
				meter.getCustomer().getFullNames(),
				meter.getMeterNumber(),
				meter.getMeterType(),
				meter.getInstallationDate(),
				meter.getStatus(),
				meter.getCreatedAt());
	}
}
