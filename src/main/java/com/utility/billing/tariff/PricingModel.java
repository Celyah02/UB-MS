package com.utility.billing.tariff;

/**
 * Determines how consumption charges are calculated in a tariff version.
 * FLAT: single rate per unit regardless of quantity consumed.
 * TIERED: different rates apply to different consumption bands.
 */
public enum PricingModel {
	FLAT,
	TIERED
}
