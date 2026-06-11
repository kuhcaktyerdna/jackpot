package org.example.jackpot.service;

import org.example.jackpot.dto.EvaluateRewardRequest;
import org.example.jackpot.dto.RewardDTO;

public interface JackpotRewardService {

    RewardDTO evaluateReward(EvaluateRewardRequest request);

}
