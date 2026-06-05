package com.utility.billing.bill;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.bill.dto.BillResponse;
import com.utility.billing.bill.dto.GenerateBillRequest;
import com.utility.billing.common.exception.BadRequestException;
import com.utility.billing.common.exception.ResourceNotFoundException;
import com.utility.billing.customer.CustomerStatus;
import com.utility.billing.notification.NotificationService;
import com.utility.billing.reading.MeterReading;
import com.utility.billing.reading.MeterReadingRepository;
import com.utility.billing.tariff.PricingModel;
import com.utility.billing.tariff.TariffStatus;
import com.utility.billing.tariff.TariffTier;
import com.utility.billing.tariff.TariffVersion;
import com.utility.billing.tariff.TariffVersionRepository;
import com.utility.billing.user.User;

/**
 * Handles bill generation from meter readings using the active tariff.
 * Bill amount = consumption charge + service charges + tax.
 * Inactive customers cannot be billed.
 * Each meter reading can only generate one bill.
 */
@Service
public class BillService {

	private final BillRepository billRepository;
	private final MeterReadingRepository meterReadingRepository;
	private final TariffVersionRepository tariffVersionRepository;
	private final NotificationService notificationService;

	public BillService(
			BillRepository billRepository,
			MeterReadingRepository meterReadingRepository,
			TariffVersionRepository tariffVersionRepository,
			NotificationService notificationService) {
		this.billRepository = billRepository;
		this.meterReadingRepository = meterReadingRepository;
		this.tariffVersionRepository = tariffVersionRepository;
		this.notificationService = notificationService;
	}

