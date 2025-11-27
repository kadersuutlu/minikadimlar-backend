package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.HeadCircumferenceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface HeadCircumferenceRecordRepository extends JpaRepository<HeadCircumferenceRecord, Long> {
    List<HeadCircumferenceRecord> findByBabyId(Long babyId);
    boolean existsByBabyId(Long babyId);
    Optional<HeadCircumferenceRecord> findByBabyIdAndHeadCircumferenceDate(Long babyId, Date headCircumferenceDate);

    List<HeadCircumferenceRecord> findByBabyIdAndHeadCircumferenceDateBetween(Long babyId, Date startOfDay, Date endOfDay);
}
