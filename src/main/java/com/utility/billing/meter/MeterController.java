package com.utility.billing.meter;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.meter.dto.CreateMeterRequest;
import com.utility.billing.meter.dto.MeterResponse;
import com.utility.billing.meter.dto.UpdateMeterStatusRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST endpoints for managing utility meters.
 * ADMIN creates meters and updates status; OPERATOR and ADMIN can view.
 */
@RestController
@RequestMapping("/api/meters")
@Tag(name = "Meters", description = "Utility meter management")
public class MeterController {

	private final MeterService meterService;

	public MeterController(MeterService meterService) {
		this.meterService = meterService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "Register a new meter",
			description = "Admin only. Registers a meter for an ACTIVE customer. Sends installation notification.",
			security = @SecurityRequirement(name = "bearerAuth"),
			responses = {
					@ApiResponse(responseCode = "201", description = "Meter registered"),
					@ApiResponse(responseCode = "400", description = "Duplicate meter number, inactive customer, or validation error"),
					@ApiResponse(responseCode = "404", description = "Customer not found")
			})
	public MeterResponse create(@Valid @RequestBody CreateMeterRequest request) {
		return meterService.create(request);
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "List all meters",
			description = "Returns all registered meters. Accessible by ADMIN, OPERATOR, and FINANCE.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<MeterResponse> findAll() {
		return meterService.findAll();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "Get meter by ID",
			security = @SecurityRequirement(name = "bearerAuth"))
	public MeterResponse findById(@PathVariable Long id) {
		return meterService.findById(id);
	}

	@GetMapping("/customer/{customerId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "List meters by customer",
			description = "Returns all meters assigned to a specific customer.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<MeterResponse> findByCustomer(@PathVariable Long customerId) {
		return meterService.findByCustomer(customerId);
	}

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "Update meter status",
			description = "Admin only. Activates or deactivates a meter. Sends notification email to customer.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public MeterResponse updateStatus(
			@PathVariable Long id,
			@Valid @RequestBody UpdateMeterStatusRequest request) {
		return meterService.updateStatus(id, request);
	}
}
