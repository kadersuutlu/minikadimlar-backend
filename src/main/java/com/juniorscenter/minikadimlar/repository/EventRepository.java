package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.Event;
import com.juniorscenter.minikadimlar.entity.enums.EventType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByBabyIdAndEventType(Long babyId, EventType eventType);
    boolean existsByIdAndBabyId(Long id, Long babyId);

    List<Event> findByBabyIdAndDate(Long babyId, Date date);

    List<Event> findByBabyIdAndEventTypeAndDate(Long babyId, EventType eventType, Date date);

    List<Event> findByBabyIdAndDateBetween(Long babyId, Date startOfDay, Date endOfDay);

    List<Event> findByBabyIdAndEventTypeAndDateBetween(Long babyId, EventType eventType, Date startOfDay, Date endOfDay);

    @EntityGraph(attributePaths = {"baby", "baby.user"})
    List<Event> findByDateBetweenAndEventTypeIn(Date from, Date to, List<EventType> eventTypes);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END " +
            "FROM Event e " +
            "WHERE e.baby.id = :babyId " +
            "AND e.date = :date " +
            "AND e.id != COALESCE(:excludeId, -1)")
    boolean existsByBabyIdAndDate(
            @Param("babyId") Long babyId,
            @Param("date") Date date,
            @Param("excludeId") Long excludeId
    );
}
