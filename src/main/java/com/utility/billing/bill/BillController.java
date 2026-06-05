package com.utility.billing.bill;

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

import com.utility.billing.bill.dto.BillResponse;
import com.utility.billing.bill.dto.GenerateBillRequest;
import com.utility.billing.user.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API for bill management.
 * ADMIN and FINANCE can generate and view all bills.
 * CUSTOMER can view their own bills (by customer ID).
 */
@RestController
@RequestMapping("/api/bills")
@Tag(name = "Bill Management", description = "Generate and view utility bills")
@SecurityRequirement(name = "bearerAuth")
public class BillController {

	private final BillService billService;

	public BillController(BillService billService) {
		this.billService = billService;
	}

	/**
	 * Generates a bill from a meter reading using the active tariff.
	 * The system automatically calculates consumption charges, service fees, and taxes.
	 */
	@PostMapping("/generate")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(
			summary = "Generate a bill from a meter reading (ADMIN, FINANCE)",
			description = "Uses the active tariff for the meter type. One bill per reading only.")
	public ResponseEntity<BillResponse> generate(
			@Valid @RequestBody GenerateBillRequest request,
			@AuthenticationPrincipal User admin) {
		return ResponseEntity.status(HttpStatus.CREATED).body(billService.generate(request, admin));
	}

	/** Returns all bills in the system. */
	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "List all bills (ADMIN, FINANCE)")
	public ResponseEntity<List<BillResponse>> findAll() {
		return ResponseEntity.ok(billService.findAll());
	}

	/** Returns a specific bill by ID. */
	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'CUSTOMER')")
	@Operation(summary = "Get bill by ID")
	public ResponseEntity<BillResponse> findById(@PathVariable Long id) {
		return ResponseEntity.ok(billService.findById(id));
	}

	/** Returns all bills for a specific customer. */
	@GetMapping("/customer/{customerId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'CUSTOMER')")
	@Operation(summary = "Get bills for a customer")
	public ResponseEntity<List<BillResponse>> findByCustomer(@PathVariable Long customerId) {
		return ResponseEntity.ok(billService.findByCustomer(customerId));
	}

	/** Returns bills filtered by status (PENDING, PARTIAL, PAID, OVERDUE). */
	@GetMapping("/status")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "Filter bills by status", description = "Pass ?status=PENDING, PARTIAL, PAID, or OVERDUE")
	public ResponseEntity<List<BillResponse>> findByStatus(@RequestParam BillStatus status) {
		return ResponseEntity.ok(billService.findByStatus(status));
	}
}
