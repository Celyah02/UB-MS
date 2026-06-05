package com.utility.billing.user.dto;

import com.utility.billing.user.UserStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to update a user's status")
public record UpdateUserStatusRequest(
		@Schema(example = "ACTIVE")
		@NotNull(message = "Status is required")
		UserStatus status) {
}
