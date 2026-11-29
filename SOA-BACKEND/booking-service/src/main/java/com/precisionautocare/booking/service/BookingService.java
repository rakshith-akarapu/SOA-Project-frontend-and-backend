package com.precisionautocare.booking.service;

import com.precisionautocare.booking.client.RecordServiceClient;
import com.precisionautocare.booking.client.ServiceCenterClient;
import com.precisionautocare.booking.dto.CreateBookingRequest;
import com.precisionautocare.booking.dto.ServiceCenterResponse;
import com.precisionautocare.booking.dto.ServiceRecordRequest;
import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.entity.Technician;
import com.precisionautocare.booking.repository.BookingRepository;
import com.precisionautocare.common.exception.ConflictException;
import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.common.security.JwtPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class BookingService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "CONFIRMED", "IN_PROGRESS", "COMPLETED", "CANCELLED"
    );

    private final BookingRepository bookingRepository;
    private final RecordServiceClient recordServiceClient;
    private final ServiceCenterClient serviceCenterClient;
    private final TechnicianService technicianService;

    public BookingService(
            BookingRepository bookingRepository,
            RecordServiceClient recordServiceClient,
            ServiceCenterClient serviceCenterClient,
            TechnicianService technicianService) {
        this.bookingRepository = bookingRepository;
        this.recordServiceClient = recordServiceClient;
        this.serviceCenterClient = serviceCenterClient;
        this.technicianService = technicianService;
    }

    @Transactional
    public Booking createBooking(CreateBookingRequest request, JwtPrincipal principal) {
        Long effectiveUserId = resolveUserId(request, principal);

        ServiceCenterResponse center = serviceCenterClient.getServiceCenterById(request.serviceCenterId());
        if (center == null || !center.isActive()) {
            throw new IllegalArgumentException("Selected service center is not active");
        }

        Technician assignedTechnician = technicianService
                .findAvailableTechnician(request.serviceCenterId())
                .orElseThrow(() -> new ConflictException("No available technician at the selected service center"));
        technicianService.markUnavailable(assignedTechnician.getId());

        Booking booking = new Booking();
        booking.setUserId(effectiveUserId);
        booking.setVehicleId(request.vehicleId());
        booking.setServiceDate(request.serviceDate());
        booking.setServiceType(request.serviceType().trim());
        booking.setServiceCenterId(request.serviceCenterId());
        booking.setAssignedTechnicianId(assignedTechnician.getId());
        booking.setAssignedTechnicianName(assignedTechnician.getName());
        booking.setStatus("CONFIRMED");

        Booking savedBooking = bookingRepository.save(booking);

        ServiceRecordRequest recordRequest = new ServiceRecordRequest(
                savedBooking.getUserId(),
                savedBooking.getVehicleId(),
                savedBooking.getId(),
                savedBooking.getServiceDate(),
                savedBooking.getServiceType(),
                assignedTechnician.getName()
        );
        recordServiceClient.createRecord(recordRequest);

        return savedBooking;
    }

    public List<Booking> getBookingsForUser(JwtPrincipal principal) {
        if (principal.isCustomer()) {
            if (principal.userId() == null) {
                throw new AccessDeniedException("Customer user ID is missing from token");
            }
            return bookingRepository.findByUserId(principal.userId());
        }
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id, JwtPrincipal principal) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
        enforceOwnership(booking, principal);
        return booking;
    }

    @Transactional
    public Booking updateStatus(Long id, String rawStatus, JwtPrincipal principal) {
        if (principal.isCustomer()) {
            throw new AccessDeniedException("Customers cannot update booking status directly");
        }
        String nextStatus = rawStatus.trim().toUpperCase(Locale.ROOT);
        if (!VALID_STATUSES.contains(nextStatus)) {
            throw new IllegalArgumentException("Invalid booking status: " + rawStatus);
        }

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
        booking.setStatus(nextStatus);
        Booking saved = bookingRepository.save(booking);

        if (("COMPLETED".equals(nextStatus) || "CANCELLED".equals(nextStatus))
                && booking.getAssignedTechnicianId() != null) {
            technicianService.markAvailable(booking.getAssignedTechnicianId());
        }
        return saved;
    }

    @Transactional
    public void deleteBooking(Long id, JwtPrincipal principal) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
        enforceOwnership(booking, principal);

        if (booking.getAssignedTechnicianId() != null
                && !"COMPLETED".equals(booking.getStatus())
                && !"CANCELLED".equals(booking.getStatus())) {
            technicianService.markAvailable(booking.getAssignedTechnicianId());
        }
        bookingRepository.delete(booking);
    }

    private Long resolveUserId(CreateBookingRequest request, JwtPrincipal principal) {
        if (principal.isCustomer()) {
            if (principal.userId() == null) {
                throw new AccessDeniedException("Customer user ID is missing from token");
            }
            return principal.userId();
        }
        if (request.userId() != null) {
            return request.userId();
        }
        if (principal.userId() != null) {
            return principal.userId();
        }
        throw new IllegalArgumentException("User ID is required");
    }

    private void enforceOwnership(Booking booking, JwtPrincipal principal) {
        if (principal.isCustomer()
                && (principal.userId() == null || !principal.userId().equals(booking.getUserId()))) {
            throw new AccessDeniedException("You do not have access to this booking");
        }
    }
}
