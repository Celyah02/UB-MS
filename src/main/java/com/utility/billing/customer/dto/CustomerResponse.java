package com.utility.billing.customer.dto;

import java.time.Instant;

import com.utility.billing.customer.Customer;
import com.utility.billing.customer.CustomerStatus;

import io.swagger.v3.oas.annotations.media.Schema;

/** API response DTO for a customer record. */
@Schema(description = "Customer details response")
public record CustomerResponse(
		@Schema(example = "1") Long id,
		@Schema(example = "Jean Baptiste Uwimana") String fullNames,
		@Schema(example = "1199780123456789") String nationalId,
		@Schema(example = "jean.uwimana@example.com") String email,
		@Schema(example = "0788123456") String phoneNumber,
		@Schema(example = "KG 15 Ave, Kigali") String address,
		@Schema(example = "ACTIVE") CustomerStatus status,
		@Schema(example = "2026-06-05T10:00:00Z") Instant createdAt) {

	public static CustomerResponse from(Customer customer) {
		return new CustomerResponse(
				customer.getId(),
				customer.getFullNames(),
				customer.getNationalId(),
				customer.getEmail(),
				customer.getPhoneNumber(),
				customer.getAddress(),
				customer.getStatus(),
				customer.getCreatedAt());
	}
}
