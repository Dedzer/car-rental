package com.vshchur.carrental.reservation.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReservationRequest(
    UUID carTypeId,
    UUID pickupLocationId,
    UUID returnLocationId,
    LocalDateTime startTime,
    LocalDateTime endTime
) {}
