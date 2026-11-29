package com.precisionautocare.booking;

import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.entity.Technician;
import com.precisionautocare.booking.repository.BookingRepository;
import com.precisionautocare.booking.repository.TechnicianRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:booking_test_db;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class BookingRepositoryJpaTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TechnicianRepository technicianRepository;

    @Test
    void persistsAndQueriesBookingsByUserIdAndAvailableTechnician() {
        Booking b1 = new Booking(10L, 101L, LocalDate.now().plusDays(1), "Oil Change", "CONFIRMED");
        b1.setServiceCenterId(1L);
        Booking b2 = new Booking(20L, 102L, LocalDate.now().plusDays(2), "Engine Check", "CONFIRMED");
        b2.setServiceCenterId(1L);
        bookingRepository.saveAll(List.of(b1, b2));

        List<Booking> aliceBookings = bookingRepository.findByUserId(10L);
        assertEquals(1, aliceBookings.size());
        assertEquals(101L, aliceBookings.get(0).getVehicleId());

        Technician tech = new Technician("Arjun", "Engine", true);
        tech.setServiceCenterId(1L);
        technicianRepository.save(tech);

        var found = technicianRepository.findFirstByServiceCenterIdAndAvailableTrueOrderByIdAsc(1L);
        assertTrue(found.isPresent());
        assertEquals("Arjun", found.get().getName());
    }
}
