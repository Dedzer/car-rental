package com.vshchur.carrental.car.entity;

import com.vshchur.carrental.car.state.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "cars")
@Getter
@Setter
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String brand;
    private String model;
    private int productionYear;
    private String licensePlate;

    @ManyToOne
    private CarType carType;

    @ManyToOne
    private Location currentLocation;

    @Enumerated(EnumType.STRING)
    private CarStatus status = CarStatus.AVAILABLE;

    private LocalDateTime reservedUntil;

    @Transient
    public CarState getCarState() {
        return switch (status) {
            case AVAILABLE -> new AvailableState();
            case RESERVED -> new ReservedState();
            case RENTED -> new RentedState();
        };
    }

    public void reserve(int holdTimeMinutes) {
        getCarState().reserve(this, holdTimeMinutes);
    }

    public void rent() {
        getCarState().rent(this);
    }

    public void returnCar() {
        getCarState().returnCar(this);
    }
}
