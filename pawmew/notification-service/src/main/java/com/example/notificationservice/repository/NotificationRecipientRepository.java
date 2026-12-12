package com.example.notificationservice.repository;

import com.example.notificationservice.model.NotificationRecipient;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRecipientRepository extends JpaRepository<NotificationRecipient, UUID> {

    @EntityGraph(attributePaths = "notification")
    List<NotificationRecipient> findTop30ByRecipientUserIdOrderByCreatedAtDesc(UUID recipientUserId);

    long countByRecipientUserIdAndIsReadFalse(UUID recipientUserId);

    Optional<NotificationRecipient> findByIdAndRecipientUserId(UUID id, UUID recipientUserId);

    @Modifying
    @Query("update NotificationRecipient r set r.isRead = true, r.readAt = CURRENT_TIMESTAMP "
            + "where r.recipientUserId = :userId and r.isRead = false")
    int markAllRead(@Param("userId") UUID userId);
}
