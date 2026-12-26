package com.foodshare;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodshare.dto.LoginRequest;
import com.foodshare.dto.RegisterRequest;
import com.foodshare.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
public class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testLoginSuccessWithDemoUser() throws Exception {
        LoginRequest req = new LoginRequest("donor@demo.com", "Password123!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("donor@demo.com"))
                .andExpect(jsonPath("$.role").value("ROLE_DONOR"));
    }

    @Test
    public void testLoginFailureWithInvalidPassword() throws Exception {
        LoginRequest req = new LoginRequest("donor@demo.com", "WrongPassword!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    public void testRegisterNewUser() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("newvolunteer@demo.com");
        req.setPassword("Password123!");
        req.setFullName("Test Volunteer");
        req.setRole(Role.ROLE_VOLUNTEER);
        req.setPhone("+91-9988776655");
        req.setAddress("Bangalore");
        req.setLatitude(12.97);
        req.setLongitude(77.59);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("newvolunteer@demo.com"))
                .andExpect(jsonPath("$.role").value("ROLE_VOLUNTEER"));
    }
}
