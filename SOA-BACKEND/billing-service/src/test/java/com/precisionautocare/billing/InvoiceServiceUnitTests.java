package com.precisionautocare.billing;

import com.precisionautocare.billing.entity.Invoice;
import com.precisionautocare.billing.repository.InvoiceRepository;
import com.precisionautocare.billing.service.InvoiceService;
import com.precisionautocare.common.exception.ConflictException;
import com.precisionautocare.common.security.JwtPrincipal;
import com.precisionautocare.common.security.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InvoiceServiceUnitTests {

    @Test
    void markAsPaidUpdatesStatusAndRejectsDoublePay() {
        InvoiceRepository repo = mock(InvoiceRepository.class);
        Invoice invoice = new Invoice(1L, 2L, BigDecimal.valueOf(1500), LocalDate.now(), "UNPAID");
        when(repo.findById(1L)).thenReturn(Optional.of(invoice));
        when(repo.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        InvoiceService service = new InvoiceService(repo);
        Invoice paid = service.markAsPaid(1L);
        assertEquals("PAID", paid.getStatus());

        assertThrows(ConflictException.class, () -> service.markAsPaid(1L));
    }

    @Test
    void customerGetInvoicesScopesToUserIdAndRejectsOthers() {
        InvoiceRepository repo = mock(InvoiceRepository.class);
        Invoice other = new Invoice(1L, 2L, BigDecimal.valueOf(1500), LocalDate.now(), "UNPAID");
        other.setUserId(42L);
        when(repo.findById(1L)).thenReturn(Optional.of(other));

        InvoiceService service = new InvoiceService(repo);
        JwtPrincipal customer = new JwtPrincipal(10L, "alice", UserRole.CUSTOMER);

        service.getInvoicesForUser(customer);
        verify(repo).findByUserId(10L);
        assertThrows(AccessDeniedException.class, () -> service.getInvoiceById(1L, customer));
    }
}
