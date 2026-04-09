package com.vshchur.carrental.car.controller;

import com.vshchur.carrental.BaseIntegrationTest;
import com.vshchur.carrental.car.entity.Car;
import com.vshchur.carrental.car.entity.CarCategory;
import com.vshchur.carrental.car.entity.CarType;
import com.vshchur.carrental.car.entity.Location;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CarSearchIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldSearchAvailableCars() throws Exception {
        Location location = createLocation("Central");
        CarType sedanType = createCarType(CarCategory.SEDAN, 55.0);
        createCar("Toyota", "Camry", sedanType, location);
        createCar("Honda", "Accord", sedanType, location);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(2);

        mockMvc.perform(get("/api/cars/search")
                .param("locationId", location.getId().toString())
                .param("category", "SEDAN")
                .param("startTime", start.toString())
                .param("endTime", end.toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].category").value("SEDAN"))
                .andExpect(jsonPath("$[0].availableQuantity").value(2))
                .andExpect(jsonPath("$[0].location.name").value("Central"));
    }

    @Test
    void shouldReturnEmptyListWhenNoCarsAvailable() throws Exception {
        Location location = createLocation("Remote");
        CarType suvType = createCarType(CarCategory.SUV, 100.0);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(2);

        mockMvc.perform(get("/api/cars/search")
                .param("locationId", location.getId().toString())
                .param("category", "SUV")
                .param("startTime", start.toString())
                .param("endTime", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
