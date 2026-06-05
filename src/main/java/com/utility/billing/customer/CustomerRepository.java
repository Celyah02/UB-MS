package com.utility.billing.customer;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for Customer persistence and uniqueness checks. */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

	boolean existsByNationalId(String nationalId);

	boolean existsByEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

	Optional<Customer> findByNationalId(String nationalId);

	Optional<Customer> findByEmail(String email);
}
