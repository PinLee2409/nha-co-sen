package com.example.bookingservice.repository;

import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.model.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

    List<Booking> findAllByCustomerIdOrderByCreatedAtDesc(String customerId);

    List<Booking> findAllBySitterIdOrderByCreatedAtDesc(String sitterId);

    // Đơn quá hạn, cho lượt đóng đơn định kỳ
    List<Booking> findAllByStatusAndSitterResponseDeadlineBefore(BookingStatus status, Instant time);

    List<Booking> findAllByStatusAndPaymentExpiresAtBefore(BookingStatus status, Instant time);

    List<Booking> findAllByStatusAndServiceEndAtBefore(BookingStatus status, Instant time);

    // Trang quản trị
    List<Booking> findAllByStatusInOrderByServiceStartAtAsc(Collection<BookingStatus> statuses);

    List<Booking> findTop100ByStatusInOrderByUpdatedAtDesc(Collection<BookingStatus> statuses);

    long countByStatusIn(Collection<BookingStatus> statuses);

    long countByStatusAndServiceStartAtBefore(BookingStatus status, Instant time);

    long countByCreatedAtGreaterThanEqual(Instant time);

    // Khoá các đơn còn hiệu lực của người chăm, để hai lần nhận cùng lúc không cùng qua được bước kiểm tra trùng lịch
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.sitterId = :sitterId and b.status in :statuses order by b.id")
    List<Booking> lockBySitterAndStatusIn(@Param("sitterId") String sitterId,
                                          @Param("statuses") Collection<BookingStatus> statuses);
}
