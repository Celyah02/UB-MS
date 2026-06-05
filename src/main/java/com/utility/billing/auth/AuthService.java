package com.utility.billing.auth;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.audit.AuditAction;
import com.utility.billing.audit.AuditLogService;
import com.utility.billing.auth.dto.AuthResponse;
import com.utility.billing.auth.dto.LoginRequest;
import com.utility.billing.auth.dto.RegisterRequest;
import com.utility.billing.auth.dto.RegisterResponse;
import com.utility.billing.auth.dto.VerifyOtpRequest;
import com.utility.billing.common.exception.BadRequestException;
import com.utility.billing.notification.NotificationService;
import com.utility.billing.security.JwtService;
import com.utility.billing.user.Role;
import com.utility.billing.user.User;
import com.utility.billing.user.UserRepository;
import com.utility.billing.user.UserService;
import com.utility.billing.user.UserStatus;

/**
 * Handles registration, OTP verification, and login business logic.
 * Registration keeps users INACTIVE until OTP is verified.
 */
@Service
public class AuthService {

	private final UserRepository userRepository;
	private final UserService userService;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final NotificationService notificationService;
	private final OtpService otpService;
	private final AuditLogService auditLogService;
	private final int otpExpiryMinutes;

	public AuthService(
			UserRepository userRepository,
			UserService userService,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			NotificationService notificationService,
			OtpService otpService,
			AuditLogService auditLogService,
			@Value("${app.otp.expiration-minutes:10}") int otpExpiryMinutes) {
		this.userRepository = userRepository;
		this.userService = userService;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.notificationService = notificationService;
		this.otpService = otpService;
		this.auditLogService = auditLogService;
		this.otpExpiryMinutes = otpExpiryMinutes;
	}

	@Transactional
	public RegisterResponse register(RegisterRequest request) {
		String email = request.email().toLowerCase();

		if (userRepository.existsByEmail(email)) {
			throw new BadRequestException("Email is already registered");
		}
		if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
			throw new BadRequestException("Phone number is already registered");
		}

		User user = new User(
				request.fullNames(),
				email,
				request.phoneNumber(),
				passwordEncoder.encode(request.password()),
				UserStatus.INACTIVE,
				Role.ROLE_CUSTOMER);

		String otp = otpService.generateOtp();
		user.assignOtp(otp, Instant.now().plus(otpExpiryMinutes, ChronoUnit.MINUTES));

		User savedUser = userRepository.save(user);
		notificationService.sendOtpNotification(savedUser, otp, otpExpiryMinutes);

		auditLogService.log(
				AuditAction.USER_REGISTRATION,
				savedUser.getId(),
				savedUser.getEmail(),
				"User registered and OTP notification sent");

		return new RegisterResponse(
				"Registration successful. Please verify the OTP sent to your email.",
				savedUser.getEmail());
	}

	@Transactional
	public AuthResponse verifyOtp(VerifyOtpRequest request) {
		String email = request.email().toLowerCase();
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new BadRequestException("Invalid email or OTP"));

		if (user.getStatus() == UserStatus.ACTIVE) {
			throw new BadRequestException("Account is already activated");
		}
		if (user.getOtpCode() == null || user.getOtpExpiresAt() == null) {
			throw new BadRequestException("No OTP found for this account");
		}
		if (Instant.now().isAfter(user.getOtpExpiresAt())) {
			throw new BadRequestException("OTP has expired. Please register again or request support");
		}
		if (!user.getOtpCode().equals(request.otp())) {
			throw new BadRequestException("Invalid email or OTP");
		}

		user.setStatus(UserStatus.ACTIVE);
		user.clearOtp();
		User activatedUser = userRepository.save(user);

		notificationService.sendAccountActivatedNotification(activatedUser);

		auditLogService.log(
				AuditAction.OTP_VERIFICATION,
				activatedUser.getId(),
				activatedUser.getEmail(),
				"OTP verified and account activated");

		return buildAuthResponse(activatedUser);
	}

	public AuthResponse login(LoginRequest request) {
		String email = request.email().toLowerCase();

		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(email, request.password()));

		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new BadRequestException("Invalid email or password"));

		notificationService.sendLoginAlertNotification(user);

		auditLogService.log(
				AuditAction.LOGIN,
				user.getId(),
				user.getEmail(),
				"User logged in successfully");

		return buildAuthResponse(user);
	}

	private AuthResponse buildAuthResponse(User user) {
		String token = jwtService.generateToken(user);
		return AuthResponse.bearer(token, userService.toResponse(user));
	}
}
