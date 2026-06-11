package org.example.jackpot.controller;

import org.example.jackpot.dto.CreateContributionRequest;
import org.example.jackpot.service.JackpotContributionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = JackpotContributionController.class)
@TestPropertySource(properties = "server.servlet.context-path=/api/v1/jackpot")
class JackpotContributionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JackpotContributionService jackpotContributionService;

    @Test
    void createContributionReturnsAccepted() throws Exception {
        UUID userId = UUID.fromString("11111111-1111-1111-1111-111111111111");

        mockMvc.perform(post("/contribution")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "betId": 1,
                                  "userId": "%s",
                                  "jackpotId": 2,
                                  "betAmount": 10.50
                                }
                                """.formatted(userId)))
                .andExpect(status().isAccepted());

        verify(jackpotContributionService).createContributionAsync(any(CreateContributionRequest.class));
    }

    @Test
    void createContributionRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/contribution")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "betId": -1,
                                  "userId": "invalid-uuid",
                                  "jackpotId": 2,
                                  "betAmount": 0
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
