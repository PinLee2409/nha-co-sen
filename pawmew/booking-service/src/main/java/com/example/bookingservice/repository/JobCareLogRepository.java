package com.example.bookingservice.repository;

import com.example.bookingservice.model.JobCareLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobCareLogRepository extends JpaRepository<JobCareLog, String> {
    List<JobCareLog> findAllByBookingIdOrderByLoggedAtAsc(String bookingId);
}
