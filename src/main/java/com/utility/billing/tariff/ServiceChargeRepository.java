package com.utility.billing.tariff;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for ServiceCharge (fixed bill charges) persistence. */
public interface ServiceChargeRepository extends JpaRepository<ServiceCharge, Long> {

	List<ServiceCharge> findByTariffVersionId(Long tariffVersionId);
}
