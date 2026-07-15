package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.Baby;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BabyRepository extends JpaRepository<Baby, Long> {
    List<Baby> findAllByUserId(Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
    List<Baby> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
