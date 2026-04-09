package com.vshchur.carrental.reservation.state;

import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CompletedReservationState implements ReservationState {
    @Override
    public void confirm(Reservation reservation) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation is already completed");
    }

    @Override
    public void cancel(Reservation reservation) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation is already completed");
    }

    @Override
    public void complete(Reservation reservation) {
        // Already completed
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.COMPLETED;
    }
}
