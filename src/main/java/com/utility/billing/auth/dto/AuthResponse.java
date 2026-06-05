package com.utility.billing.auth.dto;

import com.utility.billing.user.Role;
import com.utility.billing.user.UserStatus;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response containing a JWT token and user profile")
public record AuthResponse(
		@Schema(description = "JWT access token")
		String token,
		@Schema(example = "Bearer")
		String tokenType,
		UserResponse user) {

	public static AuthResponse bearer(String token, UserResponse user) {
		return new AuthResponse(token, "Bearer", user);
	}

	public record UserResponse(
			@Schema(example = "1")
			Long id,
			@Schema(example = "Jean Baptiste Uwimana")
			String fullNames,
			@Schema(example = "jean.uwimana@example.com")
			String email,
			@Schema(example = "+250788123456")
			String phoneNumber,
			@Schema(example = "ACTIVE")
			UserStatus status,
			@Schema(example = "ROLE_CUSTOMER")
			Role role) {
	}
}
