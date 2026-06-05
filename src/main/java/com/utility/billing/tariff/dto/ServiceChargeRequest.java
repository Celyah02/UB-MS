package com.utility.billing.tariff.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** A fixed charge added to every bill (e.g. meter rental fee). */
@Schema(description = "A fixed service charge included on every bill")
public record ServiceChargeRequest(

		@Schema(example = "Meter Rental Fee")
		@NotBlank(message = "Charge name is required")
		String chargeName,

		@Schema(example = "500.00", description = "Fixed amount in RWF")
		@NotNull(message = "Amount is required")
		@DecimalMin(value = "0.01", message = "Amount must be greater than zero")
		BigDecimal amount) {
}
