package com.vshchur.carrental.reservation.mapper;

import com.vshchur.carrental.car.mapper.CarMapper;
import com.vshchur.carrental.reservation.dto.ReservationResponse;
import com.vshchur.carrental.reservation.entity.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = {CarMapper.class})
public interface ReservationMapper {
    ReservationResponse toReservationResponse(Reservation reservation);
}
