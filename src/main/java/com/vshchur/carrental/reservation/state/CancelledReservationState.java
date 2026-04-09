package com.vshchur.carrental.reservation.state;

import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CancelledReservationState implements ReservationState {
    @Override
    public void confirm(Reservation reservation) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation is cancelled");
    }

    @Override
    public void cancel(Reservation reservation) {
        // Already canceled
    }

    @Override
    public void complete(Reservation reservation) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation is cancelled");
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.CANCELLED;
    }
}
