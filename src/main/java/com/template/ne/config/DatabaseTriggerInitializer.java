package com.template.ne.config;

import java.nio.charset.StandardCharsets;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

@Component
public class DatabaseTriggerInitializer implements CommandLineRunner {

	private static final String TRIGGER_SCRIPT = "db/triggers/template_item_audit_trigger.sql";

	private final JdbcTemplate jdbcTemplate;

	public DatabaseTriggerInitializer(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public void run(String... args) throws Exception {
		ClassPathResource resource = new ClassPathResource(TRIGGER_SCRIPT);
		String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
		jdbcTemplate.execute(sql);
	}
}
