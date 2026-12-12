package com.example.notificationservice.dto;

import com.example.notificationservice.enums.ReferenceType;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(UUID id, String type, String title, String content, ReferenceType referenceType,
                                   UUID referenceId, boolean read, Instant createdAt) {
}
