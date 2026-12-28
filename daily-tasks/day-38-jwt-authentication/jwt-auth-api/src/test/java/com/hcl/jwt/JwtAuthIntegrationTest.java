package com.hcl.jwt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void fullJwtLifecycleLoginRefreshTamperAndLogout() throws Exception {
        // 1. Login -> receive 5-minute accessToken + refreshToken
        String loginBody = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresInSeconds").value(300))
                .andReturn().getResponse().getContentAsString();

        JsonNode tokens = mapper.readTree(loginBody);
        String accessToken = tokens.get("accessToken").asText();
        String refreshToken = tokens.get("refreshToken").asText();

        // 2. Access protected endpoint with valid Bearer token
        mockMvc.perform(get("/api/v1/books").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestedBy").value("alice"));

        // 3. Tampered token rejected with 401
        String tampered = accessToken.substring(0, accessToken.length() - 4) + "XXXX";
        mockMvc.perform(get("/api/v1/books").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());

        // 4. Refresh flow issues new access token
        String refreshBody = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String newAccess = mapper.readTree(refreshBody).get("accessToken").asText();
        mockMvc.perform(get("/api/v1/books").header("Authorization", "Bearer " + newAccess))
                .andExpect(status().isOk());

        // 5. Logout revokes token -> subsequent request rejected with 401
        mockMvc.perform(post("/auth/logout")
                        .header("Authorization", "Bearer " + newAccess)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/books").header("Authorization", "Bearer " + newAccess))
                .andExpect(status().isUnauthorized());
    }
}
