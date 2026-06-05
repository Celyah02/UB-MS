package com.utility.billing.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for User persistence and lookups. */
public interface UserRepository extends JpaRepository<User, Long> {

	boolean existsByEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

	Optional<User> findByEmail(String email);
}
