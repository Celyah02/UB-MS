package com.utility.billing.payment;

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
import org.springframework.web.bind.annotation.RestController;

import com.utility.billing.payment.dto.PaymentResponse;
import com.utility.billing.payment.dto.RecordPaymentRequest;
import com.utility.billing.user.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API for recording and viewing customer payments.
 * FINANCE and ADMIN can record and view payments.
 * CUSTOMER can view payments on their own bills.
 */
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Processing", description = "Record and view customer bill payments")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	/**
	 * Records a payment against a bill.
	 * Supports partial and full payments.
	 * Bill is automatically marked PAID when the outstanding balance reaches zero.
	 */
	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(
			summary = "Record a payment against a bill (ADMIN, FINANCE)",
			description = "Partial payments supported. Bill is auto-marked PAID on full settlement.")
	public ResponseEntity<PaymentResponse> record(
			@Valid @RequestBody RecordPaymentRequest request,
			@AuthenticationPrincipal User operator) {
		return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.record(request, operator));
	}

	/** Returns all recorded payments. */
	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "List all payments (ADMIN, FINANCE)")
	public ResponseEntity<List<PaymentResponse>> findAll() {
		return ResponseEntity.ok(paymentService.findAll());
	}

	/** Returns a specific payment by ID. */
	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'CUSTOMER')")
	@Operation(summary = "Get payment by ID")
	public ResponseEntity<PaymentResponse> findById(@PathVariable Long id) {
		return ResponseEntity.ok(paymentService.findById(id));
	}

	/** Returns all payments for a specific bill. */
	@GetMapping("/bill/{billId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'CUSTOMER')")
	@Operation(summary = "Get payment history for a bill")
	public ResponseEntity<List<PaymentResponse>> findByBill(@PathVariable Long billId) {
		return ResponseEntity.ok(paymentService.findByBill(billId));
	}
}
