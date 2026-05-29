package com.template.ne.auth.dto;

import com.template.ne.user.UserRole;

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
			@Schema(example = "System")
			String firstName,
			@Schema(example = "Administrator")
			String lastName,
			@Schema(example = "admin@example.com")
			String email,
			@Schema(example = "ADMIN")
			UserRole role) {
	}
}
