package com.utility.billing.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Applies PostgreSQL triggers, stored procedures, and functions on startup.
 * Uses individual .sql resource files to avoid PL/pgSQL block-splitting issues.
 * Each file is loaded and executed as a single JDBC statement.
 * Runs after the Spring context is fully ready (Hibernate DDL already applied).
 * All routines use CREATE OR REPLACE / DROP IF EXISTS — safe to run on every restart.
 */
@Component
public class DatabaseRoutineInitializer {

	private static final Logger log = LoggerFactory.getLogger(DatabaseRoutineInitializer.class);

	/**
	 * Ordered list of SQL routine files to execute.
	 * Functions must be created before the triggers that reference them.
	 */
	private static final List<String> ROUTINE_FILES = List.of(
			"db/routines/00_drop_enum_check_constraints.sql",
			"db/routines/01_fn_notify_bill_generated.sql",
			"db/routines/02_fn_process_full_payment.sql",
			"db/routines/03_trg_after_bill_insert.sql",
			"db/routines/04_trg_before_bill_payment_update.sql",
			"db/routines/05_sp_mark_overdue_bills.sql",
			"db/routines/06_sp_customer_bill_summary.sql");

	private final JdbcTemplate jdbcTemplate;

	public DatabaseRoutineInitializer(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	/** Applies all database routines after the application context is ready. */
	@EventListener(ApplicationReadyEvent.class)
	public void applyDatabaseRoutines() {
		log.info("=== Applying database routines ({} files) ===", ROUTINE_FILES.size());
		List<String> failed = new ArrayList<>();
		for (String path : ROUTINE_FILES) {
			try {
				String sql = loadSqlFile(path);
				jdbcTemplate.execute(sql);
				log.info("  [OK] {}", path);
			} catch (Exception e) {
				log.error("  [FAIL] {} — {}", path, e.getMessage());
				failed.add(path);
			}
		}
		if (failed.isEmpty()) {
			log.info("=== All database routines applied successfully ===");
		} else {
			log.warn("=== {} routine(s) failed to apply: {} ===", failed.size(), failed);
		}
	}

	/** Reads a classpath SQL file and returns its full content as a String. */
	private String loadSqlFile(String path) throws IOException {
		ClassPathResource resource = new ClassPathResource(path);
		try (InputStream is = resource.getInputStream()) {
			return new String(is.readAllBytes(), StandardCharsets.UTF_8);
		}
	}
}
