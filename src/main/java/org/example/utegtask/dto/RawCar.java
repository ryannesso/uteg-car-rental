package org.example.utegtask.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RawCar(
    @JsonProperty("carId") String id,
    @JsonProperty("model") String model,
    @JsonProperty("class") String carClass,
    @JsonProperty("pricePerDay") Integer pricePerDay
) {
}
