package com.utility.billing.meter.dto;

import com.utility.billing.common.validation.ValidationPatterns;
import com.utility.billing.meter.MeterType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

/** Request body for registering a new meter on a customer account. */
@Schema(description = "Request to register a new utility meter")
public record CreateMeterRequest(

		@Schema(example = "5")
		@NotNull(message = "Customer ID is required")
		Long customerId,

		@Schema(example = "MTR-2024-001")
		@NotBlank(message = "Meter number is required")
		@Pattern(regexp = ValidationPatterns.METER_NUMBER, message = "Meter number must be 6-20 alphanumeric characters (dashes allowed)")
		String meterNumber,

		@Schema(example = "WATER")
		@NotNull(message = "Meter type is required (WATER or ELECTRICITY)")
		MeterType meterType,

		@Schema(example = "2024-01-15")
		@NotNull(message = "Installation date is required")
		@Past(message = "Installation date must be in the past")
		LocalDate installationDate) {
}
