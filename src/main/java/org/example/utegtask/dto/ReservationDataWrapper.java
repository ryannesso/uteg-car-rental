package org.example.utegtask.dto;

import java.util.List;

public record ReservationDataWrapper(
        List<RawReservation> reservations
) {
}
