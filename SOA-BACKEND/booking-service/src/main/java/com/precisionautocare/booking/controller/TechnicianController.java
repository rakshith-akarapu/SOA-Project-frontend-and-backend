package com.precisionautocare.booking.controller;

import com.precisionautocare.booking.dto.CreateTechnicianRequest;
import com.precisionautocare.booking.entity.Technician;
import com.precisionautocare.booking.service.TechnicianService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technicians")
public class TechnicianController {

    private final TechnicianService technicianService;

    public TechnicianController(TechnicianService technicianService) {
        this.technicianService = technicianService;
    }

    @PostMapping
    public ResponseEntity<Technician> createTechnician(@Valid @RequestBody CreateTechnicianRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(technicianService.createTechnician(request));
    }

    @GetMapping
    public List<Technician> getAllTechnicians() {
        return technicianService.getAllTechnicians();
    }

    @GetMapping("/service-center/{serviceCenterId}")
    public List<Technician> getAvailableTechniciansByCenter(@PathVariable Long serviceCenterId) {
        return technicianService.getAvailableTechniciansByCenter(serviceCenterId);
    }

    @PutMapping("/{id}/available")
    public Technician markAvailable(@PathVariable Long id) {
        return technicianService.markAvailable(id);
    }

    @PutMapping("/{id}/availability")
    public Technician setAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityRequest request) {
        return technicianService.setAvailability(id, request.available());
    }

    public record AvailabilityRequest(
            @NotNull(message = "Availability is required")
            Boolean available) {
    }
}
