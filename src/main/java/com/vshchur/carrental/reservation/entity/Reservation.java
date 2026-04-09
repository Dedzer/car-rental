package com.vshchur.carrental.reservation.entity;

import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.Location;
import com.vshchur.carrental.reservation.state.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reservations")
@Getter
@Setter
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    private Car car;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.PENDING;

    @ManyToOne
    private Location pickupLocation;

    @ManyToOne
    private Location returnLocation;

    @Transient
    public ReservationState getReservationState() {
        return switch (status) {
            case PENDING -> new PendingReservationState();
            case CONFIRMED -> new ConfirmedReservationState();
            case CANCELLED -> new CancelledReservationState();
            case COMPLETED -> new CompletedReservationState();
        };
    }

    public void confirm() {
        getReservationState().confirm(this);
    }

    public void cancel() {
        getReservationState().cancel(this);
    }

    public void complete() {
        getReservationState().complete(this);
    }
}
