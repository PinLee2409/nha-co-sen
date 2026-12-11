package com.example.bookingservice.service;

import com.example.bookingservice.client.IdentityPetClient;
import com.example.bookingservice.dto.request.BookingCreationRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingDetailRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingPetRequest;
import com.example.bookingservice.dto.response.BookingResponse;
import com.example.bookingservice.enums.BookingStatus;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    // Người chăm có 24 giờ để trả lời, nhưng không quá giờ bắt đầu
    private static final Duration RESPONSE_TIME = Duration.ofHours(24);
    private static final int MAX_NIGHTS = 60;

    private final BookingRepository bookingRepository;
    private final IdentityPetClient identity;
    private final BookingMapper mapper;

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

        return mapper.toResponse(bookingRepository.save(booking), false);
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

        Booking booking = findPending(sitterId, bookingId);
        booking.setStatus(BookingStatus.AWAITING_PAYMENT);
        booking.setAcceptedAt(Instant.now());
        // Chưa có thanh toán nên hạn trả tiền là lúc bắt đầu dịch vụ
        booking.setPaymentExpiresAt(booking.getServiceStartAt());
        booking.setSitterPhone(account.phone());
        if (!isBlank(profile.addressDetail())) {
            booking.getDetails().stream()
                    .filter(detail -> detail.getServiceLocation() == ServiceLocation.SITTER_HOME)
                    .forEach(detail -> detail.setServiceAddress(profile.addressDetail()));
        }
        return mapper.toResponse(bookingRepository.saveAndFlush(booking), true);
    }

    @Transactional
    public BookingResponse reject(String sitterId, String bookingId) {
        Booking booking = findPending(sitterId, bookingId);
        booking.setStatus(BookingStatus.REJECTED);
        booking.setRejectedAt(Instant.now());
        return mapper.toResponse(bookingRepository.saveAndFlush(booking), true);
    }

    // Khách huỷ lúc đang chờ hoặc đã nhận; người chăm chỉ huỷ được đơn đã nhận
    @Transactional
    public BookingResponse cancel(String userId, String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getCustomerId().equals(userId) || b.getSitterId().equals(userId))
                .map(BookingService::expireIfLate)
                .orElseThrow(BookingService::notFound);
        boolean bySitter = booking.getSitterId().equals(userId);
        boolean allowed = booking.getStatus() == BookingStatus.AWAITING_PAYMENT
                || (!bySitter && booking.getStatus() == BookingStatus.PENDING_SITTER);
        if (!allowed || !booking.getServiceStartAt().isAfter(Instant.now())) {
            throw conflict();
        }
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(Instant.now());
        booking.setCancelledBy(bySitter ? CancelBy.SITTER : CancelBy.CUSTOMER);
        return mapper.toResponse(bookingRepository.saveAndFlush(booking), bySitter);
    }

    private Booking findPending(String sitterId, String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getSitterId().equals(sitterId))
                .map(BookingService::expireIfLate)
                .orElseThrow(BookingService::notFound);
        if (booking.getStatus() != BookingStatus.PENDING_SITTER) {
            throw conflict();
        }
        return booking;
    }

    // Không cần job nền: đơn quá hạn trả lời được đóng lại khi có người xem tới
    private static Booking expireIfLate(Booking booking) {
        if (booking.getStatus() == BookingStatus.PENDING_SITTER
                && booking.getSitterResponseDeadline().isBefore(Instant.now())) {
            booking.setStatus(BookingStatus.EXPIRED);
            booking.setExpiredAt(Instant.now());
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
