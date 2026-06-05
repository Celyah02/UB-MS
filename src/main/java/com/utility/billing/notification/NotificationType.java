package com.utility.billing.notification;

/**
 * Types of system notifications. Each type is stored in the database
 * and also sent by email where applicable.
 */
public enum NotificationType {
	ACCOUNT_OTP,
	ACCOUNT_ACTIVATED,
	LOGIN_ALERT,
	CUSTOMER_REGISTERED,
	CUSTOMER_STATUS_CHANGED,
	METER_INSTALLED,
	METER_STATUS_CHANGED,
	METER_READING_CAPTURED,
	TARIFF_CONFIGURED,
	BILL_GENERATED,
	PAYMENT_COMPLETED
}
