package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.Content;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentRepository extends JpaRepository<Content, Long> {

    List<Content> findByContentAudience(ContentAudience contentAudience);
}
