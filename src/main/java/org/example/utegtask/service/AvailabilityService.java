package org.example.utegtask.service;

import lombok.extern.slf4j.Slf4j;
import org.example.utegtask.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AvailabilityService {
    private final ObjectMapper mapper;

    public AvailabilityService(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    private List<RawCar> loadCars() {
        try {
            var resource = new ClassPathResource("data/cars.json").getInputStream();
            return mapper.readValue(resource, CarDataWrapper.class).cars();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
    private List<RawReservation> loadReservation() {
        try {
            var resource = new ClassPathResource("data/reservations.json").getInputStream();
            return mapper.readValue(resource, ReservationDataWrapper.class).reservations();
         } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private LocalDate parseDate(String dateStr) {
        try {
            return dateStr == null ? null : LocalDate.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    public List<AvailabilityResponse> getAvailability(LocalDate queryFrom, LocalDate queryTo) {
        List<RawCar> cars = loadCars();
        List<RawReservation> reservations = loadReservation();

        long queryDays = ChronoUnit.DAYS.between(queryFrom, queryTo);

        Map<String, List<RawReservation>> resByCarId = reservations.stream()
                .filter(r -> r.carId() != null)
                .collect(Collectors.groupingBy(RawReservation::carId));
        List<AvailabilityResponse> responses = new ArrayList<>();

        for (RawCar car : cars) {
            boolean isAvailable = true;
            int conflicts = 0;

            List<RawReservation> carReservations = resByCarId.getOrDefault(car.id(), List.of());

            for(RawReservation res : carReservations) {
                LocalDate resFrom = parseDate(res.from());
                LocalDate resTo = parseDate(res.to());
                if((resFrom == null || resTo == null) || !resTo.isAfter(resFrom)) {
                    conflicts++;
                    continue;
                }
                if(resFrom.isBefore(queryTo) && resTo.isAfter(queryFrom)) {
                    ReservationStatus status = ReservationStatus.fromString(res.status());
                    if(status.equals(ReservationStatus.CONFIRMED) || status.equals(ReservationStatus.PICKED_UP)) {
                        isAvailable = false;
                        conflicts++;
                    } else if (status.equals(ReservationStatus.UNKNOWN)) {
                        conflicts++;
                    }
                } else continue;
            }
            Double estimatedPrice = null;

            if(isAvailable) {
                if(car.pricePerDay() != null && car.pricePerDay() > 0) {
                    estimatedPrice = (double) queryDays * car.pricePerDay();
                } else {
                    log.warn("car id: {} has missing or invalid pricePerDay. setting prise to null", car.id());
                }
            }
            responses.add(new AvailabilityResponse(car.id(), car.model(), isAvailable, conflicts, estimatedPrice));
        }
        return responses;
    }


}
