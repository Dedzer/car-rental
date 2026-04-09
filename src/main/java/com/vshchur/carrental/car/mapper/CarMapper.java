package com.vshchur.carrental.car.mapper;

import com.vshchur.carrental.car.dto.CarResponse;
import com.vshchur.carrental.car.dto.CarSearchResponse;
import com.vshchur.carrental.car.dto.LocationResponse;
import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarType;
import com.vshchur.carrental.car.entity.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CarMapper {
    @Mapping(target = "type", source = "carType.category")
    @Mapping(target = "pricePerDay", source = "carType.pricePerDay")
    CarResponse toCarResponse(Car car);

    @Mapping(target = "id", source = "carType.id")
    @Mapping(target = "category", source = "carType.category")
    @Mapping(target = "pricePerDay", source = "carType.pricePerDay")
    @Mapping(target = "availableQuantity", source = "availableQuantity")
    @Mapping(target = "location", source = "location")
    CarSearchResponse toCarSearchResponse(CarType carType, Location location, int availableQuantity);

    LocationResponse toLocationResponse(Location location);
}
