package org.example.jackpot.controller;

import org.example.jackpot.dto.EvaluateRewardRequest;
import org.example.jackpot.dto.RewardDTO;
import org.example.jackpot.service.JackpotRewardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = JackpotRewardController.class)
@TestPropertySource(properties = "server.servlet.context-path=/api/v1/jackpot")
class JackpotRewardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JackpotRewardService jackpotRewardService;

    @Test
    void evaluateRewardReturnsRewardDto() throws Exception {
        UUID userId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(jackpotRewardService.evaluateReward(any(EvaluateRewardRequest.class)))
                .thenReturn(new RewardDTO(true, new BigDecimal("1500.00")));

        mockMvc.perform(post("/reward/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "betId": 10,
                                  "userId": "%s",
                                  "jackpotId": 1
                                }
                                """.formatted(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.won").value(true))
                .andExpect(jsonPath("$.rewardAmount").value(1500.00));
    }
}
