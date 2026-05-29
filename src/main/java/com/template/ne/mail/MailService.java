package com.template.ne.mail;

import java.security.SecureRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.template.ne.common.exception.BadRequestException;
import com.template.ne.common.exception.ResourceNotFoundException;
import com.template.ne.user.AppUser;
import com.template.ne.user.AppUserRepository;

import jakarta.mail.internet.MimeMessage;

@Service
public class MailService {

	private static final Logger LOGGER = LoggerFactory.getLogger(MailService.class);
	private static final SecureRandom RANDOM = new SecureRandom();

	private final JavaMailSender mailSender;
	private final AppUserRepository userRepository;
	private final EmailTemplateBuilder emailTemplateBuilder;
	private final String from;

	public MailService(
			JavaMailSender mailSender,
			AppUserRepository userRepository,
			EmailTemplateBuilder emailTemplateBuilder,
			@Value("${app.mail.from}") String from) {
		this.mailSender = mailSender;
		this.userRepository = userRepository;
		this.emailTemplateBuilder = emailTemplateBuilder;
		this.from = from;
	}

	public void sendRandomTestEmail(AppUser recipient) {
		String code = String.valueOf(100000 + RANDOM.nextInt(900000));

		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(from);
			helper.setTo(recipient.getEmail());
			helper.setSubject("NE Template Test Email");
			helper.setText(emailTemplateBuilder.buildTestEmail(recipient, code), true);
			mailSender.send(message);
		}
		catch (MailException ex) {
			LOGGER.warn("SMTP send failed for recipient {}", recipient.getEmail(), ex);
			throw new BadRequestException("Email could not be sent. Please check your SMTP configuration.");
		}
		catch (Exception ex) {
			LOGGER.warn("Email preparation failed for recipient {}", recipient.getEmail(), ex);
			throw new BadRequestException("Email could not be prepared. Please check the email template.");
		}
	}

	public AppUser sendRandomTestEmailToUser(Long userId) {
		AppUser recipient = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		sendRandomTestEmail(recipient);
		return recipient;
	}
}
