package com.utility.billing.customer;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.customer.dto.CreateCustomerRequest;
import com.utility.billing.customer.dto.CustomerResponse;
import com.utility.billing.customer.dto.UpdateCustomerRequest;
import com.utility.billing.customer.dto.UpdateCustomerStatusRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST endpoints for managing utility customers.
 * Only ADMIN can create, update, or deactivate customers.
 */
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "Utility customer management")
public class CustomerController {

	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "Register a new customer",
			description = "Admin only. Creates a new customer record. Sends welcome email.",
			security = @SecurityRequirement(name = "bearerAuth"),
			responses = {
					@ApiResponse(responseCode = "201", description = "Customer created"),
					@ApiResponse(responseCode = "400", description = "Validation error or duplicate National ID / email / phone"),
					@ApiResponse(responseCode = "403", description = "Access denied")
			})
	public CustomerResponse create(@Valid @RequestBody CreateCustomerRequest request) {
		return customerService.create(request);
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "List all customers",
			description = "Returns all registered customers. Accessible by ADMIN, OPERATOR, and FINANCE.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<CustomerResponse> findAll() {
		return customerService.findAll();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "Get customer by ID",
			security = @SecurityRequirement(name = "bearerAuth"))
	public CustomerResponse findById(@PathVariable Long id) {
		return customerService.findById(id);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "Update customer details",
			description = "Admin only. Updates name, email, phone, or address. National ID cannot change.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public CustomerResponse update(
			@PathVariable Long id,
			@Valid @RequestBody UpdateCustomerRequest request) {
		return customerService.update(id, request);
	}

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "Update customer status",
			description = "Admin only. Activates or deactivates a customer. Sends status notification email.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public CustomerResponse updateStatus(
			@PathVariable Long id,
			@Valid @RequestBody UpdateCustomerStatusRequest request) {
		return customerService.updateStatus(id, request);
	}
}
