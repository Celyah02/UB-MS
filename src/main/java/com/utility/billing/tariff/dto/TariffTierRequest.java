package com.utility.billing.tariff.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/** A single consumption band for TIERED pricing (e.g. 0–10 units at 200 RWF/unit). */
@Schema(description = "A consumption tier for tiered pricing")
public record TariffTierRequest(

		@Schema(example = "0.00", description = "Start of this consumption band (inclusive)")
		@NotNull(message = "Minimum units is required")
		@DecimalMin(value = "0.0", inclusive = true, message = "Minimum units must be zero or greater")
		BigDecimal minUnits,

		@Schema(example = "10.00", description = "End of this consumption band (null = unbounded top tier)")
		BigDecimal maxUnits,

		@Schema(example = "200.00", description = "Rate per unit in RWF for this band")
		@NotNull(message = "Rate per unit is required")
		@DecimalMin(value = "0.01", message = "Rate per unit must be greater than zero")
		BigDecimal ratePerUnit) {
}
