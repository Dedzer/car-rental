package com.vshchur.carrental.car.dto;

import com.vshchur.carrental.car.entity.CarCategory;
import java.math.BigDecimal;
import java.util.UUID;

public record CarSearchResponse(
    UUID id,
    CarCategory category,
    BigDecimal pricePerDay,
    int availableQuantity,
    LocationResponse location
) {}
