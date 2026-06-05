package com.utility.billing.meter;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for Meter persistence and lookups. */
public interface MeterRepository extends JpaRepository<Meter, Long> {

	boolean existsByMeterNumber(String meterNumber);

	Optional<Meter> findByMeterNumber(String meterNumber);

	List<Meter> findByCustomerId(Long customerId);

	List<Meter> findByCustomerIdAndStatus(Long customerId, MeterStatus status);
}
