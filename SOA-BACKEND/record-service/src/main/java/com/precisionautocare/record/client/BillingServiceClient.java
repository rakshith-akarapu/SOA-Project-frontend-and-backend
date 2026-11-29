package com.precisionautocare.record.client;

import com.precisionautocare.record.dto.InvoiceRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "billing-service", url = "${BILLING_SERVICE_URL:}", path = "/api/billing")
public interface BillingServiceClient {

    @PostMapping
    void createInvoice(@RequestBody InvoiceRequest request);
}
