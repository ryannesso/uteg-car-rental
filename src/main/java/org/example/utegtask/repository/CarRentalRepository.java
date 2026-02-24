package org.example.utegtask.repository;

import org.example.utegtask.dto.CarDataWrapper;
import org.example.utegtask.dto.RawCar;
import org.example.utegtask.dto.RawReservation;
import org.example.utegtask.dto.ReservationDataWrapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class CarRentalRepository {
    private final ObjectMapper mapper;

    public CarRentalRepository(ObjectMapper mapper) {
        this.mapper = mapper;
    }


    public List<RawCar> loadCars() {
        try {
            var resource = new ClassPathResource("data/cars.json").getInputStream();
            return mapper.readValue(resource, CarDataWrapper.class).cars();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
    public List<RawReservation> loadReservation() {
        try {
            var resource = new ClassPathResource("data/reservations.json").getInputStream();
            return mapper.readValue(resource, ReservationDataWrapper.class).reservations();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public LocalDate parseDate(String dateStr) {
        try {
            return dateStr == null ? null : LocalDate.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }
}
