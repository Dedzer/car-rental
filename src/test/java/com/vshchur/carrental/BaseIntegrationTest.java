package com.vshchur.carrental;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vshchur.carrental.car.entity.*;
import com.vshchur.carrental.car.repository.CarRepository;
import com.vshchur.carrental.car.repository.CarTypeRepository;
import com.vshchur.carrental.car.repository.LocationRepository;
import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import com.vshchur.carrental.reservation.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
@Transactional
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected CarRepository carRepository;

    @Autowired
    protected CarTypeRepository carTypeRepository;

    @Autowired
    protected LocationRepository locationRepository;

    @Autowired
    protected ReservationRepository reservationRepository;

    protected CarType createCarType(CarCategory category, double price) {
        CarType type = new CarType();
        type.setCategory(category);
        type.setPricePerDay(BigDecimal.valueOf(price));
        return carTypeRepository.save(type);
    }

    protected Car createCar(String brand, String model, CarType type) {
        return createCar(brand, model, type, null);
    }

    protected Car createCar(String brand, String model, CarType type, Location location) {
        Car car = new Car();
        car.setBrand(brand);
        car.setModel(model);
        car.setCarType(type);
        car.setCurrentLocation(location);
        return carRepository.save(car);
    }

    protected Location createLocation(String name) {
        Location location = new Location();
        location.setName(name);
        location.setAddress(name + " Address");
        return locationRepository.save(location);
    }

    protected Car createHeldCar(CarType type, LocalDateTime reservedUntil) {
        Car car = new Car();
        car.setBrand("Toyota");
        car.setModel("Camry");
        car.setCarType(type);
        car.setStatus(CarStatus.RESERVED);
        car.setReservedUntil(reservedUntil);
        return carRepository.saveAndFlush(car);
    }

    protected Reservation createReservation(Car car, LocalDateTime start, LocalDateTime end, ReservationStatus status) {
        Reservation res = new Reservation();
        res.setCar(car);
        res.setStartTime(start);
        res.setEndTime(end);
        res.setStatus(status);
        return reservationRepository.saveAndFlush(res);
    }
}
