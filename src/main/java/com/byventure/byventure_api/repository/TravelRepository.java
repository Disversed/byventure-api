package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Travel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TravelRepository extends JpaRepository<Travel, Long> {

    List<Travel> findAllByUser_IdOrderByStartDateDesc(Long userId);

    Optional<Travel> findByIdAndUser_Id(Long id, Long userId);

    Optional<Travel> findFirstByUser_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDesc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    Optional<Travel> findFirstByUser_IdAndStartDateAfterOrderByStartDateAsc(
            Long userId,
            LocalDate startDate
    );

    Optional<Travel> findFirstByUser_IdAndEndDateBeforeOrderByEndDateDesc(
            Long userId,
            LocalDate endDate
    );
}
