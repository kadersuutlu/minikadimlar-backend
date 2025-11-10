package com.juniorscenter.minikadimlar.entity;

import com.juniorscenter.minikadimlar.core.entities.BaseEntity;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "weight_tracking")
public class WeightRecord extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baby_id", nullable = false)
    private Baby baby;

    @Column(name = "weight", nullable = false)
    private Double weight;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "weight_date", nullable = false)
    private Date weightDate;

    public WeightRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Baby getBaby() { return baby; }
    public void setBaby(Baby baby) { this.baby = baby; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Date getWeightDate() { return weightDate; }
    public void setWeightDate(Date weightDate) { this.weightDate = weightDate; }
}
