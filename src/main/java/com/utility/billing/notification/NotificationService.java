package com.utility.billing.notification;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.mail.MailService;
import com.utility.billing.user.User;

/**
 * Creates in-app notification records and sends the same content by email.
 * All project notifications should go through this service.
 *
 * Email delivery is best-effort: a failed SMTP send is logged but never aborts
 * the surrounding business operation (login, registration, customer/meter/bill
 * creation, etc.). The in-app notification record is always persisted so there
 * is a durable history even when the mail server is unreachable.
 */
@Service
public class NotificationService {

	private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

	private final NotificationRepository notificationRepository;
	private final MailService mailService;

	public NotificationService(NotificationRepository notificationRepository, MailService mailService) {
		this.notificationRepository = notificationRepository;
		this.mailService = mailService;
	}

	/**
	 * Persists a notification and emails it to the recipient.
	 * The record is committed even if the email cannot be delivered.
	 */
	@Transactional
	public Notification createAndSendEmail(
			Long userId,
			String recipientEmail,
			String recipientName,
			String subject,
			String message,
			NotificationType notificationType) {
		Notification notification = new Notification(
				userId,
				recipientEmail,
				recipientName,
				subject,
				message,
				notificationType);
		Notification saved = notificationRepository.save(notification);
		try {
			mailService.sendNotificationEmail(recipientEmail, recipientName, subject, message);
			saved.markEmailSent();
			saved = notificationRepository.save(saved);
		}
		catch (Exception ex) {
			LOGGER.warn("Notification email to {} could not be sent ({}). Record kept; operation continues.",
					recipientEmail, ex.getMessage());
		}
		return saved;
	}

	/**
	 * Sends an email for an event whose in-app notification record is created
	 * elsewhere (e.g. by a database trigger), so no duplicate record is persisted.
	 * Delivery failures are logged and swallowed.
	 */
	public void sendEmailOnly(String recipientEmail, String recipientName, String subject, String message) {
		try {
			mailService.sendNotificationEmail(recipientEmail, recipientName, subject, message);
		}
		catch (Exception ex) {
			LOGGER.warn("Email to {} could not be sent ({}). Operation continues.",
					recipientEmail, ex.getMessage());
		}
	}

	/** Sends OTP notification during registration (stored in DB + styled OTP email). */
	@Transactional
	public void sendOtpNotification(User user, String otp, int expiryMinutes) {
		String message = "Your account verification OTP is: " + otp
				+ ". It expires in " + expiryMinutes + " minutes.";
		Notification notification = new Notification(
				user.getId(),
				user.getEmail(),
				user.getFullNames(),
				"Verify Your Utility Billing Account",
				message,
				NotificationType.ACCOUNT_OTP);
		Notification saved = notificationRepository.save(notification);
		try {
			mailService.sendOtpEmail(user.getEmail(), user.getFullNames(), otp);
			saved.markEmailSent();
			notificationRepository.save(saved);
		}
		catch (Exception ex) {
			LOGGER.warn("OTP email to {} could not be sent ({}). Record kept; registration continues.",
					user.getEmail(), ex.getMessage());
		}
	}

	/** Sends welcome email after successful OTP verification. */
	@Transactional
	public void sendAccountActivatedNotification(User user) {
		createAndSendEmail(
				user.getId(),
				user.getEmail(),
				user.getFullNames(),
				"Account Activated",
				"Your Utility Billing account has been successfully activated. You can now log in.",
				NotificationType.ACCOUNT_ACTIVATED);
	}

	/** Sends a login alert email after successful authentication. */
	@Transactional
	public void sendLoginAlertNotification(User user) {
		createAndSendEmail(
				user.getId(),
				user.getEmail(),
				user.getFullNames(),
				"New Login Detected",
				"You have successfully logged in to the Utility Billing System.",
				NotificationType.LOGIN_ALERT);
	}

	public List<Notification> findByUserId(Long userId) {
		return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
	}
}
