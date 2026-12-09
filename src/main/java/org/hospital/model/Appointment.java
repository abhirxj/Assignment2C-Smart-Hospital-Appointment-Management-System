package org.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public record Appointment(
        int appointmentId,
        int patientId,
        String patientName,
        int doctorId,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        double fee,
        AppointmentStatus status
) {
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(
                appointmentId, patientId, patientName,
                doctorId, doctorName, appointmentDate,
                appointmentTime, fee, newStatus
        );
    }

    @Override
    public String toString() {
        return String.format(
                "Appt ID: %d | Patient: %-8s | Doctor: %-10s | Date: %s | Time: %s | Fee: Rs.%.0f | Status: %s",
                appointmentId, patientName, doctorName,
                appointmentDate.format(DATE_FMT),
                appointmentTime.format(TIME_FMT),
                fee, status
        );
    }
}
