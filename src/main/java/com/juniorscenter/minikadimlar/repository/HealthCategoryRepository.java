package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.HealthCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HealthCategoryRepository extends JpaRepository<HealthCategory, Long> {
    Optional<HealthCategory> findByName(String name);
    List<HealthCategory> findAll();
}
