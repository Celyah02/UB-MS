package com.utility.billing.bill;

/**
 * Lifecycle status of a generated utility bill.
 * PENDING   – bill generated, no payment made yet.
 * PARTIAL   – some payment received, balance still outstanding.
 * PAID      – full amount settled; no further payments needed.
 * OVERDUE   – past due date with an outstanding balance.
 */
public enum BillStatus {
	PENDING,
	PARTIAL,
	PAID,
	OVERDUE
}
