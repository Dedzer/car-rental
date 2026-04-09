package com.vshchur.carrental.car.dto;

import com.vshchur.carrental.car.entity.CarCategory;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CarSearchRequest(
        UUID locationId,
        UUID carTypeId,
        CarCategory category,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime
) {}
