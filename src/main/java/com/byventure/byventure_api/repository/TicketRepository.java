package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByTravel_IdOrderByTicketDateAscFromTimeAscIdAsc(Long travelId);

    Optional<Ticket> findByIdAndTravel_Id(Long id, Long travelId);

    boolean existsByTravel_IdAndCategory_Id(Long travelId, Integer categoryId);

    void deleteAllByTravel_Id(Long travelId);
}
