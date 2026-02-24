package org.example.utegtask.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RawReservation(
        @JsonProperty("reservationId") String reservationId,
        @JsonProperty("carId") String carId,
        @JsonProperty("from") String from,
        @JsonProperty("to") String to,
        @JsonProperty("status") String status
) {
}
