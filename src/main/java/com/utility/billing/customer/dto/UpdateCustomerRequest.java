package com.utility.billing.customer.dto;

import com.utility.billing.common.validation.ValidationPatterns;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Request body for updating an existing customer's mutable fields. */
@Schema(description = "Request to update a customer's details")
public record UpdateCustomerRequest(

		@Schema(example = "Jean Baptiste Uwimana")
		@Size(min = 3, max = 150, message = "Full names must be between 3 and 150 characters")
		String fullNames,

		@Schema(example = "jean.uwimana@example.com")
		@Email(message = "Please provide a valid email address")
		String email,

		@Schema(example = "0788123456")
		@Pattern(regexp = ValidationPatterns.RWANDA_PHONE, message = "Please provide a valid Rwanda phone number (e.g. 0788123456)")
		String phoneNumber,

		@Schema(example = "KG 15 Ave, Kigali")
		@Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters")
		String address) {
}
