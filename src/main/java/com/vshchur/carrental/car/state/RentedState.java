package com.vshchur.carrental.car.state;

import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class RentedState implements CarState {
    @Override
    public void reserve(Car car, int holdTimeMinutes) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Car is currently rented");
    }

    @Override
    public void rent(Car car) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Car is currently rented");
    }

    @Override
    public void returnCar(Car car) {
        car.setStatus(CarStatus.AVAILABLE);
        car.setReservedUntil(null);
    }

    @Override
    public CarStatus getStatus() {
        return CarStatus.RENTED;
    }
}
