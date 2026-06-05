package com.utility.billing.tariff;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.meter.MeterType;
import com.utility.billing.tariff.dto.CreateTariffVersionRequest;
import com.utility.billing.tariff.dto.TariffVersionResponse;
import com.utility.billing.user.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API for tariff configuration.
 * All endpoints are restricted to ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/tariffs")
@Tag(name = "Tariff Management", description = "Configure consumption tariffs, service charges, taxes, and penalties")
@SecurityRequirement(name = "bearerAuth")
public class TariffController {

	private final TariffService tariffService;

	public TariffController(TariffService tariffService) {
		this.tariffService = tariffService;
	}

	/**
	 * Creates a new tariff version.
	 * The currently active version for the same meter type is automatically archived.
	 */
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(
			summary = "Create new tariff version (ADMIN only)",
			description = "Accepts FLAT or TIERED pricing. Automatically archives the previous active tariff.")
	public ResponseEntity<TariffVersionResponse> create(
			@Valid @RequestBody CreateTariffVersionRequest request,
			@AuthenticationPrincipal User admin) {
		TariffVersionResponse response = tariffService.create(request, admin);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/** Returns all tariff versions across all meter types. */
	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'OPERATOR')")
	@Operation(summary = "List all tariff versions")
	public ResponseEntity<List<TariffVersionResponse>> findAll() {
		return ResponseEntity.ok(tariffService.findAll());
	}

	/** Returns a tariff version by its ID. */
	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'OPERATOR')")
	@Operation(summary = "Get tariff version by ID")
	public ResponseEntity<TariffVersionResponse> findById(@PathVariable Long id) {
		return ResponseEntity.ok(tariffService.findById(id));
	}

	/** Returns all tariff versions for a specific meter type (WATER or ELECTRICITY). */
	@GetMapping("/by-type")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'OPERATOR')")
	@Operation(summary = "List tariff versions for a meter type", description = "Pass ?meterType=WATER or ?meterType=ELECTRICITY")
	public ResponseEntity<List<TariffVersionResponse>> findByMeterType(
			@RequestParam MeterType meterType) {
		return ResponseEntity.ok(tariffService.findByMeterType(meterType));
	}

	/** Returns the currently ACTIVE tariff for a specific meter type. */
	@GetMapping("/active")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'OPERATOR')")
	@Operation(summary = "Get the active tariff for a meter type", description = "Pass ?meterType=WATER or ?meterType=ELECTRICITY")
	public ResponseEntity<TariffVersionResponse> findActive(
			@RequestParam MeterType meterType) {
		return ResponseEntity.ok(tariffService.findActive(meterType));
	}
}
