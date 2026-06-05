package com.utility.billing.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Writes audit log records for registration, OTP verification, and login. */
@Service
public class AuditLogService {

	private final AuditLogRepository auditLogRepository;

	public AuditLogService(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	@Transactional
	public void log(AuditAction action, Long userId, String email, String details) {
		auditLogRepository.save(new AuditLog(action, userId, email, details));
	}
}
