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
 * A fixed charge added to every bill regardless of consumption.
 * Examples: meter rental fee, infrastructure levy, connection fee.
 */
@Entity
@Table(name = "service_charges")
public class ServiceCharge {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tariff_version_id", nullable = false)
	private TariffVersion tariffVersion;

	@Column(nullable = false)
	private String chargeName;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal amount;

	protected ServiceCharge() {
	}

	public ServiceCharge(TariffVersion tariffVersion, String chargeName, BigDecimal amount) {
		this.tariffVersion = tariffVersion;
		this.chargeName = chargeName;
		this.amount = amount;
	}

	public Long getId() { return id; }
	public TariffVersion getTariffVersion() { return tariffVersion; }
	public String getChargeName() { return chargeName; }
	public BigDecimal getAmount() { return amount; }
}
