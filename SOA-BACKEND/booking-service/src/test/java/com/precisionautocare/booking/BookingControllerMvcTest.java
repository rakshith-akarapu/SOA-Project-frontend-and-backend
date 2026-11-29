package com.precisionautocare.booking;

import com.precisionautocare.booking.config.FeignExceptionHandler;
import com.precisionautocare.booking.config.SecurityConfig;
import com.precisionautocare.booking.controller.BookingController;
import com.precisionautocare.booking.controller.TechnicianController;
import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.entity.Technician;
import com.precisionautocare.booking.service.BookingService;
import com.precisionautocare.booking.service.TechnicianService;
import com.precisionautocare.common.CommonSecurityAutoConfiguration;
import com.precisionautocare.common.exception.ConflictException;
import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.common.security.JwtPrincipal;
import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({BookingController.class, TechnicianController.class})
@Import({SecurityConfig.class, CommonSecurityAutoConfiguration.class, FeignExceptionHandler.class})
@TestPropertySource(properties = {
        "security.jwt.secret=test-signing-secret-must-be-at-least-thirty-two-bytes"
})
class BookingControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private TechnicianService technicianService;

    @Test
    void unauthenticatedRequestsReturn401() throws Exception {
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/technicians"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCanCreateBookingAndGets201Or400OnInvalidBody() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        Booking created = new Booking(10L, 5L, LocalDate.now().plusDays(1), "Oil Change", "CONFIRMED");
        created.setServiceCenterId(1L);
        when(bookingService.createBooking(any(), any(JwtPrincipal.class))).thenReturn(created);

        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":5,"serviceDate":"2026-12-01","serviceType":"Oil Change","serviceCenterId":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.userId").value(10));

        // Missing required fields -> 400
        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":5}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void noAvailableTechnicianReturns409Conflict() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        when(bookingService.createBooking(any(), any(JwtPrincipal.class)))
                .thenThrow(new ConflictException("No available technician at the selected service center"));

        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":5,"serviceDate":"2026-12-01","serviceType":"Oil Change","serviceCenterId":1}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void customerCannotAccessOtherUsersBookingOrCreateTechnician() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        when(bookingService.getBookingById(eq(99L), any(JwtPrincipal.class)))
                .thenThrow(new AccessDeniedException("You do not have access to this booking"));

        mockMvc.perform(get("/api/bookings/99")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/technicians")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Tech","specialization":"Engine","serviceCenterId":1}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanUpdateBookingStatusAndCreateTechnician() throws Exception {
        String adminToken = jwtService.generateToken(1L, "admin", UserRole.ADMIN);
        Booking updated = new Booking(10L, 5L, LocalDate.now(), "Oil Change", "COMPLETED");
        when(bookingService.updateStatus(eq(1L), eq("COMPLETED"), any(JwtPrincipal.class))).thenReturn(updated);

        mockMvc.perform(put("/api/bookings/1/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"COMPLETED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        Technician tech = new Technician("Arjun", "Engine", true);
        tech.setServiceCenterId(1L);
        when(technicianService.createTechnician(any())).thenReturn(tech);

        mockMvc.perform(post("/api/technicians")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Arjun","specialization":"Engine","serviceCenterId":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Arjun"));

        when(bookingService.getBookingById(eq(404L), any(JwtPrincipal.class)))
                .thenThrow(new ResourceNotFoundException("Booking not found: 404"));
        mockMvc.perform(get("/api/bookings/404")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }
}
