package com.template.ne.user;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.template.ne.auth.dto.AuthResponse.UserResponse;

@Service
public class AppUserService implements UserDetailsService {

	private final AppUserRepository userRepository;

	public AppUserService(AppUserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return userRepository.findByEmail(email.toLowerCase())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

	public List<UserResponse> findAllUsers() {
		return userRepository.findAll()
				.stream()
				.map(user -> new UserResponse(
						user.getId(),
						user.getFirstName(),
						user.getLastName(),
						user.getEmail(),
						user.getRole()))
				.toList();
	}
}
