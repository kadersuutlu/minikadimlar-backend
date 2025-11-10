package com.juniorscenter.minikadimlar.entity;

import com.juniorscenter.minikadimlar.core.entities.BaseEntity;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "head_circumference_tracking")
public class HeadCircumferenceRecord extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baby_id", nullable = false)
    private Baby baby;

    @Column(name = "head_circumference", nullable = false)
    private Double headCircumference;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "head_circumference_date", nullable = false)
    private Date headCircumferenceDate;

    public HeadCircumferenceRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Baby getBaby() { return baby; }
    public void setBaby(Baby baby) { this.baby = baby; }

    public Double getHeadCircumference() { return headCircumference; }
    public void setHeadCircumference(Double headCircumference) { this.headCircumference = headCircumference; }

    public Date getHeadCircumferenceDate() { return headCircumferenceDate; }
    public void setHeadCircumferenceDate(Date headCircumferenceDate) { this.headCircumferenceDate = headCircumferenceDate; }
}
