package com.vshchur.carrental.reservation.state;

import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;

public interface ReservationState {
    void confirm(Reservation reservation);

    void cancel(Reservation reservation);

    void complete(Reservation reservation);

    ReservationStatus getStatus();
}
