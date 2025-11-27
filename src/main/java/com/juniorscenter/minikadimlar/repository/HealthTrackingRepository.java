package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.HealthTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Date;

@Repository
public interface HealthTrackingRepository extends JpaRepository<HealthTracking, Long> {
    boolean existsByBabyId(Long babyId);
    List<HealthTracking> findByBabyId(Long babyId);
    List<HealthTracking> findByBabyIdAndCategoryId(Long babyId, Long categoryId);

    List<HealthTracking> findByBabyIdAndRecordTimeBetween(Long babyId, Date startOfDay, Date endOfDay);
}
