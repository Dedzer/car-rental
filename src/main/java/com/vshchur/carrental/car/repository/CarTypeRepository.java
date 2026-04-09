package com.vshchur.carrental.car.repository;

import com.vshchur.carrental.car.entity.CarType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CarTypeRepository extends JpaRepository<CarType, UUID> {
}
