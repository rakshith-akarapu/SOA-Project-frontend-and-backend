package com.precisionautocare.booking;

import com.precisionautocare.booking.client.RecordServiceClient;
import com.precisionautocare.booking.client.ServiceCenterClient;
import com.precisionautocare.booking.dto.CreateBookingRequest;
import com.precisionautocare.booking.dto.ServiceCenterResponse;
import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.entity.Technician;
import com.precisionautocare.booking.repository.BookingRepository;
import com.precisionautocare.booking.service.BookingService;
import com.precisionautocare.booking.service.TechnicianService;
import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.common.security.JwtPrincipal;
import com.precisionautocare.common.security.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookingServiceUnitTests {

    @Test
    void customerBookingUsesTokenUserIdAndAssignsTechnician() {
        BookingRepository bookings = mock(BookingRepository.class);
        RecordServiceClient records = mock(RecordServiceClient.class);
        ServiceCenterClient centers = mock(ServiceCenterClient.class);
        TechnicianService technicians = mock(TechnicianService.class);

        ServiceCenterResponse activeCenter = new ServiceCenterResponse();
        activeCenter.setId(1L);
        activeCenter.setActive(true);
        when(centers.getServiceCenterById(1L)).thenReturn(activeCenter);

        Technician tech = new Technician("Arjun", "Engine", true);
        when(technicians.findAvailableTechnician(1L)).thenReturn(Optional.of(tech));
        when(bookings.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingService service = new BookingService(bookings, records, centers, technicians);
        JwtPrincipal customer = new JwtPrincipal(99L, "alice", UserRole.CUSTOMER);

        Booking saved = service.createBooking(
                new CreateBookingRequest(555L, 12L, LocalDate.now().plusDays(1), "Oil Change", 1L),
                customer
        );

        assertEquals(99L, saved.getUserId());
        assertEquals("CONFIRMED", saved.getStatus());
        assertEquals("Arjun", saved.getAssignedTechnicianName());
        verify(records).createRecord(any());
    }

    @Test
    void customerCannotReadAnotherUsersBooking() {
        BookingRepository bookings = mock(BookingRepository.class);
        Booking other = new Booking(42L, 10L, LocalDate.now(), "Oil Change", "CONFIRMED");
        when(bookings.findById(1L)).thenReturn(Optional.of(other));

        BookingService service = new BookingService(
                bookings,
                mock(RecordServiceClient.class),
                mock(ServiceCenterClient.class),
                mock(TechnicianService.class)
        );

        JwtPrincipal customer = new JwtPrincipal(99L, "alice", UserRole.CUSTOMER);
        assertThrows(AccessDeniedException.class, () -> service.getBookingById(1L, customer));
    }

    @Test
    void getBookingsForCustomerScopesByUserId() {
        BookingRepository bookings = mock(BookingRepository.class);
        when(bookings.findByUserId(99L)).thenReturn(List.of());

        BookingService service = new BookingService(
                bookings,
                mock(RecordServiceClient.class),
                mock(ServiceCenterClient.class),
                mock(TechnicianService.class)
        );

        service.getBookingsForUser(new JwtPrincipal(99L, "alice", UserRole.CUSTOMER));
        verify(bookings).findByUserId(99L);
        verify(bookings, never()).findAll();
    }

    @Test
    void missingBookingThrowsNotFound() {
        BookingRepository bookings = mock(BookingRepository.class);
        when(bookings.findById(404L)).thenReturn(Optional.empty());

        BookingService service = new BookingService(
                bookings,
                mock(RecordServiceClient.class),
                mock(ServiceCenterClient.class),
                mock(TechnicianService.class)
        );

        assertThrows(ResourceNotFoundException.class,
                () -> service.getBookingById(404L, new JwtPrincipal(1L, "admin", UserRole.ADMIN)));
    }
}
