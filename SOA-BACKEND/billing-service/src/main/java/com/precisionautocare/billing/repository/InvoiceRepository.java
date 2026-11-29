package com.precisionautocare.billing.repository;

import com.precisionautocare.billing.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByUserId(Long userId);
    Optional<Invoice> findByBookingId(Long bookingId);
}
