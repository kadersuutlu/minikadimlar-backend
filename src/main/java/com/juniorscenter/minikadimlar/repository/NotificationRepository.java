package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop50ByUser_IdOrderByIdDesc(Long userId);

    List<Notification> findTop50ByUser_IdAndReadFalseOrderByIdDesc(Long userId);
}
