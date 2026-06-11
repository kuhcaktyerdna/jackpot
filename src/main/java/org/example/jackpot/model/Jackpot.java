package org.example.jackpot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Setter
@Getter
@Entity
@Table(name = "jackpot")
public class Jackpot extends BaseEntity {

    @Column
    private BigDecimal initialPoolValue;
    @Column
    private BigDecimal currentPoolValue;
    @Column
    private BigDecimal contributionPercentage;
    @Enumerated(EnumType.STRING)
    @Column
    private ConfigurationType contributionType;
    @Column
    private Instant createdAt;
    @Column
    private BigDecimal rewardPercentage;
    @Enumerated(EnumType.STRING)
    @Column
    private ConfigurationType rewardType;
    @Column
    private BigDecimal poolLimit;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
        this.currentPoolValue = this.initialPoolValue;
    }

}
