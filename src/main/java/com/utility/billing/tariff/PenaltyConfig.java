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
 * Configures a late payment penalty applied when a bill is overdue.
 * graceDays defines how many days after due date before the penalty kicks in.
 * penaltyRatePercent is applied on the outstanding balance.
 */
@Entity
@Table(name = "penalty_configs")
public class PenaltyConfig {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tariff_version_id", nullable = false)
	private TariffVersion tariffVersion;

	@Column(nullable = false)
	private String penaltyName;

	/** Percentage of outstanding balance charged as penalty, e.g. 5.00 = 5%. */
	@Column(nullable = false, precision = 6, scale = 2)
	private BigDecimal penaltyRatePercent;

	/** Number of days after due date before this penalty is applied. */
	@Column(nullable = false)
	private int graceDays;

	protected PenaltyConfig() {
	}

	public PenaltyConfig(TariffVersion tariffVersion, String penaltyName, BigDecimal penaltyRatePercent, int graceDays) {
		this.tariffVersion = tariffVersion;
		this.penaltyName = penaltyName;
		this.penaltyRatePercent = penaltyRatePercent;
		this.graceDays = graceDays;
	}

	public Long getId() { return id; }
	public TariffVersion getTariffVersion() { return tariffVersion; }
	public String getPenaltyName() { return penaltyName; }
	public BigDecimal getPenaltyRatePercent() { return penaltyRatePercent; }
	public int getGraceDays() { return graceDays; }
}
