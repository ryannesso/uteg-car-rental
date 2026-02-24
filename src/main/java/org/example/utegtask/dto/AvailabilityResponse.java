package org.example.utegtask.dto;

public record AvailabilityResponse(
        String carId,
        String model,
        boolean isAvailable,
        int conflicts,
        Double estimatedPrice
) {
}
