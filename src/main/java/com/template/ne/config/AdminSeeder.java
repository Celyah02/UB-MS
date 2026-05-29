package com.template.ne.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.template.ne.user.AppUser;
import com.template.ne.user.AppUserRepository;
import com.template.ne.user.UserRole;

@Component
public class AdminSeeder implements CommandLineRunner {

	private final AppUserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String firstName;
	private final String lastName;
	private final String email;
	private final String password;

	public AdminSeeder(
			AppUserRepository userRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.seed.admin.first-name}") String firstName,
			@Value("${app.seed.admin.last-name}") String lastName,
			@Value("${app.seed.admin.email}") String email,
			@Value("${app.seed.admin.password}") String password) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email.toLowerCase();
		this.password = password;
	}

	@Override
	public void run(String... args) {
		if (userRepository.existsByEmail(email)) {
			return;
		}

		AppUser admin = new AppUser(firstName, lastName, email, passwordEncoder.encode(password), UserRole.ADMIN);
		userRepository.save(admin);
	}
}
