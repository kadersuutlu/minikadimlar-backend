package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.DiaperTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface DiaperTrackingRepository extends JpaRepository<DiaperTracking, Long> {
    List<DiaperTracking> findByBabyId(Long babId);
    boolean existsByBabyId(Long babyId);

    List<DiaperTracking> findByBabyIdAndDate(Long babyId, Date date);
    List<DiaperTracking> findByBabyIdAndDateBetween(Long babyId, Date start, Date end);
}
