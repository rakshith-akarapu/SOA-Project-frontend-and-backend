package com.precisionautocare.billing;

import com.precisionautocare.billing.entity.Invoice;
import com.precisionautocare.billing.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:billing_test_db;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class InvoiceRepositoryJpaTest {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Test
    void persistsAndQueriesInvoicesByUserIdAndBookingId() {
        Invoice i1 = new Invoice(1L, 101L, BigDecimal.valueOf(1200), LocalDate.now(), "UNPAID");
        i1.setUserId(10L);
        Invoice i2 = new Invoice(2L, 102L, BigDecimal.valueOf(2500), LocalDate.now(), "PAID");
        i2.setUserId(20L);
        invoiceRepository.saveAll(List.of(i1, i2));

        List<Invoice> aliceInvoices = invoiceRepository.findByUserId(10L);
        assertEquals(1, aliceInvoices.size());
        assertEquals(BigDecimal.valueOf(1200), aliceInvoices.get(0).getAmount());

        var byBooking = invoiceRepository.findByBookingId(2L);
        assertTrue(byBooking.isPresent());
        assertEquals(20L, byBooking.get().getUserId());
    }
}
