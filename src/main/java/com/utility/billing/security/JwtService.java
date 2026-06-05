package com.utility.billing.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/** Creates and validates HMAC-SHA256 JWT tokens for authenticated sessions. */
@Service
public class JwtService {

	private static final String HMAC_SHA256 = "HmacSHA256";

	private final ObjectMapper objectMapper;
	private final String secret;
	private final long expirationMs;

	public JwtService(
			ObjectMapper objectMapper,
			@Value("${app.security.jwt.secret}") String secret,
			@Value("${app.security.jwt.expiration-ms}") long expirationMs) {
		if (secret == null || secret.length() < 32) {
			throw new IllegalArgumentException("JWT secret must contain at least 32 characters");
		}
		this.objectMapper = objectMapper;
		this.secret = secret;
		this.expirationMs = expirationMs;
	}

	public String generateToken(UserDetails userDetails) {
		Instant now = Instant.now();
		Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("sub", userDetails.getUsername());
		payload.put("iat", now.getEpochSecond());
		payload.put("exp", now.plusMillis(expirationMs).getEpochSecond());

		String unsignedToken = base64UrlJson(header) + "." + base64UrlJson(payload);
		return unsignedToken + "." + sign(unsignedToken);
	}

	public String extractUsername(String token) {
		return readPayload(token).get("sub").toString();
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		return isSignatureValid(token)
				&& extractUsername(token).equals(userDetails.getUsername())
				&& !isExpired(token);
	}

	private boolean isExpired(String token) {
		Number expiresAt = (Number) readPayload(token).get("exp");
		return Instant.now().getEpochSecond() >= expiresAt.longValue();
	}

	private boolean isSignatureValid(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3) {
			return false;
		}
		String unsignedToken = parts[0] + "." + parts[1];
		return sign(unsignedToken).equals(parts[2]);
	}

	private Map<String, Object> readPayload(String token) {
		try {
			String[] parts = token.split("\\.");
			if (parts.length != 3) {
				throw new IllegalArgumentException("Invalid token");
			}
			byte[] decodedPayload = Base64.getUrlDecoder().decode(parts[1]);
			return objectMapper.readValue(decodedPayload, new TypeReference<>() {
			});
		}
		catch (Exception ex) {
			throw new IllegalArgumentException("Invalid token", ex);
		}
	}

	private String base64UrlJson(Map<String, Object> value) {
		try {
			return Base64.getUrlEncoder()
					.withoutPadding()
					.encodeToString(objectMapper.writeValueAsBytes(value));
		}
		catch (Exception ex) {
			throw new IllegalStateException("Could not create token", ex);
		}
	}

	private String sign(String value) {
		try {
			Mac mac = Mac.getInstance(HMAC_SHA256);
			mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
			return Base64.getUrlEncoder()
					.withoutPadding()
					.encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
		}
		catch (Exception ex) {
			throw new IllegalStateException("Could not sign token", ex);
		}
	}
}
