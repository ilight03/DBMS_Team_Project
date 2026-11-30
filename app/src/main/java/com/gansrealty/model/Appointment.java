package com.gansrealty.model;

import java.time.LocalDate;
import java.time.LocalTime;

// One appointment row; its agent is determined through the selected listing.
public record Appointment(
        int appointmentId,
        int clientId,
        int listingId,
        LocalDate apptDate,
        LocalTime startTime,
        LocalTime endTime) {
}
