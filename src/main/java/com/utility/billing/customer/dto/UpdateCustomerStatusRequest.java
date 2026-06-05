package com.utility.billing.customer.dto;

import com.utility.billing.customer.CustomerStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Request to activate or deactivate a customer account. */
@Schema(description = "Request to change a customer's status")
public record UpdateCustomerStatusRequest(
		@Schema(example = "ACTIVE")
		@NotNull(message = "Status is required")
		CustomerStatus status) {
}
