package org.example.utegtask.dto;

public enum ReservationStatus {
    CONFIRMED,
    PICKED_UP,
    CANCELLED,
    UNKNOWN;

    public static ReservationStatus fromString(String value) {
        if(value == null) return UNKNOWN;
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}
