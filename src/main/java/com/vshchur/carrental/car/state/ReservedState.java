package com.vshchur.carrental.car.state;
import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

public class ReservedState implements CarState {
    @Override
    public void reserve(Car car, int holdTimeMinutes) {
        if (car.getReservedUntil() != null && car.getReservedUntil().isBefore(LocalDateTime.now())) {
            car.setStatus(CarStatus.RESERVED);
            car.setReservedUntil(LocalDateTime.now().plusMinutes(holdTimeMinutes));
            return;
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Car is already reserved");
    }

    @Override
    public void rent(Car car) {
        if (car.getReservedUntil() != null && car.getReservedUntil().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Reservation hold has expired");
        }
        car.setStatus(CarStatus.RENTED);
        car.setReservedUntil(null);
    }

    @Override
    public void returnCar(Car car) {
        car.setStatus(CarStatus.AVAILABLE);
        car.setReservedUntil(null);
    }

    @Override
    public CarStatus getStatus() {
        return CarStatus.RESERVED;
    }
}
