package com.utility.billing.tariff;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for TaxConfig (e.g. VAT) persistence. */
public interface TaxConfigRepository extends JpaRepository<TaxConfig, Long> {

	List<TaxConfig> findByTariffVersionId(Long tariffVersionId);
}
