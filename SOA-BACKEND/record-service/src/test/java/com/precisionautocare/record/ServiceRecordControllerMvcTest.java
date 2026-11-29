package com.precisionautocare.record;

import com.precisionautocare.common.CommonSecurityAutoConfiguration;
import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import com.precisionautocare.record.config.FeignExceptionHandler;
import com.precisionautocare.record.config.SecurityConfig;
import com.precisionautocare.record.controller.ServiceRecordController;
import com.precisionautocare.record.dto.CreateServiceRecordRequest;
import com.precisionautocare.record.dto.UpdateServiceRecordRequest;
import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.service.ServiceRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServiceRecordController.class)
@Import({SecurityConfig.class, CommonSecurityAutoConfiguration.class, FeignExceptionHandler.class})
@TestPropertySource(properties = {
        "security.jwt.secret=test-signing-secret-must-be-at-least-thirty-two-bytes"
})
class ServiceRecordControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ServiceRecordService serviceRecordService;

    @Test
    void roleBasedAccessControlIsEnforced() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        String techToken = jwtService.generateToken(2L, "tech", UserRole.TECHNICIAN);
        String adminToken = jwtService.generateToken(1L, "admin", UserRole.ADMIN);

        // Missing token -> 401
        mockMvc.perform(get("/api/records")).andExpect(status().isUnauthorized());

        // Customer cannot list or delete records -> 403
        mockMvc.perform(get("/api/records")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // Technician can list records -> 200
        when(serviceRecordService.getAllRecords()).thenReturn(List.of(
                new ServiceRecord(5L, 1L, LocalDate.now(), "Oil Change", "Arjun")
        ));
        mockMvc.perform(get("/api/records")
                        .header("Authorization", "Bearer " + techToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].serviceDetails").value("Oil Change"));

        // Technician cannot delete records -> 403
        mockMvc.perform(delete("/api/records/1")
                        .header("Authorization", "Bearer " + techToken))
                .andExpect(status().isForbidden());

        // Admin can delete records -> 204
        doNothing().when(serviceRecordService).deleteRecord(1L);
        mockMvc.perform(delete("/api/records/1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void createRecordValidatesBodyAndCustomerFeignPostIsAllowed() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        when(serviceRecordService.createRecord(any(CreateServiceRecordRequest.class)))
                .thenReturn(new ServiceRecord(5L, 1L, LocalDate.now(), "Oil Change", "Arjun"));

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":5,"bookingId":1,"serviceDate":"2026-12-01","serviceDetails":"Oil Change","technicianName":"Arjun"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.technicianName").value("Arjun"));

        // Invalid payload -> 400
        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":5}
                                """))
                .andExpect(status().isBadRequest());

        when(serviceRecordService.getRecordById(404L))
                .thenThrow(new ResourceNotFoundException("Service record not found: 404"));
        mockMvc.perform(get("/api/records/404")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L, "admin", UserRole.ADMIN)))
                .andExpect(status().isNotFound());
    }

    @Test
    void technicianCanUpdateRecordWhileCustomerIsForbidden() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        String techToken = jwtService.generateToken(2L, "tech", UserRole.TECHNICIAN);

        mockMvc.perform(put("/api/records/1")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"serviceDate":"2026-12-05","serviceDetails":"Brake Inspection","technicianName":"Priya"}
                                """))
                .andExpect(status().isForbidden());

        when(serviceRecordService.updateRecord(any(), any(UpdateServiceRecordRequest.class)))
                .thenReturn(new ServiceRecord(5L, 1L, LocalDate.of(2026, 12, 5), "Brake Inspection", "Priya"));
        mockMvc.perform(put("/api/records/1")
                        .header("Authorization", "Bearer " + techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"serviceDate":"2026-12-05","serviceDetails":"Brake Inspection","technicianName":"Priya"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceDetails").value("Brake Inspection"));
    }
}
