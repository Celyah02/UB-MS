package com.utility.billing.meter;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.common.exception.BadRequestException;
import com.utility.billing.common.exception.ResourceNotFoundException;
import com.utility.billing.customer.Customer;
import com.utility.billing.customer.CustomerService;
import com.utility.billing.meter.dto.CreateMeterRequest;
import com.utility.billing.meter.dto.MeterResponse;
import com.utility.billing.meter.dto.UpdateMeterStatusRequest;
import com.utility.billing.notification.NotificationService;
import com.utility.billing.notification.NotificationType;

/**
 * Business logic for meter management.
 * Enforces: unique meter numbers, active customer checks before meter creation,
 * and prevents readings on inactive meters.
 */
@Service
public class MeterService {

	private final MeterRepository meterRepository;
	private final CustomerService customerService;
	private final NotificationService notificationService;

	public MeterService(
			MeterRepository meterRepository,
			CustomerService customerService,
			NotificationService notificationService) {
		this.meterRepository = meterRepository;
		this.customerService = customerService;
		this.notificationService = notificationService;
	}

	/** Registers a new meter for a customer. Customer must be ACTIVE. */
	@Transactional
	public MeterResponse create(CreateMeterRequest request) {
		Customer customer = customerService.getCustomerOrThrow(request.customerId());
		customerService.assertCustomerIsActive(customer);

		if (meterRepository.existsByMeterNumber(request.meterNumber())) {
			throw new BadRequestException("Meter number '" + request.meterNumber() + "' is already registered");
		}

		Meter meter = new Meter(
				customer,
				request.meterNumber(),
				request.meterType(),
				request.installationDate(),
				MeterStatus.ACTIVE);

		Meter saved = meterRepository.save(meter);

		notificationService.createAndSendEmail(
				null,
				customer.getEmail(),
				customer.getFullNames(),
				"New Meter Installed",
				"Dear " + customer.getFullNames() + ", a new " + saved.getMeterType().name().toLowerCase()
						+ " meter (No. " + saved.getMeterNumber() + ") has been installed on your account"
						+ " on " + saved.getInstallationDate() + ".",
				NotificationType.METER_INSTALLED);

		return MeterResponse.from(saved);
	}

	/** Returns all meters in the system. */
	@Transactional(readOnly = true)
	public List<MeterResponse> findAll() {
		return meterRepository.findAll()
				.stream()
				.map(MeterResponse::from)
				.toList();
	}

	/** Returns a single meter by ID. */
	@Transactional(readOnly = true)
	public MeterResponse findById(Long id) {
		return MeterResponse.from(getMeterOrThrow(id));
	}

	/** Returns all meters for a specific customer. */
	@Transactional(readOnly = true)
	public List<MeterResponse> findByCustomer(Long customerId) {
		customerService.getCustomerOrThrow(customerId);
		return meterRepository.findByCustomerId(customerId)
				.stream()
				.map(MeterResponse::from)
				.toList();
	}

	/** Activates or deactivates a meter. */
	@Transactional
	public MeterResponse updateStatus(Long id, UpdateMeterStatusRequest request) {
		Meter meter = getMeterOrThrow(id);
		meter.setStatus(request.status());
		Meter saved = meterRepository.save(meter);

		String statusMsg = request.status() == MeterStatus.ACTIVE ? "activated" : "deactivated";
		notificationService.createAndSendEmail(
				null,
				saved.getCustomer().getEmail(),
				saved.getCustomer().getFullNames(),
				"Meter Status Updated",
				"Dear " + saved.getCustomer().getFullNames() + ", your " + saved.getMeterType().name().toLowerCase()
						+ " meter (No. " + saved.getMeterNumber() + ") has been " + statusMsg + ".",
				NotificationType.METER_STATUS_CHANGED);

		return MeterResponse.from(saved);
	}

	/** Retrieves meter entity or throws 404. Used internally by reading/billing services. */
	public Meter getMeterOrThrow(Long id) {
		return meterRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Meter not found with ID: " + id));
	}

	/** Validates meter is ACTIVE before allowing a reading. */
	public void assertMeterIsActive(Meter meter) {
		if (meter.getStatus() == MeterStatus.INACTIVE) {
			throw new BadRequestException("Meter " + meter.getMeterNumber() + " is inactive and cannot be read");
		}
	}
}
