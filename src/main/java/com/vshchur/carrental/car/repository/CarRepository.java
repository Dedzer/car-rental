package com.vshchur.carrental.car.repository;

import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarCategory;
import com.vshchur.carrental.reservation.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface CarRepository extends JpaRepository<Car, UUID> {
    
    @Query("SELECT c FROM Car c WHERE " +
           "(:locationId IS NULL OR c.currentLocation.id = :locationId) AND " +
           "(:category IS NULL OR c.carType.category = :category) AND " +
           "(:minPrice IS NULL OR c.carType.pricePerDay >= :minPrice) AND " +
           "(:maxPrice IS NULL OR c.carType.pricePerDay <= :maxPrice) AND " +
           "(c.status = 'AVAILABLE' OR (c.status = 'RESERVED' AND c.reservedUntil < :now)) AND " +
           "NOT EXISTS (SELECT r FROM Reservation r WHERE r.car = c AND r.status IN ('PENDING', 'CONFIRMED') AND " +
           "r.startTime < :endTime AND r.endTime > :startTime)")
    List<Car> findAvailableCars(@Param("locationId") UUID locationId,
                                @Param("category") CarCategory category,
                                @Param("minPrice") BigDecimal minPrice,
                                @Param("maxPrice") BigDecimal maxPrice,
                                @Param("startTime") LocalDateTime startTime,
                                @Param("endTime") LocalDateTime endTime,
                                @Param("now") LocalDateTime now);
}
