package com.techcrack.quizNotification.repository;

import com.techcrack.quizNotification.constant.Status;
import com.techcrack.quizNotification.entity.NotifiedEvent;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.UUID;

public interface NotificationEventRepository extends JpaRepository<NotifiedEvent, UUID> {

    @Modifying
    @Transactional
    @Query(value = """
                INSERT INTO notification_events
                VALUES(:eventId, :processedTime, :status)
                ON DUPLICATE KEY UPDATE event_id = :eventId AND status = 'SENT'
            """, nativeQuery = true)
    int insertIfNoDuplicates(UUID eventId, LocalDateTime processedTime, Status status);
}
