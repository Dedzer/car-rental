package com.vshchur.carrental.car.controller;

import com.vshchur.carrental.car.dto.CarSearchRequest;
import com.vshchur.carrental.car.dto.CarSearchResponse;
import com.vshchur.carrental.car.service.CarSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarSearchController {

    private final CarSearchService carSearchService;

    @GetMapping("/search")
    public List<CarSearchResponse> searchCars(CarSearchRequest request) {
        return carSearchService.findAvailableCars(request);
    }
}
