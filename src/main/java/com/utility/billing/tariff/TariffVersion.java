package com.utility.billing.tariff;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.utility.billing.meter.MeterType;
import com.utility.billing.user.User;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * A versioned tariff configuration for a utility meter type (WATER or ELECTRICITY).
 * Each version has a unique version number per meter type.
 * New versions apply only to future billing cycles.
 * When a new version is activated, the previous one is automatically ARCHIVED.
 */
@Entity
@Table(name = "tariff_versions")
public class TariffVersion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MeterType meterType;

	/** Auto-incremented version number per meter type (e.g. WATER v1, WATER v2). */
	@Column(nullable = false)
	private int versionNumber;

	/** The date from which this tariff applies to new billing cycles. */
	@Column(nullable = false)
	private LocalDate effectiveFrom;

	/** Set when this version is archived by a newer version. */
	@Column
	private LocalDate effectiveTo;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PricingModel pricingModel;

	/**
	 * Used only when pricingModel = FLAT.
	 * For TIERED pricing, rates are defined on TariffTier rows.
	 */
	@Column(precision = 10, scale = 4)
	private BigDecimal flatRatePerUnit;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TariffStatus status;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "created_by", nullable = false)
	private User createdBy;

	@Column(nullable = false)
	private Instant createdAt;

	/** Pricing tiers — only populated when pricingModel = TIERED. */
	@OneToMany(mappedBy = "tariffVersion", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<TariffTier> tiers = new ArrayList<>();

	/** Fixed charges applied to every bill regardless of consumption. */
	@OneToMany(mappedBy = "tariffVersion", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<ServiceCharge> serviceCharges = new ArrayList<>();

	/** Tax rates (e.g. VAT) applied to the consumption amount. */
	@OneToMany(mappedBy = "tariffVersion", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<TaxConfig> taxConfigs = new ArrayList<>();

	/** Late payment penalty configuration. */
	@OneToMany(mappedBy = "tariffVersion", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<PenaltyConfig> penaltyConfigs = new ArrayList<>();

	protected TariffVersion() {
	}

	public TariffVersion(
			MeterType meterType,
			int versionNumber,
			LocalDate effectiveFrom,
			PricingModel pricingModel,
			BigDecimal flatRatePerUnit,
			User createdBy) {
		this.meterType = meterType;
		this.versionNumber = versionNumber;
		this.effectiveFrom = effectiveFrom;
		this.pricingModel = pricingModel;
		this.flatRatePerUnit = flatRatePerUnit;
		this.status = TariffStatus.ACTIVE;
		this.createdBy = createdBy;
	}

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}

	public void archive(LocalDate archiveDate) {
		this.status = TariffStatus.ARCHIVED;
		this.effectiveTo = archiveDate;
	}

	public Long getId() { return id; }
	public MeterType getMeterType() { return meterType; }
	public int getVersionNumber() { return versionNumber; }
	public LocalDate getEffectiveFrom() { return effectiveFrom; }
	public LocalDate getEffectiveTo() { return effectiveTo; }
	public PricingModel getPricingModel() { return pricingModel; }
	public BigDecimal getFlatRatePerUnit() { return flatRatePerUnit; }
	public TariffStatus getStatus() { return status; }
	public User getCreatedBy() { return createdBy; }
	public Instant getCreatedAt() { return createdAt; }
	public List<TariffTier> getTiers() { return tiers; }
	public List<ServiceCharge> getServiceCharges() { return serviceCharges; }
	public List<TaxConfig> getTaxConfigs() { return taxConfigs; }
	public List<PenaltyConfig> getPenaltyConfigs() { return penaltyConfigs; }
}
