package com.utility.billing.bill.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for generating a bill from an existing meter reading.
 * The active tariff for the reading's meter type is used automatically.
 */
@Schema(description = "Request to generate a bill from a captured meter reading")
public record GenerateBillRequest(

		@Schema(example = "1", description = "ID of the meter reading to bill")
		@NotNull(message = "Meter reading ID is required")
		Long meterReadingId) {
}
