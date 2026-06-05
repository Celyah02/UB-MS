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
 * A tax rate applied as a percentage on the total consumption amount.
 * Examples: VAT 18%, infrastructure tax 5%.
 */
@Entity
@Table(name = "tax_configs")
public class TaxConfig {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tariff_version_id", nullable = false)
	private TariffVersion tariffVersion;

	@Column(nullable = false)
	private String taxName;

	/** Tax percentage, e.g. 18.00 means 18% VAT. */
	@Column(nullable = false, precision = 6, scale = 2)
	private BigDecimal taxRatePercent;

	protected TaxConfig() {
	}

	public TaxConfig(TariffVersion tariffVersion, String taxName, BigDecimal taxRatePercent) {
		this.tariffVersion = tariffVersion;
		this.taxName = taxName;
		this.taxRatePercent = taxRatePercent;
	}

	public Long getId() { return id; }
	public TariffVersion getTariffVersion() { return tariffVersion; }
	public String getTaxName() { return taxName; }
	public BigDecimal getTaxRatePercent() { return taxRatePercent; }
}
