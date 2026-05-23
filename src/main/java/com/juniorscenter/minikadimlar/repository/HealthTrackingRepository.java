package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.HealthTracking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Date;
import java.util.Optional;

@Repository
public interface HealthTrackingRepository extends JpaRepository<HealthTracking, Long> {
    boolean existsByBabyId(Long babyId);

    @Override
    @EntityGraph(attributePaths = {"baby", "category"})
    Optional<HealthTracking> findById(Long id);

    @EntityGraph(attributePaths = {"baby", "category"})
    List<HealthTracking> findByBabyId(Long babyId);

    @EntityGraph(attributePaths = {"baby", "category"})
    List<HealthTracking> findByBabyIdAndCategoryId(Long babyId, Long categoryId);

    @EntityGraph(attributePaths = {"baby", "category"})
    List<HealthTracking> findByBabyIdAndRecordTimeBetween(Long babyId, Date startOfDay, Date endOfDay);
}
