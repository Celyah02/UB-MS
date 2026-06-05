package com.utility.billing.reading;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.common.exception.BadRequestException;
import com.utility.billing.common.exception.ResourceNotFoundException;
import com.utility.billing.meter.Meter;
import com.utility.billing.meter.MeterService;
import com.utility.billing.notification.NotificationService;
import com.utility.billing.notification.NotificationType;
import com.utility.billing.reading.dto.CreateMeterReadingRequest;
import com.utility.billing.reading.dto.MeterReadingResponse;
import com.utility.billing.user.User;

/**
 * Business logic for capturing and managing meter readings.
 *
 * Enforces the following rules:
 *   1. Meter must be ACTIVE
 *   2. Current reading must be strictly greater than previous reading
 *   3. Only one reading is allowed per meter per billing month/year
 */
@Service
public class MeterReadingService {

	private final MeterReadingRepository meterReadingRepository;
	private final MeterService meterService;
	private final NotificationService notificationService;

	public MeterReadingService(
			MeterReadingRepository meterReadingRepository,
			MeterService meterService,
			NotificationService notificationService) {
		this.meterReadingRepository = meterReadingRepository;
		this.meterService = meterService;
		this.notificationService = notificationService;
	}

	/**
	 * Captures a new meter reading.
	 * The operator (authenticated user) is recorded as the capturer.
	 */
	@Transactional
	public MeterReadingResponse capture(
			CreateMeterReadingRequest request,
			@AuthenticationPrincipal User operator) {

		Meter meter = meterService.getMeterOrThrow(request.meterId());

		// Rule 1: Meter must be active
		meterService.assertMeterIsActive(meter);

		// Continuity: when a prior reading exists, the true previous value is its
		// current reading. Use that as the authoritative previous so consumption
		// cannot be inflated by an arbitrary client-supplied previousReading.
		BigDecimal effectivePrevious = meterReadingRepository
				.findTopByMeterIdOrderByReadingDateDesc(meter.getId())
				.map(MeterReading::getCurrentReading)
				.orElse(request.previousReading());

		// Rule 2: Current reading must exceed previous reading
		if (request.currentReading().compareTo(effectivePrevious) <= 0) {
			throw new BadRequestException(
					"Current reading (" + request.currentReading() + ") must be greater than "
							+ "previous reading (" + effectivePrevious + ")");
		}

		int billingMonth = request.readingDate().getMonthValue();
		int billingYear = request.readingDate().getYear();

		// Rule 3: Only one reading per meter per month/year
		if (meterReadingRepository.existsByMeterIdAndBillingMonthAndBillingYear(
				meter.getId(), billingMonth, billingYear)) {
			throw new BadRequestException(
					"A reading for meter " + meter.getMeterNumber()
							+ " already exists for " + billingMonth + "/" + billingYear);
		}

		MeterReading reading = new MeterReading(
				meter,
				effectivePrevious,
				request.currentReading(),
				request.readingDate(),
				operator);

		MeterReading saved = meterReadingRepository.save(reading);

		// Notify the customer about the captured reading
		notificationService.createAndSendEmail(
				null,
				meter.getCustomer().getEmail(),
				meter.getCustomer().getFullNames(),
				"Meter Reading Captured - " + billingMonth + "/" + billingYear,
				"Dear " + meter.getCustomer().getFullNames()
						+ ", your " + meter.getMeterType().name().toLowerCase()
						+ " meter (No. " + meter.getMeterNumber() + ") reading has been captured for "
						+ billingMonth + "/" + billingYear + "."
						+ " Units consumed: " + saved.getUnitsConsumed() + ".",
				NotificationType.METER_READING_CAPTURED);

		return MeterReadingResponse.from(saved);
	}

	/** Returns all readings, newest first. */
	@Transactional(readOnly = true)
	public List<MeterReadingResponse> findAll() {
		return meterReadingRepository.findAll()
				.stream()
				.map(MeterReadingResponse::from)
				.toList();
	}

	/** Returns a single reading by ID. */
	@Transactional(readOnly = true)
	public MeterReadingResponse findById(Long id) {
		return MeterReadingResponse.from(getReadingOrThrow(id));
	}

	/** Returns all readings for a specific meter, newest first. */
	@Transactional(readOnly = true)
	public List<MeterReadingResponse> findByMeter(Long meterId) {
		meterService.getMeterOrThrow(meterId);
		return meterReadingRepository.findByMeterIdOrderByReadingDateDesc(meterId)
				.stream()
				.map(MeterReadingResponse::from)
				.toList();
	}

	/** Returns all readings captured in a given billing month and year. */
	@Transactional(readOnly = true)
	public List<MeterReadingResponse> findByMonthYear(int month, int year) {
		if (month < 1 || month > 12) {
			throw new BadRequestException("Month must be between 1 and 12");
		}
		return meterReadingRepository.findByBillingMonthAndBillingYear(month, year)
				.stream()
				.map(MeterReadingResponse::from)
				.toList();
	}

	/** Retrieves entity or throws 404. Used by billing service. */
	public MeterReading getReadingOrThrow(Long id) {
		return meterReadingRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Meter reading not found with ID: " + id));
	}
}
