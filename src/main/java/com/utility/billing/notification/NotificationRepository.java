package com.utility.billing.notification;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for notification persistence. */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

	List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
}
