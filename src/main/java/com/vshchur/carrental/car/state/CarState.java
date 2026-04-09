package com.vshchur.carrental.car.state;

import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarStatus;

public interface CarState {
    void reserve(Car car, int holdTimeMinutes);

    void rent(Car car);

    void returnCar(Car car);

    CarStatus getStatus();
}
