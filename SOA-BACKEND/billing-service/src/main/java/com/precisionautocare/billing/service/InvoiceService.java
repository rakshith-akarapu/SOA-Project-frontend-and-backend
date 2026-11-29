package com.precisionautocare.billing.service;

import com.precisionautocare.billing.dto.CreateInvoiceRequest;
import com.precisionautocare.billing.entity.Invoice;
import com.precisionautocare.billing.repository.InvoiceRepository;
import com.precisionautocare.common.exception.ConflictException;
import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.common.security.JwtPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public Invoice createInvoice(CreateInvoiceRequest request) {
        return createInvoice(request, null);
    }

    public Invoice createInvoice(CreateInvoiceRequest request, JwtPrincipal principal) {
        Invoice invoice = new Invoice();
        Long effectiveUserId = request.userId() != null
                ? request.userId()
                : (principal != null ? principal.userId() : null);
        invoice.setUserId(effectiveUserId);
        invoice.setBookingId(request.bookingId());
        invoice.setVehicleId(request.vehicleId());
        invoice.setAmount(request.amount());
        return createInvoice(invoice);
    }

    public Invoice createInvoice(Invoice invoice) {
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setStatus("UNPAID");
        return invoiceRepository.save(invoice);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public List<Invoice> getInvoicesForUser(JwtPrincipal principal) {
        if (principal != null && principal.isCustomer()) {
            if (principal.userId() == null) {
                throw new AccessDeniedException("Customer user ID is missing from token");
            }
            return invoiceRepository.findByUserId(principal.userId());
        }
        return invoiceRepository.findAll();
    }

    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
    }

    public Invoice getInvoiceById(Long id, JwtPrincipal principal) {
        Invoice invoice = getInvoiceById(id);
        enforceOwnership(invoice, principal);
        return invoice;
    }

    public Invoice getInvoiceByBookingId(Long bookingId, JwtPrincipal principal) {
        Invoice invoice = invoiceRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for booking: " + bookingId));
        enforceOwnership(invoice, principal);
        return invoice;
    }

    public Invoice markAsPaid(Long id) {
        Invoice invoice = getInvoiceById(id);
        if ("PAID".equals(invoice.getStatus())) {
            throw new ConflictException("Invoice is already marked as PAID");
        }
        invoice.setStatus("PAID");
        return invoiceRepository.save(invoice);
    }

    public void deleteInvoice(Long id) {
        Invoice existing = getInvoiceById(id);
        invoiceRepository.delete(existing);
    }

    private void enforceOwnership(Invoice invoice, JwtPrincipal principal) {
        if (principal != null && principal.isCustomer()
                && (principal.userId() == null || !principal.userId().equals(invoice.getUserId()))) {
            throw new AccessDeniedException("You do not have access to this invoice");
        }
    }
}
