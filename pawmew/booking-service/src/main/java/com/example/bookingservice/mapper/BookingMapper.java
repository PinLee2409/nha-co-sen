package com.example.bookingservice.mapper;

import com.example.bookingservice.dto.response.BookingResponse;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.ServiceLocation;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.BookingDetail;
import com.example.bookingservice.model.BookingPet;
import com.example.bookingservice.service.CarePolicy;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class BookingMapper {

    // Cột địa chỉ không được để trống, nên dùng giá trị này khi chưa biết địa chỉ nhà người chăm
    public static final String NO_ADDRESS = "Nhà người chăm";

    // Đã nhận lịch thì hai bên mới thấy liên lạc của nhau
    private static final Set<BookingStatus> CONTACT_SHARED = Set.of(BookingStatus.AWAITING_PAYMENT,
            BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS, BookingStatus.COMPLETED);

    public BookingResponse toResponse(Booking booking, boolean forSitter) {
        boolean shared = CONTACT_SHARED.contains(booking.getStatus());
        return new BookingResponse(booking.getId(), booking.getBookingCode(), booking.getStatus(),
                booking.getCancelledBy(), booking.getCustomerName(),
                !forSitter || shared ? booking.getCustomerPhone() : null,
                booking.getSitterId(), booking.getSitterName(),
                forSitter || shared ? booking.getSitterPhone() : null,
                booking.getServiceStartAt(), booking.getServiceEndAt(), booking.getTotalAmount(),
                booking.getCustomerNote(), booking.getSitterResponseDeadline(),
                booking.getStatus() == BookingStatus.CONFIRMED ? CarePolicy.startFrom(booking) : null,
                booking.getStatus() == BookingStatus.IN_PROGRESS ? CarePolicy.completeFrom(booking) : null,
                booking.getDetails().stream().map(detail -> toDetail(detail, forSitter, shared)).toList());
    }

    private BookingResponse.Detail toDetail(BookingDetail detail, boolean forSitter, boolean shared) {
        // Mỗi bên luôn thấy địa chỉ của chính mình
        boolean own = forSitter == (detail.getServiceLocation() == ServiceLocation.SITTER_HOME);
        boolean visible = own || shared;
        return new BookingResponse.Detail(detail.getServiceType(), detail.getServiceLocation(),
                visible && !NO_ADDRESS.equals(detail.getServiceAddress()) ? detail.getServiceAddress() : null,
                detail.getServiceDistrict(), detail.getServiceProvince(),
                visible ? detail.getAddressNote() : null,
                detail.getUnits(), detail.getSubtotalAmount(),
                detail.getPets().stream().map(this::toPet).toList());
    }

    private BookingResponse.Pet toPet(BookingPet pet) {
        return new BookingResponse.Pet(pet.getPetNameSnapshot(), pet.getSpeciesSnapshot(), pet.getBreedSnapshot(),
                pet.getWeightKgSnapshot(), pet.getVaccinationStatusSnapshot(), pet.getMedicalNotesSnapshot(),
                pet.getSpecialCareInstruction(), pet.getLineAmount());
    }
}
