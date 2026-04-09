package com.vshchur.carrental.car.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "car_types")
@Getter
@Setter
public class CarType {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private CarCategory category;

    private BigDecimal pricePerDay;
}
