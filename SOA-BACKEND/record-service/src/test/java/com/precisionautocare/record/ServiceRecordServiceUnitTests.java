package com.precisionautocare.record;

import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.record.client.BillingServiceClient;
import com.precisionautocare.record.dto.InvoiceRequest;
import com.precisionautocare.record.dto.UpdateServiceRecordRequest;
import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.repository.ServiceRecordRepository;
import com.precisionautocare.record.service.ServiceRecordService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ServiceRecordServiceUnitTests {

    @Test
    void createRecordUsesServiceTypePricing() {
        ServiceRecordRepository repo = mock(ServiceRecordRepository.class);
        BillingServiceClient billing = mock(BillingServiceClient.class);
        when(repo.save(any(ServiceRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        ServiceRecordService service = new ServiceRecordService(repo, billing);
        service.createRecord(new ServiceRecord(10L, 20L, LocalDate.now(), "Engine Check", "Arjun"));

        ArgumentCaptor<InvoiceRequest> captor = ArgumentCaptor.forClass(InvoiceRequest.class);
        verify(billing).createInvoice(captor.capture());
        assertEquals(BigDecimal.valueOf(2500), captor.getValue().getAmount());
    }

    @Test
    void missingRecordThrowsNotFound() {
        ServiceRecordRepository repo = mock(ServiceRecordRepository.class);
        when(repo.findById(99L)).thenReturn(Optional.empty());

        ServiceRecordService service = new ServiceRecordService(repo, mock(BillingServiceClient.class));
        assertThrows(ResourceNotFoundException.class, () -> service.getRecordById(99L));
    }

    @Test
    void updateRecordUpdatesFieldsAndPersists() {
        ServiceRecordRepository repo = mock(ServiceRecordRepository.class);
        ServiceRecord existing = new ServiceRecord(10L, 20L, LocalDate.now(), "Oil Change", "Arjun");
        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(any(ServiceRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        ServiceRecordService service = new ServiceRecordService(repo, mock(BillingServiceClient.class));
        ServiceRecord updated = service.updateRecord(
                1L,
                new UpdateServiceRecordRequest(LocalDate.now().plusDays(1), "Brake Inspection", "Priya")
        );

        assertEquals("Brake Inspection", updated.getServiceDetails());
        assertEquals("Priya", updated.getTechnicianName());
    }
}
