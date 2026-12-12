package com.example.bookingservice.dto.response;

import com.example.bookingservice.enums.CareActivityType;
import com.example.bookingservice.model.JobCareLog;

import java.time.Instant;

public record CareLogResponse(String id, CareActivityType activityType, String description, Instant loggedAt) {

    public static CareLogResponse of(JobCareLog log) {
        return new CareLogResponse(log.getId(), log.getActivityType(), log.getDescription(), log.getLoggedAt());
    }
}
