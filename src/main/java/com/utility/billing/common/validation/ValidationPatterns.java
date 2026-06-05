package com.utility.billing.common.validation;

/**
 * Centralized regex patterns used across DTO validation annotations.
 * Keeps phone, national ID, and other field rules consistent project-wide.
 */
public final class ValidationPatterns {

	private ValidationPatterns() {
	}

	/** Rwanda mobile numbers: 07xxxxxxxx or +2507xxxxxxxx */
	public static final String RWANDA_PHONE = "^(\\+250|250|0)?7[0-9]{8}$";

	/** Rwanda National ID: 16-digit numeric identifier */
	public static final String RWANDA_NATIONAL_ID = "^[0-9]{16}$";

	/** Strong password: min 8 chars with upper, lower, digit, and special character */
	public static final String STRONG_PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$";

	/** 6-digit OTP code */
	public static final String OTP_CODE = "^\\d{6}$";

	/** Unique meter number: alphanumeric with optional dashes, 6-20 chars */
	public static final String METER_NUMBER = "^[A-Za-z0-9-]{6,20}$";

	/** ISO date format yyyy-MM-dd */
	public static final String ISO_DATE = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$";
}
