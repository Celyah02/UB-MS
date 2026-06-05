package com.utility.billing.user;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.auth.dto.AuthResponse.UserResponse;
import com.utility.billing.common.exception.ResourceNotFoundException;
import com.utility.billing.user.dto.UpdateUserStatusRequest;

/** User business logic and Spring Security UserDetailsService implementation. */
@Service
public class UserService implements UserDetailsService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return userRepository.findByEmail(email.toLowerCase())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

	public UserResponse toResponse(User user) {
		return new UserResponse(
				user.getId(),
				user.getFullNames(),
				user.getEmail(),
				user.getPhoneNumber(),
				user.getStatus(),
				user.getRole());
	}

	public List<UserResponse> findAllUsers() {
		return userRepository.findAll()
				.stream()
				.map(this::toResponse)
				.toList();
	}

	public User findById(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	@Transactional
	public UserResponse updateStatus(Long id, UpdateUserStatusRequest request) {
		User user = findById(id);
		user.setStatus(request.status());
		return toResponse(userRepository.save(user));
	}
}
