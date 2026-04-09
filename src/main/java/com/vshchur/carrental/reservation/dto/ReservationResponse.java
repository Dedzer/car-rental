package com.vshchur.carrental.reservation.dto;

import com.vshchur.carrental.car.dto.CarResponse;
import com.vshchur.carrental.car.dto.LocationResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReservationResponse(
    UUID id,
    CarResponse car,
    String status,
    LocalDateTime startTime,
    LocalDateTime endTime,
    BigDecimal totalPrice,
    LocationResponse pickupLocation,
    LocationResponse returnLocation
) {}
