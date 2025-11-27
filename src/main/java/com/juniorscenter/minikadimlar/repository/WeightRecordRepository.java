package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.WeightRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface WeightRecordRepository extends JpaRepository<WeightRecord, Long> {
    List<WeightRecord> findByBabyId(Long babyId);
    boolean existsByBabyId(Long babyId);
    Optional<WeightRecord> findByBabyIdAndWeightDate(Long babyId, Date weightDate);

    List<WeightRecord> findByBabyIdAndWeightDateBetween(Long babyId, Date startOfDay, Date endOfDay);
}
