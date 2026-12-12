package com.example.bookingservice.service;

import com.example.bookingservice.client.IdentityPetClient;
import com.example.bookingservice.client.PaymentClient;
import com.example.bookingservice.dto.request.BookingCreationRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingDetailRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingPetRequest;
import com.example.bookingservice.dto.response.BookingResponse;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.event.BookingEventPublisher;
import com.example.bookingservice.enums.CancelBy;
import com.example.bookingservice.enums.ServiceLocation;
import com.example.bookingservice.enums.ServiceType;
import com.example.bookingservice.enums.VaccinationStatus;
import com.example.bookingservice.mapper.BookingMapper;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.BookingDetail;
import com.example.bookingservice.model.BookingPet;
import com.example.bookingservice.repository.BookingRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    // Người chăm có 24 giờ để trả lời, nhưng không quá giờ bắt đầu
    private static final Duration RESPONSE_TIME = Duration.ofHours(24);
    private static final int MAX_NIGHTS = 60;
    private static final Duration FREE_CANCEL_BEFORE_START = Duration.ofHours(24);
    // Link VNPay sống tối đa 15 phút và không quá hạn trả tiền; chờ thêm chừng đó để khách trả sát giờ kịp quay về
    private static final Duration PAYMENT_GRACE = Duration.ofMinutes(15);
    private static final List<BookingStatus> OPEN_STATUSES = List.of(BookingStatus.PENDING_SITTER,
            BookingStatus.AWAITING_PAYMENT, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS);
    private static final List<BookingStatus> PAID_STATUSES = List.of(BookingStatus.CONFIRMED,
            BookingStatus.IN_PROGRESS, BookingStatus.COMPLETED);
    private static final DateTimeFormatter SLOT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final BookingRepository bookingRepository;
    private final IdentityPetClient identity;
    private final BookingMapper mapper;
    private final BookingEventPublisher events;
    private final PaymentClient payments;
    private final TransactionOperations transactions;

    public BookingResponse create(String customerId, String authorization, BookingCreationRequest request) {
        if (customerId.equals(request.sitterId())) {
            throw invalid("Bạn không đặt lịch với chính mình được");
        }
        IdentityPetClient.Account customer = identity.me(authorization);
        if (isBlank(customer.phone())) {
            throw invalid("Thêm số điện thoại vào Hồ sơ của tôi trước khi đặt lịch nha");
        }
        IdentityPetClient.Sitter sitter = findSitter(request.sitterId());
        Map<String, IdentityPetClient.Pet> pets = identity.myPets(authorization).stream()
                .collect(Collectors.toMap(IdentityPetClient.Pet::id, Function.identity()));

        Booking booking = new Booking();
        booking.setBookingCode("PM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setCustomerId(customerId);
        booking.setCustomerName(customer.fullName());
        booking.setCustomerPhone(customer.phone());
        booking.setSitterId(sitter.id());
        booking.setSitterName(sitter.fullName());
        booking.setCustomerNote(trimToNull(request.customerNote()));

        var types = new HashSet<ServiceType>();
        for (BookingDetailRequest detail : request.details()) {
            if (!types.add(detail.serviceType())) {
                throw invalid("Mỗi dịch vụ chỉ chọn một lần trong một đơn");
            }
            booking.getDetails().add(toDetail(booking, sitter, pets, detail));
        }

        List<BookingDetail> details = booking.getDetails();
        booking.setServiceStartAt(details.stream().map(BookingDetail::getServiceStartAt).min(Instant::compareTo).orElseThrow());
        booking.setServiceEndAt(details.stream().map(BookingDetail::getServiceEndAt).max(Instant::compareTo).orElseThrow());
        booking.setPetCount((int) details.stream().flatMap(detail -> detail.getPets().stream())
                .map(BookingPet::getPetId).distinct().count());
        booking.setTotalAmount(details.stream().mapToLong(BookingDetail::getSubtotalAmount).sum());
        Instant deadline = Instant.now().plus(RESPONSE_TIME);
        booking.setSitterResponseDeadline(deadline.isBefore(booking.getServiceStartAt()) ? deadline : booking.getServiceStartAt());
        // Để Hibernate coi đây là bản ghi mới
        booking.setVersion(null);

        Booking saved = bookingRepository.save(booking);
        events.publish("BOOKING_REQUESTED", saved, saved.getSitterId(), saved.getCustomerName());
        return mapper.toResponse(saved, false);
    }

    private BookingDetail toDetail(Booking booking, IdentityPetClient.Sitter sitter,
                                   Map<String, IdentityPetClient.Pet> myPets, BookingDetailRequest request) {
        ServiceType type = request.serviceType();
        Instant start = request.serviceStartAt();
        if (!start.isAfter(Instant.now())) {
            throw invalid("Chọn thời gian ở tương lai nha");
        }
        LocalDate startDate = LocalDate.ofInstant(start, ZONE);
        LocalDate endDate = startDate;
        int units = 1;
        if (type == ServiceType.BOARDING) {
            if (request.serviceEndAt() == null) {
                throw invalid("Chọn ngày đón bé");
            }
            endDate = LocalDate.ofInstant(request.serviceEndAt(), ZONE);
            units = (int) ChronoUnit.DAYS.between(startDate, endDate);
            if (units < 1 || units > MAX_NIGHTS) {
                throw invalid("Ngày đón phải sau ngày gửi, tối đa " + MAX_NIGHTS + " ngày");
            }
        }

        BookingDetail detail = new BookingDetail();
        detail.setBooking(booking);
        detail.setServiceType(type);
        detail.setStartDate(startDate);
        detail.setEndDate(endDate);
        detail.setServiceStartAt(start);
        detail.setUnits(units);
        setPlace(detail, sitter, request);

        var chosen = new HashSet<String>();
        long subtotal = 0;
        int minutes = 0;
        for (BookingPetRequest item : request.pets()) {
            IdentityPetClient.Pet pet = myPets.get(item.petId());
            if (pet == null || !chosen.add(item.petId())) {
                throw invalid("Danh sách bé không hợp lệ, bạn tải lại trang nha");
            }
            IdentityPetClient.Offer offer = sitter.services().stream()
                    .filter(o -> o.serviceType() == type && o.animalCategoryId().equals(pet.animalCategoryId()))
                    .findFirst()
                    .orElseThrow(() -> invalid("Người chăm không nhận " + pet.animalCategoryName().toLowerCase()
                            + " cho dịch vụ này"));
            if (offer.maxPetWeightKg() != null && pet.weightKg() != null
                    && pet.weightKg().compareTo(offer.maxPetWeightKg()) > 0) {
                throw invalid(pet.name() + " nặng hơn mức người chăm nhận");
            }
            BookingPet bookingPet = new BookingPet();
            bookingPet.setBooking(booking);
            bookingPet.setBookingDetail(detail);
            bookingPet.setPetId(pet.id());
            bookingPet.setAnimalCategoryId(pet.animalCategoryId());
            bookingPet.setSpeciesSnapshot(pet.animalCategoryName());
            bookingPet.setPetNameSnapshot(pet.name());
            bookingPet.setBreedSnapshot(pet.breed());
            bookingPet.setWeightKgSnapshot(pet.weightKg());
            bookingPet.setVaccinationStatusSnapshot(pet.vaccinationStatus() == null
                    ? VaccinationStatus.UNKNOWN : pet.vaccinationStatus());
            bookingPet.setMedicalNotesSnapshot(pet.medicalNotes());
            bookingPet.setSpecialCareInstruction(trimToNull(item.specialCareInstruction()));
            bookingPet.setSitterServiceId(offer.id());
            bookingPet.setUnitPrice(offer.basePrice());
            bookingPet.setUnits(units);
            bookingPet.setLineAmount(offer.basePrice() * units);
            detail.getPets().add(bookingPet);
            subtotal += bookingPet.getLineAmount();
            if (offer.durationMinutes() != null) {
                minutes = Math.max(minutes, offer.durationMinutes());
            }
        }
        detail.setSubtotalAmount(subtotal);
        detail.setServiceEndAt(type == ServiceType.BOARDING
                ? request.serviceEndAt() : start.plus(Duration.ofMinutes(minutes)));
        return detail;
    }

    // Gửi lưu trú, tắm: ở nhà người chăm. Dắt đi dạo, ghé nhà: ở nhà khách.
    private void setPlace(BookingDetail detail, IdentityPetClient.Sitter sitter, BookingDetailRequest request) {
        if (detail.getServiceType() == ServiceType.BOARDING || detail.getServiceType() == ServiceType.GROOMING) {
            detail.setServiceLocation(ServiceLocation.SITTER_HOME);
            // Địa chỉ cụ thể được điền khi người chăm nhận lịch
            detail.setServiceAddress(BookingMapper.NO_ADDRESS);
            detail.setServiceDistrict(orUnknown(sitter.district()));
            detail.setServiceProvince(orUnknown(sitter.province()));
            return;
        }
        if (isBlank(request.serviceAddress()) || isBlank(request.serviceDistrict()) || isBlank(request.serviceProvince())) {
            throw invalid("Nhập địa chỉ để người chăm tới nhà");
        }
        detail.setServiceLocation(ServiceLocation.CUSTOMER_HOME);
        detail.setServiceAddress(request.serviceAddress().trim());
        detail.setServiceDistrict(request.serviceDistrict().trim());
        detail.setServiceProvince(request.serviceProvince().trim());
        detail.setAddressNote(trimToNull(request.addressNote()));
    }

    @Transactional
    public List<BookingResponse> getMine(String customerId) {
        return bookingRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(booking -> mapper.toResponse(expireIfLate(booking), false))
                .toList();
    }

    @Transactional
    public List<BookingResponse> getJobs(String sitterId) {
        return bookingRepository.findAllBySitterIdOrderByCreatedAtDesc(sitterId).stream()
                .map(booking -> mapper.toResponse(expireIfLate(booking), true))
                .toList();
    }

    @Transactional
    public BookingResponse accept(String sitterId, String authorization, String bookingId) {
        // Hỏi identity trước khi mở kết nối database
        IdentityPetClient.Account account = identity.me(authorization);
        if (isBlank(account.phone())) {
            throw invalid("Thêm số điện thoại vào Hồ sơ của tôi trước khi nhận lịch nha");
        }
        IdentityPetClient.MySitter profile = identity.mySitter(authorization);

        // Khoá đơn của người chăm trước khi đọc đơn này, để dữ liệu đọc được là bản mới nhất
        List<Booking> current = bookingRepository.lockBySitterAndStatusIn(sitterId, OPEN_STATUSES);
        Booking booking = findPending(sitterId, bookingId);
        checkNoOverlap(booking, current);
        booking.setStatus(BookingStatus.AWAITING_PAYMENT);
        booking.setAcceptedAt(Instant.now());
        // Khách có tới lúc bắt đầu dịch vụ để trả tiền
        booking.setPaymentExpiresAt(booking.getServiceStartAt());
        booking.setSitterPhone(account.phone());
        if (!isBlank(profile.addressDetail())) {
            booking.getDetails().stream()
                    .filter(detail -> detail.getServiceLocation() == ServiceLocation.SITTER_HOME)
                    .forEach(detail -> detail.setServiceAddress(profile.addressDetail()));
        }
        Booking saved = bookingRepository.saveAndFlush(booking);
        events.publish("BOOKING_ACCEPTED", saved, saved.getCustomerId(), account.fullName());
        return mapper.toResponse(saved, true);
    }

    // Dắt đi dạo, ghé nhà, tắm chiếm đúng khung giờ nên không nhận hai đơn chồng giờ nhau.
    // Gửi lưu trú thì bỏ qua: người chăm có thể giữ nhiều bé một lúc, và chưa có mục khai số bé tối đa.
    private void checkNoOverlap(Booking booking, List<Booking> current) {
        for (Booking other : current) {
            if (other.getStatus() == BookingStatus.PENDING_SITTER) {
                continue;
            }
            for (BookingDetail mine : booking.getDetails()) {
                if (mine.getServiceType() == ServiceType.BOARDING) {
                    continue;
                }
                for (BookingDetail theirs : other.getDetails()) {
                    if (theirs.getServiceType() != ServiceType.BOARDING && overlaps(mine, theirs)) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Bạn đã nhận lịch khác lúc "
                                + SLOT.format(theirs.getServiceStartAt().atZone(ZONE))
                                + ", không nhận thêm đơn trùng giờ được");
                    }
                }
            }
        }
    }

    private static boolean overlaps(BookingDetail a, BookingDetail b) {
        return a.getServiceStartAt().isBefore(endOf(b)) && b.getServiceStartAt().isBefore(endOf(a));
    }

    // Dịch vụ chưa ghi thời lượng thì tính tối thiểu một phút để vẫn so được
    private static Instant endOf(BookingDetail detail) {
        Instant end = detail.getServiceEndAt();
        return end.isAfter(detail.getServiceStartAt()) ? end : detail.getServiceStartAt().plusSeconds(60);
    }

    @Transactional
    public BookingResponse reject(String sitterId, String bookingId) {
        Booking booking = findPending(sitterId, bookingId);
        booking.setStatus(BookingStatus.REJECTED);
        booking.setRejectedAt(Instant.now());
        Booking saved = bookingRepository.saveAndFlush(booking);
        events.publish("BOOKING_REJECTED", saved, saved.getCustomerId(), saved.getSitterName());
        return mapper.toResponse(saved, true);
    }

    // Người chăm nhận bé: đơn đã thanh toán chuyển sang đang chăm, từ lúc này khách không huỷ được nữa
    @Transactional
    public BookingResponse start(String sitterId, String bookingId) {
        Booking booking = findJob(sitterId, bookingId, BookingStatus.CONFIRMED);
        Instant from = CarePolicy.startFrom(booking);
        if (Instant.now().isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Từ " + SLOT.format(from.atZone(ZONE)) + " bạn mới bắt đầu được");
        }
        booking.setStatus(BookingStatus.IN_PROGRESS);
        booking.setStartedAt(Instant.now());
        Booking saved = bookingRepository.saveAndFlush(booking);
        events.publish("BOOKING_STARTED", saved, saved.getCustomerId(), saved.getSitterName());
        return mapper.toResponse(saved, true);
    }

    @Transactional
    public BookingResponse complete(String sitterId, String bookingId) {
        Booking booking = findJob(sitterId, bookingId, BookingStatus.IN_PROGRESS);
        Instant from = CarePolicy.completeFrom(booking);
        if (Instant.now().isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Từ " + SLOT.format(from.atZone(ZONE)) + " bạn mới bấm Hoàn thành được");
        }
        return mapper.toResponse(finish(booking), true);
    }

    // Người chăm quên bấm Hoàn thành thì tự đóng. Mỗi đơn một giao dịch, để một đơn lỗi không kéo theo đơn khác.
    @Scheduled(initialDelayString = "${booking.expiry-check:PT1M}", fixedDelayString = "${booking.expiry-check:PT1M}")
    public void completeForgotten() {
        Instant cutoff = Instant.now().minus(CarePolicy.AUTO_COMPLETE_AFTER);
        for (Booking late : bookingRepository.findAllByStatusAndServiceEndAtBefore(BookingStatus.IN_PROGRESS, cutoff)) {
            try {
                transactions.executeWithoutResult(tx -> bookingRepository.findById(late.getId())
                        .filter(booking -> booking.getStatus() == BookingStatus.IN_PROGRESS)
                        .ifPresent(this::finish));
            } catch (RuntimeException ex) {
                log.warn("Chưa tự đóng được đơn {}, lượt sau thử lại: {}", late.getBookingCode(), ex.getMessage());
            }
        }
    }

    // public để AdminBookingService đóng đơn theo đúng một cách
    public Booking finish(Booking booking) {
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCompletedAt(Instant.now());
        Booking saved = bookingRepository.saveAndFlush(booking);
        // Chia tiền ngay trong giao dịch này: payment lỗi thì đơn vẫn "Đang chăm" để bấm lại
        payments.settleCompletion(saved.getId());
        events.publish("BOOKING_COMPLETED", saved, saved.getCustomerId(), saved.getSitterName());
        return saved;
    }

    /** Thông tin payment-service cần để thu tiền: số tiền do đơn quyết định, không nhận từ client. */
    public record PaymentInfo(String id, String bookingCode, String customerId, String sitterId,
                              BookingStatus status, Long totalAmount, Instant paymentExpiresAt, Instant serviceStartAt,
                              Instant freeCancelUntil) {
        static PaymentInfo of(Booking b) {
            return new PaymentInfo(b.getId(), b.getBookingCode(), b.getCustomerId(), b.getSitterId(),
                    b.getStatus(), b.getTotalAmount(), b.getPaymentExpiresAt(), b.getServiceStartAt(), b.getFreeCancelUntil());
        }
    }

    @Transactional(readOnly = true)
    public PaymentInfo paymentInfo(String bookingId) {
        return PaymentInfo.of(bookingRepository.findById(bookingId).orElseThrow(BookingService::notFound));
    }

    // Thanh toán xong: đơn chờ trả tiền thành đã xác nhận. Gọi lại với đơn đã xác nhận thì không đổi gì.
    @Transactional
    public PaymentInfo markPaid(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(BookingService::notFound);
        // Đã trả tiền rồi, kể cả khi người chăm đã bắt đầu hay chăm xong
        if (PAID_STATUSES.contains(booking.getStatus())) {
            return PaymentInfo.of(booking);
        }
        if (booking.getStatus() != BookingStatus.AWAITING_PAYMENT) {
            throw conflict();
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(Instant.now());
        // Huỷ miễn phí tới 24 giờ trước giờ bắt đầu; sau mốc này khách chỉ được hoàn một phần
        booking.setFreeCancelUntil(booking.getServiceStartAt().minus(FREE_CANCEL_BEFORE_START));
        Booking saved = bookingRepository.saveAndFlush(booking);
        events.publish("BOOKING_PAID", saved, saved.getSitterId(), saved.getCustomerName());
        return PaymentInfo.of(saved);
    }

    /**
     * Khách huỷ lúc đang chờ, đã nhận hoặc đã thanh toán; người chăm chỉ huỷ được đơn đã nhận hoặc đã thanh toán.
     * Đơn đã thanh toán thì payment-service chốt tiền hoàn; refundBankInfo là tài khoản khách muốn nhận tiền (có thể trống).
     */
    @Transactional
    public BookingResponse cancel(String userId, String bookingId, String refundBankInfo) {
        Booking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getCustomerId().equals(userId) || b.getSitterId().equals(userId))
                .map(this::expireIfLate)
                .orElseThrow(BookingService::notFound);
        boolean bySitter = booking.getSitterId().equals(userId);
        boolean paid = booking.getStatus() == BookingStatus.CONFIRMED;
        boolean allowed = booking.getStatus() == BookingStatus.AWAITING_PAYMENT || paid
                || (!bySitter && booking.getStatus() == BookingStatus.PENDING_SITTER);
        if (!allowed || !booking.getServiceStartAt().isAfter(Instant.now())) {
            throw conflict();
        }
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(Instant.now());
        booking.setCancelledBy(bySitter ? CancelBy.SITTER : CancelBy.CUSTOMER);
        if (paid) {
            booking.setIsLateCancellation(booking.getFreeCancelUntil() != null && Instant.now().isAfter(booking.getFreeCancelUntil()));
        }
        Booking saved = bookingRepository.saveAndFlush(booking);
        if (paid) {
            // Lỗi ở đây làm cả giao dịch huỷ đơn bị hoàn tác, không để đơn huỷ mà tiền chưa chốt
            // Tiền hoàn là của khách nên chỉ khách mới được chỉ định tài khoản nhận; người chăm gửi kèm thì bỏ
            payments.settleCancellation(saved.getId(), bySitter ? "SITTER" : "CUSTOMER", bySitter ? null : refundBankInfo);
        }
        // Báo cho bên còn lại. Người chăm huỷ đơn đã thanh toán thì khách còn phải vào nhập tài khoản nhận tiền hoàn
        events.publish(paid && bySitter ? "BOOKING_CANCELLED_REFUND" : "BOOKING_CANCELLED", saved,
                bySitter ? saved.getCustomerId() : saved.getSitterId(),
                bySitter ? saved.getSitterName() : saved.getCustomerName());
        return mapper.toResponse(saved, bySitter);
    }

    private Booking findPending(String sitterId, String bookingId) {
        return findJob(sitterId, bookingId, BookingStatus.PENDING_SITTER);
    }

    // Đơn của đúng người chăm này và đang ở đúng bước
    private Booking findJob(String sitterId, String bookingId, BookingStatus expected) {
        Booking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getSitterId().equals(sitterId))
                .map(this::expireIfLate)
                .orElseThrow(BookingService::notFound);
        if (booking.getStatus() != expected) {
            throw conflict();
        }
        return booking;
    }

    // Đóng đơn quá hạn kể cả khi không ai mở trang, để khách được báo đúng lúc.
    // Chờ một phút sau khi khởi động rồi mới chạy lần đầu.
    @Scheduled(initialDelayString = "${booking.expiry-check:PT1M}", fixedDelayString = "${booking.expiry-check:PT1M}")
    @Transactional
    public void expireOverdue() {
        Instant now = Instant.now();
        bookingRepository.findAllByStatusAndSitterResponseDeadlineBefore(BookingStatus.PENDING_SITTER, now)
                .forEach(this::expireIfLate);
        bookingRepository.findAllByStatusAndPaymentExpiresAtBefore(BookingStatus.AWAITING_PAYMENT, now.minus(PAYMENT_GRACE))
                .forEach(this::expireIfLate);
    }

    // Quá hạn khi người chăm không trả lời, hoặc khách không trả tiền trước giờ bắt đầu.
    // Gọi cả khi đọc đơn, để không phải chờ tới lượt chạy định kỳ.
    public Booking expireIfLate(Booking booking) {
        Instant now = Instant.now();
        boolean unanswered = booking.getStatus() == BookingStatus.PENDING_SITTER
                && booking.getSitterResponseDeadline().isBefore(now);
        boolean unpaid = booking.getStatus() == BookingStatus.AWAITING_PAYMENT
                && booking.getPaymentExpiresAt() != null
                && booking.getPaymentExpiresAt().plus(PAYMENT_GRACE).isBefore(now);
        if (unanswered || unpaid) {
            booking.setStatus(BookingStatus.EXPIRED);
            booking.setExpiredAt(now);
            events.publish(unpaid ? "BOOKING_PAYMENT_EXPIRED" : "BOOKING_EXPIRED", booking,
                    booking.getCustomerId(), booking.getSitterName());
        }
        return booking;
    }

    private IdentityPetClient.Sitter findSitter(String sitterId) {
        try {
            return identity.sitter(sitterId);
        } catch (FeignException.NotFound | FeignException.BadRequest ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Người chăm này hiện không nhận lịch");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private static String orUnknown(String value) {
        return isBlank(value) ? "Chưa ghi" : value;
    }

    private static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt lịch");
    }

    private static ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Trạng thái đơn đã thay đổi, bạn tải lại trang nha");
    }
}
