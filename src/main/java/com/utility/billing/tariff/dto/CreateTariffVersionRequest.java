package com.utility.billing.tariff.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.utility.billing.meter.MeterType;
import com.utility.billing.tariff.PricingModel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

/**
 * Full request body for creating a new tariff version.
 * Includes the version header plus optional tiers, service charges, taxes, and penalties.
 * When pricingModel = FLAT, flatRatePerUnit is required.
 * When pricingModel = TIERED, at least one tier is required.
 */
@Schema(description = "Request to create a new tariff version")
public record CreateTariffVersionRequest(

		@Schema(example = "WATER")
		@NotNull(message = "Meter type is required (WATER or ELECTRICITY)")
		MeterType meterType,

		@Schema(example = "2026-07-01", description = "Date from which this tariff applies. Must be today or in the future.")
		@NotNull(message = "Effective from date is required")
		@FutureOrPresent(message = "Effective from date must be today or in the future")
		LocalDate effectiveFrom,

		@Schema(example = "FLAT", description = "FLAT = single rate; TIERED = band-based rates")
		@NotNull(message = "Pricing model is required (FLAT or TIERED)")
		PricingModel pricingModel,

		@Schema(example = "250.00", description = "Required when pricingModel = FLAT. Rate per unit in RWF.")
		BigDecimal flatRatePerUnit,

		@Schema(description = "Required when pricingModel = TIERED")
		@Valid
		List<TariffTierRequest> tiers,

		@Schema(description = "Fixed charges added to every bill")
		@Valid
		List<ServiceChargeRequest> serviceCharges,

		@Schema(description = "Percentage taxes applied on consumption")
		@Valid
		List<TaxConfigRequest> taxConfigs,

		@Schema(description = "Late payment penalty rules")
		@Valid
		List<PenaltyConfigRequest> penaltyConfigs) {
}
