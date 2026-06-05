package com.utility.billing.meter.dto;

import com.utility.billing.meter.MeterStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Request to activate or deactivate a meter. */
@Schema(description = "Request to update a meter's status")
public record UpdateMeterStatusRequest(
		@Schema(example = "ACTIVE")
		@NotNull(message = "Status is required (ACTIVE or INACTIVE)")
		MeterStatus status) {
}
