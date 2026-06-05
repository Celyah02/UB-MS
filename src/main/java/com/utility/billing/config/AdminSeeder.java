package com.utility.billing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.utility.billing.user.Role;
import com.utility.billing.user.User;
import com.utility.billing.user.UserRepository;
import com.utility.billing.user.UserStatus;

/** Seeds a default ACTIVE admin account on first application startup. */
@Component
public class AdminSeeder implements CommandLineRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String fullNames;
	private final String phoneNumber;
	private final String email;
	private final String password;

	public AdminSeeder(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.seed.admin.full-names}") String fullNames,
			@Value("${app.seed.admin.phone-number}") String phoneNumber,
			@Value("${app.seed.admin.email}") String email,
			@Value("${app.seed.admin.password}") String password) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.fullNames = fullNames;
		this.phoneNumber = phoneNumber;
		this.email = email.toLowerCase();
		this.password = password;
	}

	@Override
	public void run(String... args) {
		if (userRepository.existsByEmail(email)) {
			return;
		}

		User admin = new User(
				fullNames,
				email,
				phoneNumber,
				passwordEncoder.encode(password),
				UserStatus.ACTIVE,
				Role.ROLE_ADMIN);
		userRepository.save(admin);
	}
}
