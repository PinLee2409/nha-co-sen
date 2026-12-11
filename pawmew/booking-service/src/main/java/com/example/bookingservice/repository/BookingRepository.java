package com.example.bookingservice.repository;

import com.example.bookingservice.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

    List<Booking> findAllByCustomerIdOrderByCreatedAtDesc(String customerId);

    List<Booking> findAllBySitterIdOrderByCreatedAtDesc(String sitterId);
}
