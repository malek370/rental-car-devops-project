package com.example.carrental.repository;

import com.example.carrental.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.car.id = :carId " +
            "AND r.status <> 'CANCELLED' " +
            "AND ((r.startDate <= :endDate) AND (r.endDate >= :startDate))")
    List<Reservation> findOverlappingReservations(@Param("carId") Long carId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
