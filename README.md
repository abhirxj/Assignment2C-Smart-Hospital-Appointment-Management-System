# Smart Hospital Appointment Management System

A console-based **Hospital Appointment Management System** developed in **Core Java** using modern Java features, functional programming, the Stream API, and asynchronous concurrency[cite: 1, 2, 4].

## Project Overview

The application enables hospital staff to browse predefined doctors, search patients, book and cancel appointments, view today's schedule, and generate both synchronous and asynchronous hospital analytics reports from a menu-driven console interface[cite: 1, 2, 3].

## Project Structure

```text
SmartHospitalSystem/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── org/
                └── hospital/
                    ├── model/
                    │   ├── Appointment.java
                    │   ├── AppointmentStatus.java
                    │   ├── BookingOutcome.java
                    │   ├── Doctor.java
                    │   └── Patient.java
                    ├── repository/
                    │   └── HospitalDataStore.java
                    ├── service/
                    │   ├── AppointmentService.java
                    │   ├── DoctorPatientService.java
                    │   └── HospitalAnalyticsService.java
                    └── HospitalApp.java
```[cite: 4, 5, 6, 7, 8, 9, 10, 11]

## Features & Modules Implemented

### Module 1: Doctor & Patient Management
- Stores predefined doctor and patient records using `List.of()` and `Map.of()`[cite: 1].
- Displays all doctors, filters doctors with consultation fees above ₹600, and sorts doctors by consultation fee[cite: 1].
- Supports searching doctors by specialization and searching patients by Patient ID[cite: 1].
- Applies Java `record` types, lambda expressions, `Predicate`, `Function`, `Consumer`, `Supplier`, method references, and the Stream API[cite: 1].

### Module 2: Appointment Booking & Management
- Books appointments using Patient ID and Doctor ID with automatic consultation fee calculation[cite: 1, 2].
- Prevents duplicate bookings for the same doctor on the same date and time[cite: 2].
- Supports searching appointments by Appointment ID, viewing all appointments, viewing today's appointments, and cancelling appointments[cite: 2].
- Uses `Optional`, `LocalDate`, `LocalTime`, switch expressions, a sealed interface (`BookingOutcome`) with pattern matching, and `String::strip` / `String::isBlank`[cite: 2].

### Module 3: Hospital Analytics & Async Report
- Calculates total appointments, booked vs. cancelled counts, total revenue from booked appointments, doctor-wise appointment grouping, and the doctor with the highest appointment count[cite: 2].
- Generates reports synchronously and asynchronously using `ExecutorService`, `Callable` and `Future`, and `CompletableFuture` (`supplyAsync`, `thenCombine`, `thenApply`, and `thenAccept`) along with text blocks and `var`[cite: 2].

## Predefined Sample Data

### Doctors
| ID | Doctor Name | Specialization | Fee |
| :--- | :--- | :--- | :--- |
| 101 | Dr. Amit | Cardiologist | ₹800 |
| 102 | Dr. Priya | Dermatologist | ₹600 |
| 103 | Dr. Rahul | Neurologist | ₹1000 |
| 104 | Dr. Neha | Dentist | ₹500 |
| 105 | Dr. Karan | Orthopedic | ₹700 |[cite: 1]

### Patients
- `201` — Rahul
- `202` — Ananya
- `203` — Vikram
- `204` — Sneha
- `205` — Rohan

## How to Run

1. Open the project (`SmartHospitalSystem`) in **IntelliJ IDEA** or any Java IDE configured with JDK 21[cite: 4, 9].
2. Run `org.hospital.HospitalApp` (`main` method)[cite: 4, 5, 6, 7, 8, 9, 10, 11].
3. Use the numbered menu options (`1`–`11`) in the console to manage doctors, patients, appointments, and reports[cite: 3].
