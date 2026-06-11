package org.example.jackpot.controller;

import lombok.RequiredArgsConstructor;
import org.example.jackpot.dto.EvaluateRewardRequest;
import org.example.jackpot.dto.RewardDTO;
import org.example.jackpot.service.JackpotRewardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RequiredArgsConstructor
@RestController
@RequestMapping("/reward")
public class JackpotRewardController {

    private final JackpotRewardService jackpotRewardService;

    @PostMapping(path = {"/evaluate", "/evaluate/"})
    public ResponseEntity<RewardDTO> evaluateReward(@Valid @RequestBody EvaluateRewardRequest request) {
        return ResponseEntity.ok(jackpotRewardService.evaluateReward(request));
    }
}
