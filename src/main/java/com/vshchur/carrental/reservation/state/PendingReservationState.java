package com.vshchur.carrental.reservation.state;

import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PendingReservationState implements ReservationState {
    @Override
    public void confirm(Reservation reservation) {
        Car car = reservation.getCar();
        try {
            car.rent();
            reservation.setStatus(ReservationStatus.CONFIRMED);
        } catch (ResponseStatusException e) {
            if (e.getStatusCode() == HttpStatus.GONE || e.getStatusCode() == HttpStatus.CONFLICT) {
                reservation.setStatus(ReservationStatus.CANCELLED);
            }
            throw e;
        }
    }

    @Override
    public void cancel(Reservation reservation) {
        reservation.getCar().returnCar();
        reservation.setStatus(ReservationStatus.CANCELLED);
    }

    @Override
    public void complete(Reservation reservation) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation is not confirmed yet");
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.PENDING;
    }
}
