package com.utility.billing.reading;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.reading.dto.CreateMeterReadingRequest;
import com.utility.billing.reading.dto.MeterReadingResponse;
import com.utility.billing.user.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST endpoints for capturing and viewing meter readings.
 * Operators capture readings; Admin and Finance can also view them.
 */
@RestController
@RequestMapping("/api/readings")
@Tag(name = "Meter Readings", description = "Capture and retrieve meter readings")
public class MeterReadingController {

	private final MeterReadingService meterReadingService;

	public MeterReadingController(MeterReadingService meterReadingService) {
		this.meterReadingService = meterReadingService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
	@Operation(
			summary = "Capture a meter reading",
			description = "OPERATOR or ADMIN. Records a monthly reading for an active meter. "
					+ "Current reading must exceed previous reading. Only one reading per meter per month/year.",
			security = @SecurityRequirement(name = "bearerAuth"),
			responses = {
					@ApiResponse(responseCode = "201", description = "Reading captured successfully"),
					@ApiResponse(responseCode = "400", description = "Business rule violation or validation error"),
					@ApiResponse(responseCode = "404", description = "Meter not found")
			})
	public MeterReadingResponse capture(
			@Valid @RequestBody CreateMeterReadingRequest request,
			@AuthenticationPrincipal User operator) {
		return meterReadingService.capture(request, operator);
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "List all readings",
			description = "Returns all captured readings.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<MeterReadingResponse> findAll() {
		return meterReadingService.findAll();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "Get reading by ID",
			security = @SecurityRequirement(name = "bearerAuth"))
	public MeterReadingResponse findById(@PathVariable Long id) {
		return meterReadingService.findById(id);
	}

	@GetMapping("/meter/{meterId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "List readings by meter",
			description = "Returns all readings for a specific meter, newest first.",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<MeterReadingResponse> findByMeter(@PathVariable Long meterId) {
		return meterReadingService.findByMeter(meterId);
	}

	@GetMapping("/month")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(
			summary = "List readings by billing month/year",
			description = "Returns all readings captured for a given month and year. "
					+ "E.g. ?month=6&year=2026",
			security = @SecurityRequirement(name = "bearerAuth"))
	public List<MeterReadingResponse> findByMonthYear(
			@RequestParam int month,
			@RequestParam int year) {
		return meterReadingService.findByMonthYear(month, year);
	}
}
