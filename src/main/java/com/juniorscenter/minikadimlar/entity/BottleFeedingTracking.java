package com.juniorscenter.minikadimlar.entity;

import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "bottlefeeding_tracking")
@DiscriminatorValue("BOTTLE")
public class BottleFeedingTracking extends NutritionTracking {

    @Column(name = "amount_ml", nullable = false)
    private Integer amountMl;

    public BottleFeedingTracking() {
    }

    public BottleFeedingTracking(Baby baby, Date startedAt, Date endedAt, Integer amountMl) {
        super(baby, startedAt, endedAt);
        this.amountMl = amountMl;
    }

    public Integer getAmountMl() {
        return amountMl;
    }

    public void setAmountMl(Integer amountMl) {
        this.amountMl = amountMl;
    }
}
