package org.example.jackpot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "jackpot_reward",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reward_bet_jackpot",
                columnNames = {"bet_id", "jackpot_id"}
        )
)
public class JackpotReward extends BaseEntity {

    @Column
    private Long betId;
    @Column
    private UUID userId;
    @Column
    private Long jackpotId;
    @Column
    private BigDecimal rewardAmount;
    @Column
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }

}
