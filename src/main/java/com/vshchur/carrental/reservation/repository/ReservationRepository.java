package com.vshchur.carrental.reservation.repository;

import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    List<Reservation> findAllByStatusAndCarReservedUntilBefore(ReservationStatus status, LocalDateTime now);
}
