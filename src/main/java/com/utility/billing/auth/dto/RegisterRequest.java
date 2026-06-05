package com.utility.billing.auth.dto;

import com.utility.billing.common.validation.ValidationPatterns;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Request body for public user self-registration. */
public record RegisterRequest(
		@Schema(example = "Jean Baptiste Uwimana")
		@NotBlank(message = "Full names are required")
		@Size(min = 3, max = 150, message = "Full names must be between 3 and 150 characters")
		String fullNames,

		@Schema(example = "jean.uwimana@example.com")
		@NotBlank(message = "Email is required")
		@Email(message = "Please provide a valid email address")
		String email,

		@Schema(example = "0788123456")
		@NotBlank(message = "Phone number is required")
		@Pattern(regexp = ValidationPatterns.RWANDA_PHONE, message = "Please provide a valid Rwanda phone number (e.g. 0788123456)")
		String phoneNumber,

		@Schema(example = "User123!")
		@NotBlank(message = "Password is required")
		@Size(min = 8, message = "Password must contain at least 8 characters")
		@Pattern(regexp = ValidationPatterns.STRONG_PASSWORD, message = "Password must include uppercase, lowercase, number, and special character")
		String password) {
}
