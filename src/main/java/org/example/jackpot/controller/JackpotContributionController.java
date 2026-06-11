package org.example.jackpot.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.jackpot.dto.CreateContributionRequest;
import org.example.jackpot.service.JackpotContributionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/contribution")
public class JackpotContributionController {

    private final JackpotContributionService jackpotContributionService;

    @PostMapping(path = {"", "/"})
    public ResponseEntity<Void> createContribution(@Valid @RequestBody CreateContributionRequest request) {
        jackpotContributionService.createContributionAsync(request);
        return ResponseEntity.accepted().build();
    }

}
