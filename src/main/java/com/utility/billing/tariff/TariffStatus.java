package com.utility.billing.tariff;

/**
 * Lifecycle state of a tariff version.
 * Only one ACTIVE version may exist per meter type at a time.
 * ARCHIVED versions are kept for historical billing reference.
 */
public enum TariffStatus {
	ACTIVE,
	ARCHIVED
}
