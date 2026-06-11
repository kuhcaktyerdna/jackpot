package org.example.jackpot.repository;

import org.example.jackpot.model.JackpotContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JackpotContributionRepository extends JpaRepository<JackpotContribution, Long> {

    Boolean existsByBetIdAndJackpotId(Long betId, Long jackpotId);

    Boolean existsByBetIdAndJackpotIdAndUserId(Long betId, Long jackpotId, UUID userId);

}
