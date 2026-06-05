package com.utility.billing.tariff;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for TariffTier (consumption band) persistence. */
public interface TariffTierRepository extends JpaRepository<TariffTier, Long> {

	List<TariffTier> findByTariffVersionIdOrderByMinUnitsAsc(Long tariffVersionId);
}
