package com.template.ne.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.template.ne.auth.dto.AuthResponse;
import com.template.ne.auth.dto.LoginRequest;
import com.template.ne.auth.dto.RegisterRequest;
import com.template.ne.common.exception.BadRequestException;
import com.template.ne.security.JwtService;
import com.template.ne.user.AppUser;
import com.template.ne.user.AppUserRepository;
import com.template.ne.user.UserRole;

@Service
public class AuthService {

	private final AppUserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(
			AppUserRepository userRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = request.email().toLowerCase();
		if (userRepository.existsByEmail(email)) {
			throw new BadRequestException("Email is already registered");
		}

		AppUser user = new AppUser(
				request.firstName(),
				request.lastName(),
				email,
				passwordEncoder.encode(request.password()),
				UserRole.USER);

		AppUser savedUser = userRepository.save(user);
		return buildAuthResponse(savedUser);
	}

	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password()));

		AppUser user = userRepository.findByEmail(request.email().toLowerCase())
				.orElseThrow(() -> new BadRequestException("Invalid email or password"));

		return buildAuthResponse(user);
	}

	private AuthResponse buildAuthResponse(AppUser user) {
		String token = jwtService.generateToken(user);
		AuthResponse.UserResponse userResponse = new AuthResponse.UserResponse(
				user.getId(),
				user.getFirstName(),
				user.getLastName(),
				user.getEmail(),
				user.getRole());
		return AuthResponse.bearer(token, userResponse);
	}
}
