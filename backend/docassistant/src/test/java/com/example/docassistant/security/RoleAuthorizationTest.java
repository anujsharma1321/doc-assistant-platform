package com.example.docassistant.security;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
class RoleAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "COMPANY_ADMIN")
    void companyAdminCanAccessAdminDashboard() throws Exception {

        mockMvc.perform(get("/api/company/admin/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMPANY_MEMBER")
    void companyMemberCannotAccessAdminDashboard() throws Exception {

        mockMvc.perform(get("/api/company/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserCannotAccessAdminDashboard() throws Exception {

        mockMvc.perform(get("/api/company/admin/dashboard"))
                .andExpect(status().isUnauthorized());
    }
}