package org.example.jackpot.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.jackpot.dto.CreateContributionRequest;
import org.example.jackpot.event.JackpotEvent;
import org.example.jackpot.exception.EntityNotFoundException;
import org.example.jackpot.kafka.JackpotContributionEventProducer;
import org.example.jackpot.model.Jackpot;
import org.example.jackpot.model.JackpotContribution;
import org.example.jackpot.repository.JackpotContributionRepository;
import org.example.jackpot.repository.JackpotRepository;
import org.example.jackpot.util.ContributionAmountCalculator;
import org.example.jackpot.service.JackpotContributionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class JackpotContributionServiceImpl implements JackpotContributionService {

    private final JackpotContributionEventProducer jackpotContributionEventProducer;
    private final JackpotContributionRepository jackpotContributionRepository;
    private final JackpotRepository jackpotRepository;

    @Override
    public void createContributionAsync(CreateContributionRequest request) {
        final JackpotEvent event = new JackpotEvent(
                request.betId(),
                request.userId(),
                request.jackpotId(),
                request.betAmount()
        );

        jackpotContributionEventProducer.publish(event);
    }

    @Transactional
    @Override
    public void contributeToJackpot(Long betId, UUID userId, Long jackpotId, BigDecimal betAmount) {
        final Jackpot jackpot = jackpotRepository.findByIdForUpdate(jackpotId)
                .orElseThrow(() -> new EntityNotFoundException(Jackpot.class, jackpotId));

        if (jackpotContributionRepository.existsByBetIdAndJackpotId(betId, jackpotId)) {
            return;
        }

        final BigDecimal contributionAmount = ContributionAmountCalculator.calculate(jackpot, betAmount);

        jackpot.setCurrentPoolValue(jackpot.getCurrentPoolValue().add(contributionAmount));
        jackpotRepository.save(jackpot);

        final JackpotContribution contribution = new JackpotContribution();
        contribution.setBetId(betId);
        contribution.setUserId(userId);
        contribution.setJackpotId(jackpotId);
        contribution.setStakeAmount(betAmount);
        contribution.setContributionAmount(contributionAmount);
        contribution.setCurrentJackpotAmount(jackpot.getCurrentPoolValue());

        jackpotContributionRepository.save(contribution);
    }
}
