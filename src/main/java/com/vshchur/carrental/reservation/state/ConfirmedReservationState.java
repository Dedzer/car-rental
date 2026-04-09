package com.vshchur.carrental.reservation.state;

import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ConfirmedReservationState implements ReservationState {
    @Override
    public void confirm(Reservation reservation) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reservation is already confirmed");
    }

    @Override
    public void cancel(Reservation reservation) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending reservations can be cancelled");
    }

    @Override
    public void complete(Reservation reservation) {
        Car car = reservation.getCar();
        car.returnCar();
        car.setCurrentLocation(reservation.getReturnLocation());
        reservation.setStatus(ReservationStatus.COMPLETED);
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.CONFIRMED;
    }
}
