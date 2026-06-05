package com.utility.billing.payment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.bill.Bill;
import com.utility.billing.bill.BillService;
import com.utility.billing.bill.BillStatus;
import com.utility.billing.common.exception.BadRequestException;
import com.utility.billing.common.exception.ResourceNotFoundException;
import com.utility.billing.notification.NotificationService;
import com.utility.billing.payment.dto.PaymentResponse;
import com.utility.billing.payment.dto.RecordPaymentRequest;
import com.utility.billing.user.User;

/**
 * Handles payment recording with partial and full payment support.
 * Business rules:
 * - Payment amount must be > 0.
 * - Payment amount must not exceed the outstanding balance (overpayment blocked).
 * - Outstanding balance is reduced on each payment.
 * - Bill status moves: PENDING/OVERDUE → PARTIAL → PAID.
 * - When a bill is fully paid, the customer receives a PAYMENT_COMPLETED notification.
 */
@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final BillService billService;
	private final NotificationService notificationService;

	public PaymentService(
			PaymentRepository paymentRepository,
			BillService billService,
			NotificationService notificationService) {
		this.paymentRepository = paymentRepository;
		this.billService = billService;
		this.notificationService = notificationService;
	}

	/**
	 * Records a payment against a bill and returns the updated payment details.
	 * If the payment clears the full outstanding balance, the bill is marked PAID.
	 */
	@Transactional
	public PaymentResponse record(RecordPaymentRequest req, User operator) {

		Bill bill = billService.getBillOrThrow(req.billId());

		if (bill.getStatus() == BillStatus.PAID) {
			throw new BadRequestException(
					"Bill " + bill.getBillReference() + " is already fully PAID. No further payments accepted.");
		}

		if (req.amountPaid().compareTo(bill.getOutstandingBalance()) > 0) {
			throw new BadRequestException(String.format(
					"Payment amount (%.2f RWF) exceeds the outstanding balance (%.2f RWF) for bill %s.",
					req.amountPaid(), bill.getOutstandingBalance(), bill.getBillReference()));
		}

		bill.applyPayment(req.amountPaid());
		billService.save(bill);

		Payment payment = new Payment(bill, req.amountPaid(), req.paymentMethod(), req.paymentDate(), operator);
		Payment saved = paymentRepository.save(payment);

		if (bill.getStatus() == BillStatus.PAID) {
			sendFullPaymentNotification(bill);
		}

		return PaymentResponse.from(saved);
	}

	/** Returns all recorded payments, newest first. */
	@Transactional(readOnly = true)
	public List<PaymentResponse> findAll() {
		return paymentRepository.findAll()
				.stream()
				.sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
				.map(PaymentResponse::from)
				.toList();
	}

	/** Returns a single payment by ID. */
	@Transactional(readOnly = true)
	public PaymentResponse findById(Long id) {
		return PaymentResponse.from(getPaymentOrThrow(id));
	}

	/** Returns all payments for a specific bill. */
	@Transactional(readOnly = true)
	public List<PaymentResponse> findByBill(Long billId) {
		return paymentRepository.findByBillIdOrderByCreatedAtDesc(billId)
				.stream().map(PaymentResponse::from).toList();
	}

	// ─── Private helpers ────────────────────────────────────────────────────────

	/**
	 * Emails the customer when a bill is fully settled.
	 * The in-app PAYMENT_COMPLETED notification record is created by the
	 * {@code trg_before_bill_payment_update} database trigger, so this method
	 * only delivers the email to avoid a duplicate record.
	 */
	private void sendFullPaymentNotification(Bill bill) {
		String subject = String.format("Payment Confirmed – Bill %s", bill.getBillReference());
		String message = String.format(
				"Dear %s, your %02d/%d utility bill of %s FRW has been successfully processed. "
						+ "Thank you for your payment. Your account balance is now zero.",
				bill.getCustomer().getFullNames(),
				bill.getBillingMonth(),
				bill.getBillingYear(),
				bill.getTotalAmount());
		notificationService.sendEmailOnly(
				bill.getCustomer().getEmail(),
				bill.getCustomer().getFullNames(),
				subject,
				message);
	}

	private Payment getPaymentOrThrow(Long id) {
		return paymentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
	}
}
