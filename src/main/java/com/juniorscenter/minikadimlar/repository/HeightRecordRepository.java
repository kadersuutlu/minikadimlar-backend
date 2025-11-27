package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.HeightRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface HeightRecordRepository extends JpaRepository<HeightRecord, Long> {
    List<HeightRecord> findByBabyId(Long babyId);
    boolean existsByBabyId(Long babyId);
    Optional<HeightRecord> findByBabyIdAndHeightDate(Long babyId, Date heightDate);

    List<HeightRecord> findByBabyIdAndHeightDateBetween(Long babyId, Date startOfDay, Date endOfDay);
}
