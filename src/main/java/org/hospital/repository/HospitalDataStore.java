package org.hospital.repository;

import org.hospital.model.Appointment;
import org.hospital.model.Doctor;
import org.hospital.model.Patient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HospitalDataStore {

    public static final List<Doctor> DOCTORS = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    public static final Map<Integer, Doctor> DOCTOR_MAP = Map.of(
            101, DOCTORS.get(0),
            102, DOCTORS.get(1),
            103, DOCTORS.get(2),
            104, DOCTORS.get(3),
            105, DOCTORS.get(4)
    );


    public static final List<Patient> PATIENTS = List.of(
            new Patient(201, "Rahul", 28, "9876543210"),
            new Patient(202, "Ananya", 34, "9876543211"),
            new Patient(203, "Vikram", 45, "9876543212"),
            new Patient(204, "Sneha", 24, "9876543213"),
            new Patient(205, "Rohan", 52, "9876543214")
    );

    public static final Map<Integer, Patient> PATIENT_MAP = PATIENTS.stream()
            .collect(Collectors.toUnmodifiableMap(Patient::id, Function.identity()));


    private final List<Appointment> appointments = new ArrayList<>();

    public List<Appointment> getAppointments() {
        return appointments;
    }
}