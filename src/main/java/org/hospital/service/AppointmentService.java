package org.hospital.service;

import org.hospital.model.*;
import org.hospital.repository.HospitalDataStore;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class AppointmentService {

    private final HospitalDataStore dataStore;
    private final AtomicInteger idGenerator = new AtomicInteger(5001);

    public AppointmentService(HospitalDataStore dataStore) {
        this.dataStore = dataStore;
    }


    public BookingOutcome bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time) {
        Optional<Patient> patientOpt = Optional.ofNullable(HospitalDataStore.PATIENT_MAP.get(patientId));
        if (patientOpt.isEmpty()) {
            return new BookingOutcome.NotFound("Invalid Patient ID: " + patientId);
        }

        Optional<Doctor> doctorOpt = Optional.ofNullable(HospitalDataStore.DOCTOR_MAP.get(doctorId));
        if (doctorOpt.isEmpty()) {
            return new BookingOutcome.NotFound("Invalid Doctor ID: " + doctorId);
        }


        boolean slotTaken = dataStore.getAppointments().stream()
                .anyMatch(app -> app.doctorId() == doctorId
                        && app.appointmentDate().equals(date)
                        && app.appointmentTime().equals(time)
                        && app.status() == AppointmentStatus.BOOKED);

        if (slotTaken) {
            return new BookingOutcome.DuplicateSlot(
                    "Slot unavailable! " + doctorOpt.get().name() + " already has a booking on "
                            + date.format(Appointment.DATE_FMT) + " at " + time.format(Appointment.TIME_FMT)
            );
        }

        Patient patient = patientOpt.get();
        Doctor doctor = doctorOpt.get();


        double consultationFee = doctor.fee();

        Appointment newAppointment = new Appointment(
                idGenerator.getAndIncrement(),
                patient.id(),
                patient.name(),
                doctor.id(),
                doctor.name(),
                date,
                time,
                consultationFee,
                AppointmentStatus.BOOKED
        );

        dataStore.getAppointments().add(newAppointment);
        return new BookingOutcome.Success(newAppointment);
    }


    public Optional<Appointment> searchAppointmentById(int appointmentId) {
        return dataStore.getAppointments().stream()
                .filter(app -> app.appointmentId() == appointmentId)
                .findFirst();
    }


    public List<Appointment> getAllAppointments() {
        return List.copyOf(dataStore.getAppointments());
    }


    public String cancelAppointment(int appointmentId) {
        Optional<Appointment> appOpt = searchAppointmentById(appointmentId);
        if (appOpt.isEmpty()) {
            return "Appointment ID " + appointmentId + " not found.";
        }

        Appointment current = appOpt.get();
        return switch (current.status()) {
            case CANCELLED -> "Appointment ID " + appointmentId + " is already CANCELLED.";
            case BOOKED -> {
                int index = dataStore.getAppointments().indexOf(current);
                dataStore.getAppointments().set(index, current.withStatus(AppointmentStatus.CANCELLED));
                yield "Appointment ID " + appointmentId + " has been CANCELLED successfully.";
            }
        };
    }


    public List<Appointment> getTodaysAppointments() {
        LocalDate today = LocalDate.now();
        return dataStore.getAppointments().stream()
                .filter(app -> app.appointmentDate().equals(today))
                .toList();
    }


    public String formatConfirmation(Appointment app) {
        return """
                ========== CONFIRMATION ==========
                Appointment ID: %d
                Patient Name: %s
                Doctor Name: %s
                Appointment: %s
                Time: %s
                Consultation Fee: Rs.%.0f
                Status: %s
                Appointment booked successfully!""".formatted(
                app.appointmentId(),
                app.patientName(),
                app.doctorName(),
                app.appointmentDate().format(Appointment.DATE_FMT),
                app.appointmentTime().format(Appointment.TIME_FMT),
                app.fee(),
                app.status()
        );
    }
}