	/**
	 * Generates a bill from a meter reading using the active tariff.
	 * Business rules enforced:
	 * - Reading must exist.
	 * - Reading must not already have a bill.
	 * - Customer must be ACTIVE.
	 * - An active tariff must exist for the meter type.
	 */
	@Transactional
	public BillResponse generate(GenerateBillRequest req, User admin) {

		MeterReading reading = meterReadingRepository.findById(req.meterReadingId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Meter reading not found with id: " + req.meterReadingId()));

		if (billRepository.existsByMeterReadingId(reading.getId())) {
			throw new BadRequestException(
					"A bill has already been generated for meter reading id: " + reading.getId());
		}

		if (reading.getMeter().getCustomer().getStatus() != CustomerStatus.ACTIVE) {
			throw new BadRequestException(
					"Cannot generate a bill for an INACTIVE customer: "
							+ reading.getMeter().getCustomer().getFullNames());
		}

		TariffVersion tariff = tariffVersionRepository
				.findFirstByMeterTypeAndStatusOrderByVersionNumberDesc(reading.getMeter().getMeterType(), TariffStatus.ACTIVE)
				.orElseThrow(() -> new BadRequestException(
						"No active tariff found for meter type: " + reading.getMeter().getMeterType()
								+ ". Please configure a tariff first."));

		BigDecimal consumptionCharge = calculateConsumptionCharge(reading.getUnitsConsumed(), tariff);

		BigDecimal serviceChargesTotal = tariff.getServiceCharges().stream()
				.map(c -> c.getAmount())
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal taxBase = consumptionCharge.add(serviceChargesTotal);
		BigDecimal taxTotal = tariff.getTaxConfigs().stream()
				.map(t -> taxBase.multiply(t.getTaxRatePercent()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		LocalDate dueDate = LocalDate.now().plusDays(30);

		Bill bill = new Bill(
				reading.getMeter().getCustomer(),
				reading.getMeter(),
				reading,
				tariff,
				reading.getBillingMonth(),
				reading.getBillingYear(),
				consumptionCharge,
				serviceChargesTotal,
				taxTotal,
				dueDate,
				admin);

		Bill saved = billRepository.save(bill);

		saved.setBillReference(String.format("BILL-%d%02d-%06d",
				saved.getBillingYear(), saved.getBillingMonth(), saved.getId()));
		saved = billRepository.save(saved);

		sendBillGeneratedNotification(saved);

		return BillResponse.from(saved);
	}

	/** Returns all bills, newest first. */
	@Transactional(readOnly = true)
	public List<BillResponse> findAll() {
		return billRepository.findAll()
				.stream()
				.sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
				.map(BillResponse::from)
				.toList();
	}

	/** Returns a single bill by ID. */
	@Transactional(readOnly = true)
	public BillResponse findById(Long id) {
		return BillResponse.from(getBillOrThrow(id));
	}

	/** Returns all bills for a specific customer. */
	@Transactional(readOnly = true)
	public List<BillResponse> findByCustomer(Long customerId) {
		return billRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
				.stream().map(BillResponse::from).toList();
	}

	/** Returns all bills in a specific status (e.g. OVERDUE). */
	@Transactional(readOnly = true)
	public List<BillResponse> findByStatus(BillStatus status) {
		return billRepository.findByStatus(status)
				.stream().map(BillResponse::from).toList();
	}

	// ─── Public helpers (used by PaymentService) ───────────────────────────────

	@Transactional(readOnly = true)
	public Bill getBillOrThrow(Long id) {
		return billRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
	}

	public Bill save(Bill bill) {
		return billRepository.save(bill);
	}

	// ─── Private helpers ────────────────────────────────────────────────────────

	/**
	 * Calculates the consumption charge based on the pricing model.
	 * FLAT: units × flatRatePerUnit.
	 * TIERED: accumulate charge tier by tier.
	 */
	private BigDecimal calculateConsumptionCharge(BigDecimal units, TariffVersion tariff) {
		if (tariff.getPricingModel() == PricingModel.FLAT) {
			return units.multiply(tariff.getFlatRatePerUnit()).setScale(2, RoundingMode.HALF_UP);
		}
		return calculateTieredCharge(units, tariff);
	}

	private BigDecimal calculateTieredCharge(BigDecimal units, TariffVersion tariff) {
		BigDecimal total = BigDecimal.ZERO;
		BigDecimal remaining = units;

		List<TariffTier> tiers = tariff.getTiers().stream()
				.sorted((a, b) -> a.getMinUnits().compareTo(b.getMinUnits()))
				.toList();

		for (TariffTier tier : tiers) {
			if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;

			BigDecimal tierMax = tier.getMaxUnits();
			BigDecimal tierMin = tier.getMinUnits();

			BigDecimal bandWidth = (tierMax == null)
					? remaining
					: tierMax.subtract(tierMin).min(remaining);

			BigDecimal unitsInBand = bandWidth.min(remaining);
			total = total.add(unitsInBand.multiply(tier.getRatePerUnit()));
			remaining = remaining.subtract(unitsInBand);
		}

		return total.setScale(2, RoundingMode.HALF_UP);
	}

	/**
	 * Emails the customer that a new bill has been generated.
	 * The in-app BILL_GENERATED notification record is created by the
	 * {@code trg_after_bill_insert} database trigger, so this method only
	 * delivers the email to avoid a duplicate record.
	 */
	private void sendBillGeneratedNotification(Bill bill) {
		String subject = String.format("Utility Bill Generated – %s %d/%d",
				bill.getMeter().getMeterType(),
				bill.getBillingMonth(),
				bill.getBillingYear());
		String message = String.format(
				"Dear %s, your %02d/%d utility bill (%s) of %s FRW has been generated. "
						+ "Outstanding balance: %s FRW. Due date: %s.",
				bill.getCustomer().getFullNames(),
				bill.getBillingMonth(),
				bill.getBillingYear(),
				bill.getBillReference(),
				bill.getTotalAmount(),
				bill.getOutstandingBalance(),
				bill.getDueDate());
		notificationService.sendEmailOnly(
				bill.getCustomer().getEmail(),
				bill.getCustomer().getFullNames(),
				subject,
				message);
	}
}
