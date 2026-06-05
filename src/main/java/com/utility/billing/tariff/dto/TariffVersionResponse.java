package com.utility.billing.tariff.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.utility.billing.meter.MeterType;
import com.utility.billing.tariff.PricingModel;
import com.utility.billing.tariff.TariffStatus;
import com.utility.billing.tariff.TariffVersion;

import io.swagger.v3.oas.annotations.media.Schema;

/** Full API response for a tariff version including all sub-configurations. */
@Schema(description = "Tariff version details with tiers, charges, taxes, and penalties")
public record TariffVersionResponse(

		@Schema(example = "1") Long id,
		@Schema(example = "WATER") MeterType meterType,
		@Schema(example = "2") int versionNumber,
		@Schema(example = "2026-07-01") LocalDate effectiveFrom,
		@Schema(example = "2026-12-31") LocalDate effectiveTo,
		@Schema(example = "FLAT") PricingModel pricingModel,
		@Schema(example = "250.00") BigDecimal flatRatePerUnit,
		@Schema(example = "ACTIVE") TariffStatus status,
		@Schema(example = "1") Long createdById,
		@Schema(example = "System Administrator") String createdByName,
		@Schema(example = "2026-06-05T10:00:00Z") Instant createdAt,
		List<TierResponse> tiers,
		List<ChargeResponse> serviceCharges,
		List<TaxResponse> taxConfigs,
		List<PenaltyResponse> penaltyConfigs) {

	public static TariffVersionResponse from(TariffVersion v) {
		return new TariffVersionResponse(
				v.getId(),
				v.getMeterType(),
				v.getVersionNumber(),
				v.getEffectiveFrom(),
				v.getEffectiveTo(),
				v.getPricingModel(),
				v.getFlatRatePerUnit(),
				v.getStatus(),
				v.getCreatedBy().getId(),
				v.getCreatedBy().getFullNames(),
				v.getCreatedAt(),
				v.getTiers().stream().map(TierResponse::from).toList(),
				v.getServiceCharges().stream().map(ChargeResponse::from).toList(),
				v.getTaxConfigs().stream().map(TaxResponse::from).toList(),
				v.getPenaltyConfigs().stream().map(PenaltyResponse::from).toList());
	}

	/** Nested response for a single tariff tier. */
	public record TierResponse(Long id, BigDecimal minUnits, BigDecimal maxUnits, BigDecimal ratePerUnit) {
		public static TierResponse from(com.utility.billing.tariff.TariffTier t) {
			return new TierResponse(t.getId(), t.getMinUnits(), t.getMaxUnits(), t.getRatePerUnit());
		}
	}

	/** Nested response for a fixed service charge. */
	public record ChargeResponse(Long id, String chargeName, BigDecimal amount) {
		public static ChargeResponse from(com.utility.billing.tariff.ServiceCharge c) {
			return new ChargeResponse(c.getId(), c.getChargeName(), c.getAmount());
		}
	}

	/** Nested response for a tax configuration. */
	public record TaxResponse(Long id, String taxName, BigDecimal taxRatePercent) {
		public static TaxResponse from(com.utility.billing.tariff.TaxConfig t) {
			return new TaxResponse(t.getId(), t.getTaxName(), t.getTaxRatePercent());
		}
	}

	/** Nested response for a penalty configuration. */
	public record PenaltyResponse(Long id, String penaltyName, BigDecimal penaltyRatePercent, int graceDays) {
		public static PenaltyResponse from(com.utility.billing.tariff.PenaltyConfig p) {
			return new PenaltyResponse(p.getId(), p.getPenaltyName(), p.getPenaltyRatePercent(), p.getGraceDays());
		}
	}
}
