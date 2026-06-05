package com.utility.billing.tariff.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** A percentage tax applied on the consumption amount (e.g. VAT 18%). */
@Schema(description = "A tax rate applied on the consumption amount")
public record TaxConfigRequest(

		@Schema(example = "VAT")
		@NotBlank(message = "Tax name is required")
		String taxName,

		@Schema(example = "18.00", description = "Tax rate as a percentage (0.01–100.00)")
		@NotNull(message = "Tax rate is required")
		@DecimalMin(value = "0.01", message = "Tax rate must be greater than 0%")
		@DecimalMax(value = "100.00", message = "Tax rate cannot exceed 100%")
		BigDecimal taxRatePercent) {
}
