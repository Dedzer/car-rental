package com.vshchur.carrental.reservation.controller;

import com.vshchur.carrental.BaseIntegrationTest;
import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarCategory;
import com.vshchur.carrental.car.entity.CarType;
import com.vshchur.carrental.car.entity.Location;
import com.vshchur.carrental.reservation.dto.ReservationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReservationIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCompleteFullReservationFlow() throws Exception {
        // 1. Setup Data
        Location location = createLocation("Central");
        CarType sedanType = createCarType(CarCategory.SEDAN, 55.0);
        Car car = createCar("Toyota", "Camry", sedanType, location);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(5);

        ReservationRequest request = new ReservationRequest(
                sedanType.getId(),
                location.getId(),
                location.getId(),
                start,
                end
        );

        // 2. Create Reservation (Hold)
        MvcResult result = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.car.id").value(car.getId().toString()))
                .andExpect(jsonPath("$.totalPrice").value(220.0))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        UUID reservationId = UUID.fromString(objectMapper.readTree(responseBody).get("id").asText());

        // 3. Confirm Reservation
        mockMvc.perform(post("/api/reservations/{id}/confirm", reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // 4. Return Car
        mockMvc.perform(post("/api/reservations/{id}/return", reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldCancelReservation() throws Exception {
        Location location = createLocation("Airport");
        CarType suvType = createCarType(CarCategory.SUV, 100.0);
        createCar("Jeep", "Wrangler", suvType, location);

        ReservationRequest request = new ReservationRequest(
                suvType.getId(),
                location.getId(),
                location.getId(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2)
        );

        MvcResult result = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        UUID reservationId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(post("/api/reservations/{id}/cancel", reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldFailToConfirmExpiredReservation() throws Exception {
        Location location = createLocation("Downtown");
        CarType vanType = createCarType(CarCategory.VAN, 120.0);
        Car car = createCar("Ford", "Transit", vanType, location);

        ReservationRequest request = new ReservationRequest(
                vanType.getId(),
                location.getId(),
                location.getId(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2)
        );

        MvcResult result = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        UUID reservationId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());

        // Manually expire the hold
        car.setReservedUntil(LocalDateTime.now().minusMinutes(1));
        carRepository.saveAndFlush(car);

        mockMvc.perform(post("/api/reservations/{id}/confirm", reservationId))
                .andExpect(status().isGone());
    }
}
