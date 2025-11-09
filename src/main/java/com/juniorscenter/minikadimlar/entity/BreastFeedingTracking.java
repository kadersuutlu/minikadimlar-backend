package com.juniorscenter.minikadimlar.entity;

import com.juniorscenter.minikadimlar.entity.enums.BreastSide;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "breastfeeding_tracking")
@DiscriminatorValue("BREAST")
public class BreastFeedingTracking extends NutritionTracking {

    @Enumerated(EnumType.STRING)
    @Column(name = "side")
    private BreastSide side;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @PrePersist
    @PreUpdate
    public void calculateDuration() {
        if (this.getStartedAt() != null && this.getEndedAt() != null) {
            long diffMillis = this.getEndedAt().getTime() - this.getStartedAt().getTime();
            if (diffMillis >= 0) {
                this.durationMinutes = (int) (diffMillis / (1000 * 60));
            } else {
                this.durationMinutes = null;
            }
        } else {
            this.durationMinutes = null;
        }
    }

    public BreastFeedingTracking() {
    }

    public BreastFeedingTracking(Baby baby, Date startedAt, Date endedAt, BreastSide side, Integer durationMinutes) {
        super(baby, startedAt, endedAt);
        this.side = side;
        this.durationMinutes = durationMinutes;
    }

    public BreastSide getSide() {
        return side;
    }

    public void setSide(BreastSide side) {
        this.side = side;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
