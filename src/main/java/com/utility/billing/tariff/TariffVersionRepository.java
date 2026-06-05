package com.utility.billing.tariff;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.utility.billing.meter.MeterType;

/** Spring Data repository for TariffVersion persistence and lookups. */
public interface TariffVersionRepository extends JpaRepository<TariffVersion, Long> {

	/**
	 * Returns the currently active tariff for a given meter type.
	 * Ordered by version number (newest first) so the lookup is deterministic and
	 * never throws if more than one ACTIVE row ever exists for the meter type.
	 */
	Optional<TariffVersion> findFirstByMeterTypeAndStatusOrderByVersionNumberDesc(MeterType meterType, TariffStatus status);

	/** Returns the highest version number for a meter type (used to auto-increment). */
	Optional<TariffVersion> findTopByMeterTypeOrderByVersionNumberDesc(MeterType meterType);

	boolean existsByMeterTypeAndStatus(MeterType meterType, TariffStatus status);
}
