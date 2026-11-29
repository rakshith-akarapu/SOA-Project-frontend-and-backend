package com.precisionautocare.record.service;

import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.record.client.BillingServiceClient;
import com.precisionautocare.record.dto.CreateServiceRecordRequest;
import com.precisionautocare.record.dto.InvoiceRequest;
import com.precisionautocare.record.dto.UpdateServiceRecordRequest;
import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.repository.ServiceRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ServiceRecordService {

    private static final BigDecimal DEFAULT_AMOUNT = BigDecimal.valueOf(1500);
    private static final Map<String, BigDecimal> SERVICE_PRICES = Map.of(
            "general service", BigDecimal.valueOf(1500),
            "oil change", BigDecimal.valueOf(1200),
            "brake inspection", BigDecimal.valueOf(1800),
            "engine check", BigDecimal.valueOf(2500),
            "tire rotation", BigDecimal.valueOf(900),
            "ac inspection", BigDecimal.valueOf(1600)
    );

    private final ServiceRecordRepository serviceRecordRepository;
    private final BillingServiceClient billingServiceClient;

    public ServiceRecordService(
            ServiceRecordRepository serviceRecordRepository,
            BillingServiceClient billingServiceClient) {
        this.serviceRecordRepository = serviceRecordRepository;
        this.billingServiceClient = billingServiceClient;
    }

    @Transactional
    public ServiceRecord createRecord(CreateServiceRecordRequest request) {
        ServiceRecord record = new ServiceRecord(
                request.vehicleId(),
                request.bookingId(),
                request.serviceDate(),
                request.serviceDetails().trim(),
                request.technicianName().trim()
        );
        record.setUserId(request.userId());
        return createRecord(record);
    }

    @Transactional
    public ServiceRecord createRecord(ServiceRecord record) {
        ServiceRecord savedRecord = serviceRecordRepository.save(record);

        BigDecimal amount = resolvePrice(savedRecord.getServiceDetails());
        InvoiceRequest invoiceRequest = new InvoiceRequest(
                savedRecord.getUserId(),
                savedRecord.getBookingId(),
                savedRecord.getVehicleId(),
                amount
        );

        billingServiceClient.createInvoice(invoiceRequest);
        return savedRecord;
    }

    public List<ServiceRecord> getAllRecords() {
        return serviceRecordRepository.findAll();
    }

    public ServiceRecord getRecordById(Long id) {
        return serviceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service record not found: " + id));
    }

    public ServiceRecord updateRecord(Long id, UpdateServiceRecordRequest request) {
        ServiceRecord existing = getRecordById(id);
        existing.setServiceDate(request.serviceDate());
        existing.setServiceDetails(request.serviceDetails().trim());
        existing.setTechnicianName(request.technicianName().trim());
        return serviceRecordRepository.save(existing);
    }

    public void deleteRecord(Long id) {
        ServiceRecord existing = getRecordById(id);
        serviceRecordRepository.delete(existing);
    }

    private BigDecimal resolvePrice(String serviceDetails) {
        if (serviceDetails == null) {
            return DEFAULT_AMOUNT;
        }
        return SERVICE_PRICES.getOrDefault(
                serviceDetails.trim().toLowerCase(Locale.ROOT),
                DEFAULT_AMOUNT
        );
    }
}
