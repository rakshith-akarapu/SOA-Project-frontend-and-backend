package com.precisionautocare.billing;

import com.precisionautocare.billing.config.SecurityConfig;
import com.precisionautocare.billing.controller.InvoiceController;
import com.precisionautocare.billing.dto.CreateInvoiceRequest;
import com.precisionautocare.billing.entity.Invoice;
import com.precisionautocare.billing.service.InvoiceService;
import com.precisionautocare.common.CommonSecurityAutoConfiguration;
import com.precisionautocare.common.exception.ConflictException;
import com.precisionautocare.common.security.JwtPrincipal;
import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InvoiceController.class)
@Import({SecurityConfig.class, CommonSecurityAutoConfiguration.class})
@TestPropertySource(properties = {
        "security.jwt.secret=test-signing-secret-must-be-at-least-thirty-two-bytes"
})
class InvoiceControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private InvoiceService invoiceService;

    @Test
    void customerCanGetOwnInvoicesAndIsForbiddenFromOthersOrPaying() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        String techToken = jwtService.generateToken(2L, "tech", UserRole.TECHNICIAN);

        mockMvc.perform(get("/api/billing")).andExpect(status().isUnauthorized());

        Invoice ownInvoice = new Invoice(1L, 5L, BigDecimal.valueOf(1200), LocalDate.now(), "UNPAID");
        ownInvoice.setUserId(10L);
        when(invoiceService.getInvoicesForUser(any(JwtPrincipal.class))).thenReturn(List.of(ownInvoice));
        when(invoiceService.getInvoiceById(eq(1L), any(JwtPrincipal.class))).thenReturn(ownInvoice);
        when(invoiceService.getInvoiceByBookingId(eq(1L), any(JwtPrincipal.class))).thenReturn(ownInvoice);
        when(invoiceService.getInvoiceById(eq(99L), any(JwtPrincipal.class)))
                .thenThrow(new AccessDeniedException("You do not have access to this invoice"));

        mockMvc.perform(get("/api/billing").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(10));

        mockMvc.perform(get("/api/billing/1").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1));

        mockMvc.perform(get("/api/billing/booking/1").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(1200));

        mockMvc.perform(get("/api/billing/99").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/billing/1/pay").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/billing/1/pay").header("Authorization", "Bearer " + techToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListAndPayInvoices() throws Exception {
        String adminToken = jwtService.generateToken(1L, "admin", UserRole.ADMIN);

        when(invoiceService.getInvoicesForUser(any(JwtPrincipal.class))).thenReturn(List.of(
                new Invoice(1L, 5L, BigDecimal.valueOf(1200), LocalDate.now(), "UNPAID")
        ));
        mockMvc.perform(get("/api/billing").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("UNPAID"));

        when(invoiceService.markAsPaid(1L))
                .thenReturn(new Invoice(1L, 5L, BigDecimal.valueOf(1200), LocalDate.now(), "PAID"));
        mockMvc.perform(put("/api/billing/1/pay").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        when(invoiceService.markAsPaid(2L))
                .thenThrow(new ConflictException("Invoice is already marked as PAID"));
        mockMvc.perform(put("/api/billing/2/pay").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());
    }

    @Test
    void createInvoiceValidatesPayload() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        when(invoiceService.createInvoice(any(CreateInvoiceRequest.class), any()))
                .thenReturn(new Invoice(1L, 5L, BigDecimal.valueOf(1200), LocalDate.now(), "UNPAID"));

        mockMvc.perform(post("/api/billing")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookingId":1,"vehicleId":5,"amount":1200}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("UNPAID"));

        mockMvc.perform(post("/api/billing")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookingId":1,"vehicleId":5,"amount":0}
                                """))
                .andExpect(status().isBadRequest());
    }
}
