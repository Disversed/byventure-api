package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByTravel_IdOrderByEventDateAscEventTimeAscIdAsc(Long travelId);

    Optional<Event> findByIdAndTravel_Id(Long id, Long travelId);

    void deleteAllByTravel_Id(Long travelId);
}
