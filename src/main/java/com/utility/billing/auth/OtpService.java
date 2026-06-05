package com.utility.billing.auth;

import java.security.SecureRandom;

import org.springframework.stereotype.Service;

/** Generates secure 6-digit OTP codes for account verification. */
@Service
public class OtpService {

	private static final SecureRandom RANDOM = new SecureRandom();

	public String generateOtp() {
		return String.valueOf(100000 + RANDOM.nextInt(900000));
	}
}
