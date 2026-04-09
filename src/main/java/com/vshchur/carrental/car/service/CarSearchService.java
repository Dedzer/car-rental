package com.vshchur.carrental.car.service;

import com.vshchur.carrental.car.dto.CarSearchRequest;
import com.vshchur.carrental.car.dto.CarSearchResponse;
import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarType;
import com.vshchur.carrental.car.entity.Location;
import com.vshchur.carrental.car.mapper.CarMapper;
import com.vshchur.carrental.car.repository.CarRepository;
import com.vshchur.carrental.car.repository.CarTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarSearchService {

    private final CarRepository carRepository;
    private final CarTypeRepository carTypeRepository;
    private final CarMapper mapper;

    public List<CarSearchResponse> findAvailableCars(CarSearchRequest request) {
        List<Car> availableCars = findAvailableCarsByCriteria(request);

        Map<CarType, Map<Location, Long>> counts = availableCars.stream()
                .collect(Collectors.groupingBy(
                        Car::getCarType,
                        Collectors.groupingBy(Car::getCurrentLocation, Collectors.counting())
                ));

        return counts.entrySet().stream()
                .flatMap(typeEntry -> typeEntry.getValue().entrySet().stream()
                        .map(locEntry -> mapper.toCarSearchResponse(typeEntry.getKey(), locEntry.getKey(), locEntry.getValue().intValue())))
                .collect(Collectors.toList());
    }

    public Car findAvailableCar(CarSearchRequest request) {
        if (request.carTypeId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Car type id is required for selection");
        }

        CarType carType = carTypeRepository.findById(request.carTypeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car type not found"));

        return carRepository.findAvailableCars(request.locationId(), carType.getCategory(), null, null, request.startTime(), request.endTime(), LocalDateTime.now())
                .stream()
                .filter(c -> c.getCarType().getId().equals(request.carTypeId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "No available cars for this type at this location"));
    }

    private List<Car> findAvailableCarsByCriteria(CarSearchRequest request) {
        List<Car> cars = carRepository.findAvailableCars(
                request.locationId(),
                request.category(),
                request.minPrice(),
                request.maxPrice(),
                request.startTime(),
                request.endTime(),
                LocalDateTime.now()
        );

        if (request.carTypeId() != null) {
            return cars.stream()
                    .filter(c -> c.getCarType().getId().equals(request.carTypeId()))
                    .toList();
        }
        return cars;
    }
}
