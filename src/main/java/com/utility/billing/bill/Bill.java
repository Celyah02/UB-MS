package com.utility.billing.bill;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.utility.billing.customer.Customer;
import com.utility.billing.meter.Meter;
import com.utility.billing.reading.MeterReading;
import com.utility.billing.tariff.TariffVersion;
import com.utility.billing.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Represents a generated monthly utility bill for a meter reading.
 * Each meter reading can only produce one bill (unique constraint).
 * Amount breakdown: consumptionCharge + serviceChargesTotal + taxTotal = totalAmount.
 * Payments reduce outstandingBalance; when it reaches zero the bill is marked PAID.
 */
@Entity
@Table(
		name = "bills",
		uniqueConstraints = @UniqueConstraint(
				name = "uq_bill_reading",
				columnNames = "meter_reading_id"))
public class Bill {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Human-readable reference used on payment receipts, e.g. BILL-202606-000001. */
	@Column(unique = true)
	private String billReference;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "meter_id", nullable = false)
	private Meter meter;

	/** The reading this bill was derived from. One reading → one bill. */
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "meter_reading_id", nullable = false)
	private MeterReading meterReading;

	/** The tariff version that was active at the time of bill generation. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tariff_version_id", nullable = false)
	private TariffVersion tariffVersion;

	@Column(nullable = false)
	private int billingMonth;

	@Column(nullable = false)
	private int billingYear;

	/** Units consumed × tariff rate. */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal consumptionCharge;

	/** Sum of all fixed service charges in the tariff version. */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal serviceChargesTotal;

	/** Tax applied as percentage on (consumptionCharge + serviceChargesTotal). */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal taxTotal;

	/** consumptionCharge + serviceChargesTotal + taxTotal. */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal totalAmount;

	/** Cumulative payments received so far. */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal amountPaid;

	/** totalAmount − amountPaid. Reaches zero when fully paid. */
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal outstandingBalance;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private BillStatus status;

	/** Payment due date, typically 30 days after bill generation. */
	@Column(nullable = false)
	private LocalDate dueDate;

	/** The admin or system user who triggered bill generation. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "generated_by", nullable = false)
	private User generatedBy;

	@Column(nullable = false)
	private Instant createdAt;

	protected Bill() {
	}

	public Bill(
			Customer customer,
			Meter meter,
			MeterReading meterReading,
			TariffVersion tariffVersion,
			int billingMonth,
			int billingYear,
			BigDecimal consumptionCharge,
			BigDecimal serviceChargesTotal,
			BigDecimal taxTotal,
			LocalDate dueDate,
			User generatedBy) {
		this.customer = customer;
		this.meter = meter;
		this.meterReading = meterReading;
		this.tariffVersion = tariffVersion;
		this.billingMonth = billingMonth;
		this.billingYear = billingYear;
		this.consumptionCharge = consumptionCharge;
		this.serviceChargesTotal = serviceChargesTotal;
		this.taxTotal = taxTotal;
		this.totalAmount = consumptionCharge.add(serviceChargesTotal).add(taxTotal);
		this.amountPaid = BigDecimal.ZERO;
		this.outstandingBalance = this.totalAmount;
		this.status = BillStatus.PENDING;
		this.dueDate = dueDate;
		this.generatedBy = generatedBy;
	}

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}

	/** Applies a payment amount, updates balance, and adjusts status. */
	public void applyPayment(BigDecimal payment) {
		this.amountPaid = this.amountPaid.add(payment);
		this.outstandingBalance = this.totalAmount.subtract(this.amountPaid);
		if (this.outstandingBalance.compareTo(BigDecimal.ZERO) <= 0) {
			this.outstandingBalance = BigDecimal.ZERO;
			this.status = BillStatus.PAID;
		} else {
			this.status = BillStatus.PARTIAL;
		}
	}

	/** Marks this bill as OVERDUE when due date has passed and balance remains. */
	public void markOverdueIfApplicable() {
		if (this.status != BillStatus.PAID && LocalDate.now().isAfter(this.dueDate)) {
			this.status = BillStatus.OVERDUE;
		}
	}

	public void setBillReference(String billReference) { this.billReference = billReference; }

	public Long getId() { return id; }
	public String getBillReference() { return billReference; }
	public Customer getCustomer() { return customer; }
	public Meter getMeter() { return meter; }
	public MeterReading getMeterReading() { return meterReading; }
	public TariffVersion getTariffVersion() { return tariffVersion; }
	public int getBillingMonth() { return billingMonth; }
	public int getBillingYear() { return billingYear; }
	public BigDecimal getConsumptionCharge() { return consumptionCharge; }
	public BigDecimal getServiceChargesTotal() { return serviceChargesTotal; }
	public BigDecimal getTaxTotal() { return taxTotal; }
	public BigDecimal getTotalAmount() { return totalAmount; }
	public BigDecimal getAmountPaid() { return amountPaid; }
	public BigDecimal getOutstandingBalance() { return outstandingBalance; }
	public BillStatus getStatus() { return status; }
	public LocalDate getDueDate() { return dueDate; }
	public User getGeneratedBy() { return generatedBy; }
	public Instant getCreatedAt() { return createdAt; }
}
