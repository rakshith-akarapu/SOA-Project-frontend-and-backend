package com.precisionautocare.record.controller;

import com.precisionautocare.record.dto.CreateServiceRecordRequest;
import com.precisionautocare.record.dto.UpdateServiceRecordRequest;
import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.service.ServiceRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class ServiceRecordController {

    private final ServiceRecordService serviceRecordService;

    public ServiceRecordController(ServiceRecordService serviceRecordService) {
        this.serviceRecordService = serviceRecordService;
    }

    @PostMapping
    public ResponseEntity<ServiceRecord> createRecord(@Valid @RequestBody CreateServiceRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(serviceRecordService.createRecord(request));
    }

    @GetMapping
    public ResponseEntity<List<ServiceRecord>> getAllRecords() {
        return ResponseEntity.ok(serviceRecordService.getAllRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRecord> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceRecordService.getRecordById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceRecord> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody UpdateServiceRecordRequest request) {
        return ResponseEntity.ok(serviceRecordService.updateRecord(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        serviceRecordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
