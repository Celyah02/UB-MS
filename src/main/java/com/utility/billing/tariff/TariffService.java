package com.utility.billing.tariff;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.common.exception.BadRequestException;
import com.utility.billing.common.exception.ResourceNotFoundException;
import com.utility.billing.meter.MeterType;
import com.utility.billing.notification.NotificationService;
import com.utility.billing.notification.NotificationType;
import com.utility.billing.tariff.dto.CreateTariffVersionRequest;
import com.utility.billing.tariff.dto.TariffVersionResponse;
import com.utility.billing.user.User;

/**
 * Business logic for tariff management.
 * Handles versioning: activating a new tariff automatically archives the previous one.
 * New tariff versions must be effective today or in the future.
 */
@Service
public class TariffService {

	private final TariffVersionRepository tariffVersionRepository;
	private final NotificationService notificationService;

	public TariffService(TariffVersionRepository tariffVersionRepository,
			NotificationService notificationService) {
		this.tariffVersionRepository = tariffVersionRepository;
		this.notificationService = notificationService;
	}

	/**
	 * Creates a new tariff version for the given meter type.
	 * Business rules:
	 * - effectiveFrom must be today or in the future.
	 * - For FLAT pricing, flatRatePerUnit is required.
	 * - For TIERED pricing, at least one tier is required.
	 * - The currently ACTIVE version for that meter type is automatically ARCHIVED.
	 */
	@Transactional
	public TariffVersionResponse create(CreateTariffVersionRequest req, User admin) {

		validatePricingRules(req);

		int nextVersion = resolveNextVersionNumber(req.meterType());

		TariffVersion version = new TariffVersion(
				req.meterType(),
				nextVersion,
				req.effectiveFrom(),
				req.pricingModel(),
				req.flatRatePerUnit(),
				admin);

		attachSubEntities(version, req);

		archiveCurrentlyActive(req.meterType(), req.effectiveFrom());

		TariffVersion saved = tariffVersionRepository.save(version);

		notifyAdmins(admin, saved);

		return TariffVersionResponse.from(saved);
	}

	/** Returns all tariff versions (across meter types), newest first. */
	@Transactional(readOnly = true)
	public List<TariffVersionResponse> findAll() {
		return tariffVersionRepository.findAll()
				.stream()
				.sorted((a, b) -> Integer.compare(b.getVersionNumber(), a.getVersionNumber()))
				.map(TariffVersionResponse::from)
				.toList();
	}

	/** Returns tariff versions filtered by meter type. */
	@Transactional(readOnly = true)
	public List<TariffVersionResponse> findByMeterType(MeterType meterType) {
		return tariffVersionRepository.findAll()
				.stream()
				.filter(v -> v.getMeterType() == meterType)
				.sorted((a, b) -> Integer.compare(b.getVersionNumber(), a.getVersionNumber()))
				.map(TariffVersionResponse::from)
				.toList();
	}

	/** Returns the currently ACTIVE tariff for a meter type. */
	@Transactional(readOnly = true)
	public TariffVersionResponse findActive(MeterType meterType) {
		return tariffVersionRepository
				.findFirstByMeterTypeAndStatusOrderByVersionNumberDesc(meterType, TariffStatus.ACTIVE)
				.map(TariffVersionResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException(
						"No active tariff found for meter type: " + meterType));
	}

	/** Returns full details of a single tariff version by ID. */
	@Transactional(readOnly = true)
	public TariffVersionResponse findById(Long id) {
		return TariffVersionResponse.from(getOrThrow(id));
	}

	// ─── Private helpers ────────────────────────────────────────────────────────

	/** Archives the currently active tariff version just before a new one is saved. */
	private void archiveCurrentlyActive(MeterType meterType, LocalDate newEffectiveFrom) {
		tariffVersionRepository
				.findFirstByMeterTypeAndStatusOrderByVersionNumberDesc(meterType, TariffStatus.ACTIVE)
				.ifPresent(existing -> {
					existing.archive(newEffectiveFrom.minusDays(1));
					tariffVersionRepository.save(existing);
				});
	}

	/** Calculates the next version number for a meter type. */
	private int resolveNextVersionNumber(MeterType meterType) {
		return tariffVersionRepository
				.findTopByMeterTypeOrderByVersionNumberDesc(meterType)
				.map(v -> v.getVersionNumber() + 1)
				.orElse(1);
	}

