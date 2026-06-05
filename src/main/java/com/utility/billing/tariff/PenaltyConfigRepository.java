package com.utility.billing.tariff;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for PenaltyConfig (late payment) persistence. */
public interface PenaltyConfigRepository extends JpaRepository<PenaltyConfig, Long> {

	List<PenaltyConfig> findByTariffVersionId(Long tariffVersionId);
}
