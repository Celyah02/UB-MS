package com.utility.billing.tariff.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Late payment penalty applied after the grace period expires. */
@Schema(description = "Late payment penalty configuration")
public record PenaltyConfigRequest(

		@Schema(example = "Late Payment Penalty")
		@NotBlank(message = "Penalty name is required")
		String penaltyName,

		@Schema(example = "5.00", description = "Penalty rate as percentage of outstanding balance")
		@NotNull(message = "Penalty rate is required")
		@DecimalMin(value = "0.01", message = "Penalty rate must be greater than 0%")
		@DecimalMax(value = "100.00", message = "Penalty rate cannot exceed 100%")
		BigDecimal penaltyRatePercent,

		@Schema(example = "30", description = "Days after due date before penalty applies")
		@NotNull(message = "Grace days is required")
		@Min(value = 1, message = "Grace days must be at least 1")
		Integer graceDays) {
}
