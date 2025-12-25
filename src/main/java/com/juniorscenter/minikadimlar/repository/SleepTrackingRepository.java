package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.SleepTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface SleepTrackingRepository extends JpaRepository<SleepTracking, Long> {
    List<SleepTracking> findByBabyId(Long babyId);
    boolean existsByBabyId(Long babyId);

    List<SleepTracking> findByBabyIdAndStartedAtBetween(Long babyId, Date startOfDay, Date endOfDay);

    boolean existsByBabyIdAndEndedAtIsNull(Long babyId);


}
