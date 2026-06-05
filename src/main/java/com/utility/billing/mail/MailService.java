package com.utility.billing.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.utility.billing.common.exception.BadRequestException;

import jakarta.mail.internet.MimeMessage;

/**
 * Sends HTML emails via SMTP. Used by NotificationService for all outbound emails.
 */
@Service
public class MailService {

	private static final Logger LOGGER = LoggerFactory.getLogger(MailService.class);

	private final JavaMailSender mailSender;
	private final EmailTemplateBuilder emailTemplateBuilder;
	private final String from;
	private final int otpExpiryMinutes;

	public MailService(
			JavaMailSender mailSender,
			EmailTemplateBuilder emailTemplateBuilder,
			@Value("${app.mail.from}") String from,
			@Value("${app.otp.expiration-minutes:10}") int otpExpiryMinutes) {
		this.mailSender = mailSender;
		this.emailTemplateBuilder = emailTemplateBuilder;
		this.from = from;
		this.otpExpiryMinutes = otpExpiryMinutes;
	}

	/** Sends a styled OTP verification email. */
	public void sendOtpEmail(String recipientEmail, String fullNames, String otp) {
		sendHtmlEmail(
				recipientEmail,
				"Verify Your Utility Billing Account",
				emailTemplateBuilder.buildOtpEmail(fullNames, otp, otpExpiryMinutes));
	}

	/** Sends a general notification email using the shared notification template. */
	public void sendNotificationEmail(String recipientEmail, String recipientName, String subject, String message) {
		sendHtmlEmail(
				recipientEmail,
				subject,
				emailTemplateBuilder.buildNotificationEmail(recipientName, subject, message));
	}

	private void sendHtmlEmail(String recipientEmail, String subject, String htmlBody) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(from);
			helper.setTo(recipientEmail);
			helper.setSubject(subject);
			helper.setText(htmlBody, true);
			mailSender.send(message);
		}
		catch (MailException ex) {
			LOGGER.warn("SMTP send failed for recipient {}", recipientEmail, ex);
			throw new BadRequestException("Email could not be sent. Please check your SMTP configuration.");
		}
		catch (Exception ex) {
			LOGGER.warn("Email preparation failed for recipient {}", recipientEmail, ex);
			throw new BadRequestException("Email could not be prepared.");
		}
	}
}
