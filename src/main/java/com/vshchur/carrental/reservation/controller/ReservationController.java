package com.vshchur.carrental.reservation.controller;

import com.vshchur.carrental.reservation.dto.ReservationRequest;
import com.vshchur.carrental.reservation.dto.ReservationResponse;
import com.vshchur.carrental.reservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ReservationResponse createReservation(@RequestBody ReservationRequest request) {
        return reservationService.createReservation(request);
    }

    @PostMapping("/{id}/confirm")
    public ReservationResponse confirmReservation(@PathVariable UUID id) {
        return reservationService.confirmReservation(id);
    }

    @PostMapping("/{id}/cancel")
    public ReservationResponse cancelReservation(@PathVariable UUID id) {
        return reservationService.cancelReservation(id);
    }

    @PostMapping("/{id}/return")
    public ReservationResponse returnCar(@PathVariable UUID id) {
        return reservationService.returnCar(id);
    }
}