	/** Attaches tiers, service charges, taxes, and penalties to the version. */
	private void attachSubEntities(TariffVersion version, CreateTariffVersionRequest req) {
		if (req.tiers() != null) {
			req.tiers().forEach(t -> version.getTiers()
					.add(new TariffTier(version, t.minUnits(), t.maxUnits(), t.ratePerUnit())));
		}
		if (req.serviceCharges() != null) {
			req.serviceCharges().forEach(c -> version.getServiceCharges()
					.add(new ServiceCharge(version, c.chargeName(), c.amount())));
		}
		if (req.taxConfigs() != null) {
			req.taxConfigs().forEach(t -> version.getTaxConfigs()
					.add(new TaxConfig(version, t.taxName(), t.taxRatePercent())));
		}
		if (req.penaltyConfigs() != null) {
			req.penaltyConfigs().forEach(p -> version.getPenaltyConfigs()
					.add(new PenaltyConfig(version, p.penaltyName(), p.penaltyRatePercent(), p.graceDays())));
		}
	}

	/** Validates that the request is consistent with the chosen pricing model. */
	private void validatePricingRules(CreateTariffVersionRequest req) {
		if (req.pricingModel() == PricingModel.FLAT) {
			if (req.flatRatePerUnit() == null || req.flatRatePerUnit().signum() <= 0) {
				throw new BadRequestException("flatRatePerUnit is required and must be greater than zero for FLAT pricing");
			}
		}
		if (req.pricingModel() == PricingModel.TIERED) {
			if (req.tiers() == null || req.tiers().isEmpty()) {
				throw new BadRequestException("At least one tier is required for TIERED pricing");
			}
			validateTierStructure(req);
		}
	}

	/**
	 * Ensures tiered tariffs form a valid, gap-free band structure so the
	 * tier-by-tier billing calculation is always correct:
	 * - the bands start at 0 units,
	 * - each band's maxUnits is greater than its minUnits,
	 * - consecutive bands are contiguous (next.minUnits == previous.maxUnits),
	 * - exactly one unbounded band (maxUnits = null) sits at the top.
	 */
	private void validateTierStructure(CreateTariffVersionRequest req) {
		var sorted = req.tiers().stream()
				.sorted((a, b) -> a.minUnits().compareTo(b.minUnits()))
				.toList();

		long unboundedCount = sorted.stream().filter(t -> t.maxUnits() == null).count();
		if (unboundedCount != 1) {
			throw new BadRequestException(
					"TIERED pricing must have exactly one unbounded tier (maxUnits = null) as the top band");
		}
		if (sorted.get(sorted.size() - 1).maxUnits() != null) {
			throw new BadRequestException("The unbounded tier (maxUnits = null) must be the highest band");
		}
		if (sorted.get(0).minUnits().compareTo(BigDecimal.ZERO) != 0) {
			throw new BadRequestException("The first tier must start at 0 units (minUnits = 0)");
		}

		for (int i = 0; i < sorted.size() - 1; i++) {
			var current = sorted.get(i);
			if (current.maxUnits().compareTo(current.minUnits()) <= 0) {
				throw new BadRequestException("Each tier's maxUnits must be greater than its minUnits");
			}
			if (sorted.get(i + 1).minUnits().compareTo(current.maxUnits()) != 0) {
				throw new BadRequestException(
						"Tiers must be contiguous with no gaps or overlaps: a tier must begin exactly where the previous tier ends");
			}
		}
	}

	/** Sends a TARIFF_CONFIGURED notification to the creating admin. */
	private void notifyAdmins(User admin, TariffVersion saved) {
		String subject = "Tariff Configured – " + saved.getMeterType() + " v" + saved.getVersionNumber();
		String message = String.format(
				"A new %s tariff (version %d) has been configured by %s, effective from %s.",
				saved.getMeterType(),
				saved.getVersionNumber(),
				admin.getFullNames(),
				saved.getEffectiveFrom());
		notificationService.createAndSendEmail(
				admin.getId(),
				admin.getEmail(),
				admin.getFullNames(),
				subject,
				message,
				NotificationType.TARIFF_CONFIGURED);
	}

	private TariffVersion getOrThrow(Long id) {
		return tariffVersionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Tariff version not found with id: " + id));
	}
}
