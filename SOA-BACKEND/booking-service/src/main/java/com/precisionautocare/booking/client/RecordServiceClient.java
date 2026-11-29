package com.precisionautocare.booking.client;

import com.precisionautocare.booking.dto.ServiceRecordRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "record-service", url = "${RECORD_SERVICE_URL:}", path = "/api/records")
public interface RecordServiceClient {

    @PostMapping
    void createRecord(@RequestBody ServiceRecordRequest request);
}
