package com.juniorscenter.minikadimlar.entity;

import com.juniorscenter.minikadimlar.core.entities.BaseEntity;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "height_tracking")
public class HeightRecord extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baby_id", nullable = false)
    private Baby baby;

    @Column(name = "height", nullable = false)
    private Double height;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "height_date", nullable = false)
    private Date heightDate;

    public HeightRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Baby getBaby() { return baby; }
    public void setBaby(Baby baby) { this.baby = baby; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public Date getHeightDate() { return heightDate; }
    public void setHeightDate(Date heightDate) { this.heightDate = heightDate; }
}
