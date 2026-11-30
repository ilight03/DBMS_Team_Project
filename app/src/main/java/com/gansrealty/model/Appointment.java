package com.gansrealty.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int appointmentId,
        int clientId,
        int listingId,
        LocalDate apptDate,
        LocalTime startTime,
        LocalTime endTime) {
}
