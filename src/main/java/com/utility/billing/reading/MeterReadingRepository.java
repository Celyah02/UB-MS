package com.utility.billing.reading;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data repository for meter reading persistence.
 * The unique constraint on (meter, billingMonth, billingYear) is
 * enforced at the DB level. The service also checks before saving.
 */
public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {

	/** Checks if a reading already exists for the given meter in the given month/year. */
	boolean existsByMeterIdAndBillingMonthAndBillingYear(Long meterId, int billingMonth, int billingYear);

	/** Returns all readings for a specific meter, newest first. */
	List<MeterReading> findByMeterIdOrderByReadingDateDesc(Long meterId);

	/** Returns the most recent reading for a meter (used to prefill previousReading). */
	Optional<MeterReading> findTopByMeterIdOrderByReadingDateDesc(Long meterId);

	/** Returns readings for a specific billing month/year across all meters. */
	List<MeterReading> findByBillingMonthAndBillingYear(int billingMonth, int billingYear);
}
