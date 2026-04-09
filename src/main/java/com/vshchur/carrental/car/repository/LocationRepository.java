package com.vshchur.carrental.car.repository;

import com.vshchur.carrental.car.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {
}
