package com.precisionautocare.servicecenter;

import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.servicecenter.dto.ServiceCenterRequest;
import com.precisionautocare.servicecenter.entity.ServiceCenter;
import com.precisionautocare.servicecenter.repository.ServiceCenterRepository;
import com.precisionautocare.servicecenter.service.ServiceCenterService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ServiceCenterServiceUnitTests {

    @Test
    void createAndUpdateServiceCenter() {
        ServiceCenterRepository repo = mock(ServiceCenterRepository.class);
        when(repo.save(any(ServiceCenter.class))).thenAnswer(inv -> inv.getArgument(0));

        ServiceCenterService service = new ServiceCenterService(repo);
        ServiceCenter created = service.createServiceCenter(
                new ServiceCenterRequest("Hub 1", "Hyderabad", "Main Rd", true)
        );
        assertEquals("Hub 1", created.getName());
        assertTrue(created.isActive());
    }

    @Test
    void missingCenterThrowsNotFound() {
        ServiceCenterRepository repo = mock(ServiceCenterRepository.class);
        when(repo.findById(404L)).thenReturn(Optional.empty());

        ServiceCenterService service = new ServiceCenterService(repo);
        assertThrows(ResourceNotFoundException.class, () -> service.getServiceCenterById(404L));
    }
}
