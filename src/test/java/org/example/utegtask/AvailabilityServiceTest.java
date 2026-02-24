package org.example.utegtask;

import org.example.utegtask.dto.AvailabilityResponse;
import org.example.utegtask.dto.RawCar;
import org.example.utegtask.dto.RawReservation;
import org.example.utegtask.repository.CarRentalRepository;
import org.example.utegtask.service.AvailabilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AvailabilityServiceTest {

    private AvailabilityService availabilityService;
    private CarRentalRepository carRentalRepositoryMock;

    @BeforeEach
    void setUp() {
        carRentalRepositoryMock = Mockito.mock(CarRentalRepository.class);
        availabilityService = new AvailabilityService((carRentalRepositoryMock));
        when(carRentalRepositoryMock.parseDate(anyString())).thenCallRealMethod();
    }

    @Test
    void testHardConflict() {
        RawCar car = new RawCar("C-1", "lamborghini", "sport", 100);
        when(carRentalRepositoryMock.loadCars()).thenReturn(List.of(car));
        RawReservation res = new RawReservation("R-001", "C-1", "2026-04-10", "2026-04-15", "CONFIRMED");
        when(carRentalRepositoryMock.loadReservation()).thenReturn(List.of(res));

        List<AvailabilityResponse> result = availabilityService.getAvailability(
                LocalDate.parse("2026-04-12"),
                LocalDate.parse("2026-04-14")
        );
        assertFalse(result.get(0).isAvailable());
    }
    @Test
    void testSoftConflict() {
        String carId = "C-1";
        when(carRentalRepositoryMock.loadCars()).thenReturn(List.of(new RawCar(carId, "Tesla", "sport", 200)));

        RawReservation res = new RawReservation("R-2", carId, "2026-04-10", "2026-04-15", "UNKNOWN");
        when(carRentalRepositoryMock.loadReservation()).thenReturn(List.of(res));

        List<AvailabilityResponse> result = availabilityService.getAvailability(
                LocalDate.parse("2026-04-12"),
                LocalDate.parse("2026-04-14")
        );

        assertTrue(result.get(0).isAvailable());
        assertEquals(1, result.get(0).conflicts());
        assertNotNull(result.get(0).estimatedPrice());
    }
    @Test
    void testCancelledReservation() {
        String carId = "C-1";
        when(carRentalRepositoryMock.loadCars()).thenReturn(List.of(new RawCar(carId, "BMW", "sport", 100)));

        RawReservation res = new RawReservation("R-3", carId, "2026-04-10", "2026-04-15", "CANCELLED");
        when(carRentalRepositoryMock.loadReservation()).thenReturn(List.of(res));

        List<AvailabilityResponse> result = availabilityService.getAvailability(
                LocalDate.parse("2026-04-11"),
                LocalDate.parse("2026-04-13")
        );

        assertTrue(result.get(0).isAvailable());
        assertEquals(0, result.get(0).conflicts());
    }
    @Test
    void testPricingLogic() {
        int pricePerDay = 100;
        String carId = "C-1";
        when(carRentalRepositoryMock.loadCars()).thenReturn(List.of(new RawCar(carId, "Audi", "sedan", pricePerDay)));
        when(carRentalRepositoryMock.loadReservation()).thenReturn(List.of());

        List<AvailabilityResponse> result = availabilityService.getAvailability(
                LocalDate.parse("2026-04-10"),
                LocalDate.parse("2026-04-13")
        );

        assertEquals(300.0, result.get(0).estimatedPrice());
    }
}
