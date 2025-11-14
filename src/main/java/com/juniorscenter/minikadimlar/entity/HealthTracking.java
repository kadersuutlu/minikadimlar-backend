package com.juniorscenter.minikadimlar.entity;

import com.juniorscenter.minikadimlar.core.entities.BaseEntity;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "health_tracking")
public class HealthTracking extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baby_id", nullable = false)
    private Baby baby;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private HealthCategory category;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "record_time", nullable = false)
    private Date recordTime;

    @Column(name = "notes", length = 200, nullable = false)
    private String notes;

    public HealthTracking() {}

    public HealthTracking(Long id, Baby baby, HealthCategory category, Date recordTime, String notes) {
        this.id = id;
        this.baby = baby;
        this.category = category;
        this.recordTime = recordTime;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Baby getBaby() { return baby; }
    public void setBaby(Baby baby) { this.baby = baby; }

    public HealthCategory getCategory() { return category; }
    public void setCategory(HealthCategory category) { this.category = category; }

    public Date getRecordTime() { return recordTime; }
    public void setRecordTime(Date recordTime) { this.recordTime = recordTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
