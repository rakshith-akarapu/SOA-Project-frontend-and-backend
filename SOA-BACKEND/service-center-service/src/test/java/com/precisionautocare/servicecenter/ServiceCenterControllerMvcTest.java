package com.precisionautocare.servicecenter;

import com.precisionautocare.common.CommonSecurityAutoConfiguration;
import com.precisionautocare.common.exception.ResourceNotFoundException;
import com.precisionautocare.common.security.JwtService;
import com.precisionautocare.common.security.UserRole;
import com.precisionautocare.servicecenter.config.SecurityConfig;
import com.precisionautocare.servicecenter.controller.ServiceCenterController;
import com.precisionautocare.servicecenter.dto.ServiceCenterRequest;
import com.precisionautocare.servicecenter.entity.ServiceCenter;
import com.precisionautocare.servicecenter.service.ServiceCenterService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServiceCenterController.class)
@Import({SecurityConfig.class, CommonSecurityAutoConfiguration.class})
@TestPropertySource(properties = {
        "security.jwt.secret=test-signing-secret-must-be-at-least-thirty-two-bytes"
})
class ServiceCenterControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ServiceCenterService serviceCenterService;

    @Test
    void authenticatedUsersCanReadWhileOnlyAdminCanMutate() throws Exception {
        String customerToken = jwtService.generateToken(10L, "alice", UserRole.CUSTOMER);
        String adminToken = jwtService.generateToken(1L, "admin", UserRole.ADMIN);

        mockMvc.perform(get("/api/service-centers")).andExpect(status().isUnauthorized());

        when(serviceCenterService.getAllServiceCenters())
                .thenReturn(List.of(new ServiceCenter("Hub 1", "Hyderabad", "Main Rd")));
        mockMvc.perform(get("/api/service-centers").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Hub 1"));

        mockMvc.perform(post("/api/service-centers")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Hub 2","city":"Guntur","address":"Ring Rd"}
                                """))
                .andExpect(status().isForbidden());

        when(serviceCenterService.createServiceCenter(any(ServiceCenterRequest.class)))
                .thenReturn(new ServiceCenter("Hub 2", "Guntur", "Ring Rd"));
        mockMvc.perform(post("/api/service-centers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Hub 2","city":"Guntur","address":"Ring Rd"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.city").value("Guntur"));

        // Validation error -> 400
        mockMvc.perform(post("/api/service-centers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","city":"","address":""}
                                """))
                .andExpect(status().isBadRequest());

        // Not found -> 404
        when(serviceCenterService.getServiceCenterById(404L))
                .thenThrow(new ResourceNotFoundException("Service center not found: 404"));
        mockMvc.perform(get("/api/service-centers/404")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isNotFound());
    }
}
