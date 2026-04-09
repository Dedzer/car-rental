package com.vshchur.carrental.reservation.service;

import com.vshchur.carrental.car.dto.CarSearchRequest;
import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.Location;
import com.vshchur.carrental.car.repository.CarRepository;
import com.vshchur.carrental.car.repository.LocationRepository;
import com.vshchur.carrental.car.service.CarSearchService;
import com.vshchur.carrental.reservation.dto.ReservationRequest;
import com.vshchur.carrental.reservation.dto.ReservationResponse;
import com.vshchur.carrental.reservation.entity.Reservation;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import com.vshchur.carrental.reservation.mapper.ReservationMapper;
import com.vshchur.carrental.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final CarRepository carRepository;
    private final CarSearchService carSearchService;
    private final ReservationRepository reservationRepository;
    private final LocationRepository locationRepository;
    private final ReservationMapper mapper;

    @Value("${car.rental.reservation.hold-time-minutes:15}")
    private int holdTimeMinutes;

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        CarSearchRequest searchRequest = new CarSearchRequest(
                request.pickupLocationId(),
                request.carTypeId(),
                null,
                null,
                null,
                request.startTime(),
                request.endTime()
        );
        Car car = carSearchService.findAvailableCar(searchRequest);

        Location pickup = findLocation(request.pickupLocationId(), "Pickup location not found");
        Location returnLoc = findLocation(request.returnLocationId(), "Return location not found");

        car.reserve(holdTimeMinutes);
        carRepository.save(car);

        long days = calculateDays(request.startTime(), request.endTime());
        Reservation reservation = buildReservation(car, pickup, returnLoc, request.startTime(), request.endTime(), days);

        return mapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse confirmReservation(UUID reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));

        reservation.confirm();
        carRepository.save(reservation.getCar());
        return mapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancelReservation(UUID reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));

        reservation.cancel();
        carRepository.save(reservation.getCar());
        return mapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse returnCar(UUID reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));

        reservation.complete();
        carRepository.save(reservation.getCar());
        return mapper.toReservationResponse(reservationRepository.save(reservation));
    }

    @Scheduled(fixedRate = 60000) // Every minute
    @Transactional
    public void cleanupExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> expired = reservationRepository.findAllByStatusAndCarReservedUntilBefore(
                ReservationStatus.PENDING, now);

        for (Reservation res : expired) {
            res.cancel();
            carRepository.save(res.getCar());
            reservationRepository.save(res);
        }
    }

    private Location findLocation(UUID locationId, String errorMessage) {
        return locationRepository.findById(locationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, errorMessage));
    }

    private long calculateDays(LocalDateTime startTime, LocalDateTime endTime) {
        long days = Duration.between(startTime, endTime).toDays();
        return days <= 0 ? 1 : days;
    }

    private Reservation buildReservation(Car car, Location pickup, Location returnLoc,
                                         LocalDateTime startTime, LocalDateTime endTime, long days) {
        Reservation reservation = new Reservation();
        reservation.setCar(car);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setTotalPrice(car.getCarType().getPricePerDay().multiply(BigDecimal.valueOf(days)));
        reservation.setPickupLocation(pickup);
        reservation.setReturnLocation(returnLoc);
        return reservation;
    }
}
