package com.vshchur.carrental.car.dto;

import com.vshchur.carrental.car.entity.CarStatus;
import com.vshchur.carrental.car.entity.CarCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CarResponse(
    UUID id,
    String brand,
    String model,
    int productionYear,
    String licensePlate,
    CarCategory type,
    BigDecimal pricePerDay,
    CarStatus status,
    LocalDateTime reservedUntil,
    LocationResponse currentLocation
) {}
