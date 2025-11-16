package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.ReadingList;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReadingListRepository extends JpaRepository<ReadingList, Long> {

    boolean existsByUserIdAndContentId(Long userId, Long contentId);

    Optional<ReadingList> findByUserIdAndContentId(Long userId, Long contentId);

    List<ReadingList> findByUserIdAndContentContentAudience(Long userId, ContentAudience contentAudience);
}
