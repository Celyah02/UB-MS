package com.utility.billing.bill;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for Bill entity lookups and persistence. */
public interface BillRepository extends JpaRepository<Bill, Long> {

	/** Finds all bills for a specific customer, newest first. */
	List<Bill> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

	/** Finds all bills for a specific meter. */
	List<Bill> findByMeterIdOrderByCreatedAtDesc(Long meterId);

	/** Finds bills filtered by status. */
	List<Bill> findByStatus(BillStatus status);

	/** Checks whether a reading has already been billed (enforces one bill per reading). */
	boolean existsByMeterReadingId(Long meterReadingId);

	/** Retrieves the bill linked to a specific meter reading. */
	Optional<Bill> findByMeterReadingId(Long meterReadingId);
}
