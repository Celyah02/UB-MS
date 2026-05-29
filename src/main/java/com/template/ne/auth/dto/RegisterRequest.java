package com.template.ne.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registration request for a normal user account")
public record RegisterRequest(
		@Schema(example = "Jordan")
		@NotBlank(message = "First name is required") String firstName,
		@Schema(example = "River")
		@NotBlank(message = "Last name is required") String lastName,
		@Schema(example = "jordan.river@example.com")
		@NotBlank(message = "Email is required") @Email(message = "Please provide a valid email address") String email,
		@Schema(example = "User123!")
		@NotBlank(message = "Password is required")
		@Size(min = 8, message = "Password must contain at least 8 characters")
		@Pattern(
				regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$",
				message = "Password must include uppercase, lowercase, number, and special character")
		String password) {
}
