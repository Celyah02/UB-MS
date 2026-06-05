package com.utility.billing.tariff;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Defines a consumption band and its rate for TIERED tariff pricing.
 * Example: 0–10 m³ at 200 RWF/unit, 11–50 m³ at 350 RWF/unit.
 * maxUnits is null for the last (unbounded) tier.
 */
@Entity
@Table(name = "tariff_tiers")
public class TariffTier {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tariff_version_id", nullable = false)
	private TariffVersion tariffVersion;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal minUnits;

	/** Null means this tier is unbounded (applies above minUnits). */
	@Column(precision = 10, scale = 2)
	private BigDecimal maxUnits;

	@Column(nullable = false, precision = 10, scale = 4)
	private BigDecimal ratePerUnit;

	protected TariffTier() {
	}

	public TariffTier(TariffVersion tariffVersion, BigDecimal minUnits, BigDecimal maxUnits, BigDecimal ratePerUnit) {
		this.tariffVersion = tariffVersion;
		this.minUnits = minUnits;
		this.maxUnits = maxUnits;
		this.ratePerUnit = ratePerUnit;
	}

	public Long getId() { return id; }
	public TariffVersion getTariffVersion() { return tariffVersion; }
	public BigDecimal getMinUnits() { return minUnits; }
	public BigDecimal getMaxUnits() { return maxUnits; }
	public BigDecimal getRatePerUnit() { return ratePerUnit; }
}
