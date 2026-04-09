package com.vshchur.carrental.car.state;

import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarStatus;
import java.time.LocalDateTime;

public class AvailableState implements CarState {
    @Override
    public void reserve(Car car, int holdTimeMinutes) {
        car.setStatus(CarStatus.RESERVED);
        car.setReservedUntil(LocalDateTime.now().plusMinutes(holdTimeMinutes));
    }

    @Override
    public void rent(Car car) {
        car.setStatus(CarStatus.RENTED);
        car.setReservedUntil(null);
    }

    @Override
    public void returnCar(Car car) {
        // Already available
    }

    @Override
    public CarStatus getStatus() {
        return CarStatus.AVAILABLE;
    }
}
