package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.FirstMomentTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FirstMomentTrackingRepository extends JpaRepository<FirstMomentTracking, Long> {

    List<FirstMomentTracking> findByBabyIdOrderByDateDesc(Long babyId);

    List<FirstMomentTracking> findByBabyIdAndDateOrderByDateDesc(Long babyId, LocalDate date);
}
