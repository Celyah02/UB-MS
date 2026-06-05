package com.utility.billing.customer.dto;

import com.utility.billing.common.validation.ValidationPatterns;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Request body for registering a new utility customer. */
@Schema(description = "Request to create a new utility customer")
public record CreateCustomerRequest(

		@Schema(example = "Jean Baptiste Uwimana")
		@NotBlank(message = "Full names are required")
		@Size(min = 3, max = 150, message = "Full names must be between 3 and 150 characters")
		String fullNames,

		@Schema(example = "1199780123456789")
		@NotBlank(message = "National ID is required")
		@Pattern(regexp = ValidationPatterns.RWANDA_NATIONAL_ID, message = "National ID must be exactly 16 digits")
		String nationalId,

		@Schema(example = "jean.uwimana@example.com")
		@NotBlank(message = "Email is required")
		@Email(message = "Please provide a valid email address")
		String email,

		@Schema(example = "0788123456")
		@NotBlank(message = "Phone number is required")
		@Pattern(regexp = ValidationPatterns.RWANDA_PHONE, message = "Please provide a valid Rwanda phone number (e.g. 0788123456)")
		String phoneNumber,

		@Schema(example = "KG 15 Ave, Kigali")
		@NotBlank(message = "Address is required")
		@Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters")
		String address) {
}
