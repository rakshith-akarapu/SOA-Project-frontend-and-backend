package com.precisionautocare.servicecenter.controller;

import com.precisionautocare.servicecenter.dto.ServiceCenterRequest;
import com.precisionautocare.servicecenter.entity.ServiceCenter;
import com.precisionautocare.servicecenter.service.ServiceCenterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-centers")
public class ServiceCenterController {

    private final ServiceCenterService service;

    public ServiceCenterController(ServiceCenterService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ServiceCenter> createServiceCenter(@Valid @RequestBody ServiceCenterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createServiceCenter(request));
    }

    @GetMapping
    public List<ServiceCenter> getAllServiceCenters() {
        return service.getAllServiceCenters();
    }

    @GetMapping("/active")
    public List<ServiceCenter> getActiveServiceCenters() {
        return service.getActiveServiceCenters();
    }

    @GetMapping("/{id}")
    public ServiceCenter getServiceCenterById(@PathVariable Long id) {
        return service.getServiceCenterById(id);
    }

    @GetMapping("/city/{city}")
    public List<ServiceCenter> getServiceCentersByCity(@PathVariable String city) {
        return service.getServiceCentersByCity(city);
    }

    @PutMapping("/{id}")
    public ServiceCenter updateServiceCenter(
            @PathVariable Long id,
            @Valid @RequestBody ServiceCenterRequest request) {
        return service.updateServiceCenter(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServiceCenter(@PathVariable Long id) {
        service.deleteServiceCenter(id);
        return ResponseEntity.noContent().build();
    }
}
