
package com.precisionautocare.booking.client;

import com.precisionautocare.booking.dto.ServiceCenterResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-center-service", url = "${SERVICE_CENTER_SERVICE_URL:}")
public interface ServiceCenterClient {

    @GetMapping("/api/service-centers/{id}")
    ServiceCenterResponse getServiceCenterById(
            @PathVariable("id") Long id);
}
