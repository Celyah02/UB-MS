package com.utility.billing.mail;

import java.nio.charset.StandardCharsets;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

/**
 * Loads HTML email templates from classpath and replaces placeholders.
 */
@Component
public class EmailTemplateBuilder {

	private static final String OTP_TEMPLATE = "templates/email/otp-verification-template.html";
	private static final String NOTIFICATION_TEMPLATE = "templates/email/notification-template.html";

	public String buildOtpEmail(String fullNames, String otp, int expiryMinutes) {
		String template = readTemplate(OTP_TEMPLATE);
		return template
				.replace("{{fullNames}}", escapeHtml(fullNames))
				.replace("{{otp}}", escapeHtml(otp))
				.replace("{{expiryMinutes}}", String.valueOf(expiryMinutes));
	}

	public String buildNotificationEmail(String recipientName, String subject, String message) {
		String template = readTemplate(NOTIFICATION_TEMPLATE);
		return template
				.replace("{{recipientName}}", escapeHtml(recipientName))
				.replace("{{subject}}", escapeHtml(subject))
				.replace("{{message}}", escapeHtml(message));
	}

	private String readTemplate(String path) {
		try {
			ClassPathResource resource = new ClassPathResource(path);
			return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
		}
		catch (Exception ex) {
			throw new IllegalStateException("Could not read email template: " + path, ex);
		}
	}

	private String escapeHtml(String value) {
		return value
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;")
				.replace("'", "&#39;");
	}
}
