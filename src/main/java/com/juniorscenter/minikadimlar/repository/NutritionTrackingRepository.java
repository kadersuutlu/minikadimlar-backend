package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.NutritionTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface NutritionTrackingRepository extends JpaRepository<NutritionTracking, Long> {

    List<NutritionTracking> findByBabyId(Long babyId);

    List<NutritionTracking> findByBabyIdOrderByStartedAtAsc(Long babyId);

    boolean existsByBabyId(Long babyId);

    List<NutritionTracking> findByBabyIdAndStartedAtBetween(Long babyId, Date startOfDay, Date endOfDay);
}
