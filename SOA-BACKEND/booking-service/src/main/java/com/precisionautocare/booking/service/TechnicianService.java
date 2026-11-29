package com.precisionautocare.booking.service;

import com.precisionautocare.booking.dto.CreateTechnicianRequest;
import com.precisionautocare.booking.entity.Technician;
import com.precisionautocare.booking.repository.TechnicianRepository;
import com.precisionautocare.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TechnicianService {

    private final TechnicianRepository technicianRepository;

    public TechnicianService(TechnicianRepository technicianRepository) {
        this.technicianRepository = technicianRepository;
    }

    public Technician createTechnician(CreateTechnicianRequest request) {
        Technician technician = new Technician();
        technician.setName(request.name().trim());
        technician.setSpecialization(request.specialization().trim());
        technician.setServiceCenterId(request.serviceCenterId());
        technician.setAvailable(request.available() == null || request.available());
        return technicianRepository.save(technician);
    }

    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }

    public List<Technician> getAvailableTechniciansByCenter(Long serviceCenterId) {
        return technicianRepository.findByServiceCenterIdAndAvailableTrue(serviceCenterId);
    }

    @Transactional
    public Optional<Technician> findAvailableTechnician(Long serviceCenterId) {
        return technicianRepository.findFirstByServiceCenterIdAndAvailableTrueOrderByIdAsc(serviceCenterId);
    }

    public Technician markUnavailable(Long technicianId) {
        return setAvailability(technicianId, false);
    }

    public Technician markAvailable(Long technicianId) {
        return setAvailability(technicianId, true);
    }

    public Technician setAvailability(Long technicianId, boolean available) {
        Technician technician = technicianRepository
                .findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found: " + technicianId));

        technician.setAvailable(available);
        return technicianRepository.save(technician);
    }
}
