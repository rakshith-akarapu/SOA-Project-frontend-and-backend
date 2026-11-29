package com.precisionautocare.servicecenter.service;

import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.servicecenter.dto.ServiceCenterRequest;
import com.precisionautocare.servicecenter.entity.ServiceCenter;
import com.precisionautocare.servicecenter.repository.ServiceCenterRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceCenterService {

    private final ServiceCenterRepository repository;

    public ServiceCenterService(ServiceCenterRepository repository) {
        this.repository = repository;
    }

    public ServiceCenter createServiceCenter(ServiceCenterRequest request) {
        ServiceCenter center = new ServiceCenter(
                request.name().trim(),
                request.city().trim(),
                request.address().trim()
        );
        center.setActive(request.active() == null || request.active());
        return repository.save(center);
    }

    public List<ServiceCenter> getAllServiceCenters() {
        return repository.findAll();
    }

    public List<ServiceCenter> getActiveServiceCenters() {
        return repository.findByActiveTrue();
    }

    public ServiceCenter getServiceCenterById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service center not found: " + id));
    }

    public List<ServiceCenter> getServiceCentersByCity(String city) {
        return repository.findByCityIgnoreCase(city);
    }

    public ServiceCenter updateServiceCenter(Long id, ServiceCenterRequest request) {
        ServiceCenter existing = getServiceCenterById(id);
        existing.setName(request.name().trim());
        existing.setCity(request.city().trim());
        existing.setAddress(request.address().trim());
        if (request.active() != null) {
            existing.setActive(request.active());
        }
        return repository.save(existing);
    }

    public void deleteServiceCenter(Long id) {
        ServiceCenter existing = getServiceCenterById(id);
        repository.delete(existing);
    }
}
