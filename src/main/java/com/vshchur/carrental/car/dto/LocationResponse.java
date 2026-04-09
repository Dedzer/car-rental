package com.vshchur.carrental.car.dto;

import java.util.UUID;

public record LocationResponse(
    UUID id,
    String name,
    String address
) {}
