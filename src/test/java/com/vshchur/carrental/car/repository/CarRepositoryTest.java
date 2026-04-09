package com.vshchur.carrental.car.repository;

import com.vshchur.carrental.BaseIntegrationTest;
import com.vshchur.carrental.car.entity.*;
import com.vshchur.carrental.reservation.entity.ReservationStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CarRepositoryTest extends BaseIntegrationTest {

    @Test
    void shouldFindAvailableCars() {
        CarType sedanType = createCarType(CarCategory.SEDAN, 50);
        CarType suvType = createCarType(CarCategory.SUV, 80);

        Car expectedCar = createCar("Toyota", "Camry", sedanType, null);
        createCar("Honda", "CR-V", suvType, null);

        LocalDateTime start = LocalDateTime.of(2026, 4, 1, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 4, 5, 10, 0);

        List<Car> available = carRepository.findAvailableCars(null, CarCategory.SEDAN, null, null, start, end, LocalDateTime.now());
        assertThat(available).hasSize(1);
        assertThat(available.getFirst()).usingRecursiveComparison().isEqualTo(expectedCar);
    }

    @Test
    void shouldFilterByLocation() {
        Location loc1 = createLocation("Downtown");
        Location loc2 = createLocation("Airport");
        CarType sedanType = createCarType(CarCategory.SEDAN, 50);

        Car carAtLoc1 = createCar("Toyota", "Camry", sedanType, loc1);
        createCar("Honda", "Accord", sedanType, loc2);

        LocalDateTime now = LocalDateTime.now();
        List<Car> available = carRepository.findAvailableCars(loc1.getId(), null, null, null, now.plusDays(1), now.plusDays(2), now);

        assertThat(available).hasSize(1);
        assertThat(available.getFirst()).usingRecursiveComparison().isEqualTo(carAtLoc1);
    }

    @Test
    void shouldFilterByPriceRange() {
        CarType cheapType = createCarType(CarCategory.SEDAN, 30);
        CarType midType = createCarType(CarCategory.SEDAN, 50);
        CarType expensiveType = createCarType(CarCategory.SEDAN, 100);

        Car cheapCar = createCar("Chevy", "Spark", cheapType, null);
        Car midCar = createCar("Toyota", "Camry", midType, null);
        Car expensiveCar = createCar("Tesla", "Model S", expensiveType, null);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.plusDays(1);
        LocalDateTime end = now.plusDays(2);

        // Test min price
        List<Car> minPriceResult = carRepository.findAvailableCars(null, null, BigDecimal.valueOf(50), null, start, end, now);
        assertThat(minPriceResult).hasSize(2).containsExactlyInAnyOrder(midCar, expensiveCar);

        // Test max price
        List<Car> maxPriceResult = carRepository.findAvailableCars(null, null, null, BigDecimal.valueOf(60), start, end, now);
        assertThat(maxPriceResult).hasSize(2).containsExactlyInAnyOrder(cheapCar, midCar);

        // Test price range
        List<Car> rangeResult = carRepository.findAvailableCars(null, null, BigDecimal.valueOf(40), BigDecimal.valueOf(60), start, end, now);
        assertThat(rangeResult).hasSize(1);
        assertThat(rangeResult.getFirst()).usingRecursiveComparison().isEqualTo(midCar);
    }

    @Test
    void shouldExcludeReservedCars() {
        CarType sedanType = createCarType(CarCategory.SEDAN, 50);
        Car car = createCar("Toyota", "Camry", sedanType);

        createReservation(car, LocalDateTime.of(2026, 4, 2, 10, 0), LocalDateTime.of(2026, 4, 4, 10, 0), ReservationStatus.PENDING);

        LocalDateTime searchStart = LocalDateTime.of(2026, 4, 1, 10, 0);
        LocalDateTime searchEnd = LocalDateTime.of(2026, 4, 5, 10, 0);

        List<Car> available = carRepository.findAvailableCars(null, null, null, null, searchStart, searchEnd, LocalDateTime.now());
        assertThat(available).isEmpty();
    }

    @Test
    void shouldExcludeHeldCars() {
        CarType sedanType = createCarType(CarCategory.SEDAN, 50);
        createHeldCar(sedanType, LocalDateTime.now().plusMinutes(15));

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(2);

        List<Car> available = carRepository.findAvailableCars(null, null, null, null, start, end, LocalDateTime.now());
        assertThat(available).isEmpty();
    }

    @Test
    void shouldIncludeTimedOutHeldCars() {
        CarType sedanType = createCarType(CarCategory.SEDAN, 50);
        Car expectedCar = createHeldCar(sedanType, LocalDateTime.now().minusMinutes(1));

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(2);

        List<Car> available = carRepository.findAvailableCars(null, null, null, null, start, end, LocalDateTime.now());
        assertThat(available).hasSize(1);
        assertThat(available.getFirst()).usingRecursiveComparison().isEqualTo(expectedCar);
    }

    @Test
    void shouldIncludeCancelledReservations() {
        CarType sedanType = createCarType(CarCategory.SEDAN, 50);
        Car expectedCar = createCar("Toyota", "Camry", sedanType);

        createReservation(expectedCar, LocalDateTime.of(2026, 4, 2, 10, 0), LocalDateTime.of(2026, 4, 4, 10, 0), ReservationStatus.CANCELLED);

        LocalDateTime searchStart = LocalDateTime.of(2026, 4, 1, 10, 0);
        LocalDateTime searchEnd = LocalDateTime.of(2026, 4, 5, 10, 0);

        List<Car> available = carRepository.findAvailableCars(null, null, null, null, searchStart, searchEnd, LocalDateTime.now());
        assertThat(available).hasSize(1);
        assertThat(available.getFirst()).usingRecursiveComparison().isEqualTo(expectedCar);
    }

    @Test
    void shouldIncludeCompletedReservations() {
        CarType sedanType = createCarType(CarCategory.SEDAN, 50);
        Car expectedCar = createCar("Toyota", "Camry", sedanType);

        createReservation(expectedCar, LocalDateTime.of(2026, 4, 2, 10, 0), LocalDateTime.of(2026, 4, 4, 10, 0), ReservationStatus.COMPLETED);

        LocalDateTime searchStart = LocalDateTime.of(2026, 4, 1, 10, 0);
        LocalDateTime searchEnd = LocalDateTime.of(2026, 4, 5, 10, 0);

        List<Car> available = carRepository.findAvailableCars(null, null, null, null, searchStart, searchEnd, LocalDateTime.now());
        assertThat(available).hasSize(1);
        assertThat(available.getFirst()).usingRecursiveComparison().isEqualTo(expectedCar);
    }
}
