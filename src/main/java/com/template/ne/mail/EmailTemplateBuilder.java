package com.template.ne.mail;

import java.nio.charset.StandardCharsets;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import com.template.ne.user.AppUser;

@Component
public class EmailTemplateBuilder {

	private static final String TEST_EMAIL_TEMPLATE = "templates/email/test-email-template.html";

	public String buildTestEmail(AppUser recipient, String code) {
		String template = readTemplate(TEST_EMAIL_TEMPLATE);
		return template
				.replace("{{firstName}}", escapeHtml(recipient.getFirstName()))
				.replace("{{code}}", escapeHtml(code));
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
