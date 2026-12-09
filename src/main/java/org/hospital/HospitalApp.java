package org.hospital;

import org.hospital.model.BookingOutcome;
import org.hospital.repository.HospitalDataStore;
import org.hospital.service.AppointmentService;
import org.hospital.service.DoctorPatientService;
import org.hospital.service.HospitalAnalyticsService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class HospitalApp {

    private static final String MENU = """
            
            HOSPITAL APPOINTMENT MANAGEMENT
            ====================================
            1. Display All Doctors
            2. Search Doctor By Specialization
            3. Search Patient By ID
            ====================================
            4. Book Appointment
            5. Display All Appointments
            6. Search Appointment By ID
            7. Cancel Appointment
            8. Display Today's Appointments
            9. Generate Hospital Report
            10. Generate Async Report
            11. Exit
            Enter Your Choice:\s""";

    public static void main(String[] args) {
        var dataStore = new HospitalDataStore();
        var doctorPatientService = new DoctorPatientService();
        var appointmentService = new AppointmentService(dataStore);
        var analyticsService = new HospitalAnalyticsService(dataStore);

        try (var scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                System.out.print(MENU);
                String rawChoice = scanner.nextLine();
                if (rawChoice.isBlank()) {
                    System.out.println("Input cannot be blank. Please enter a number (1-11).");
                    continue;
                }

                int choice;
                try {
                    choice = Integer.parseInt(rawChoice.strip());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a valid menu number.");
                    continue;
                }

                switch (choice) {
                    case 1 -> {
                        doctorPatientService.displayAllDoctors();
                        System.out.println("\n--- Doctors with Consultation Fee > Rs.600 ---");
                        doctorPatientService.printDoctorSummaries(doctorPatientService.getDoctorsAboveFee(600));
                        System.out.println("\n--- Doctors Sorted By Fee (Low to High) ---");
                        doctorPatientService.printDoctorSummaries(doctorPatientService.getDoctorsSortedByFee(true));
                    }
                    case 2 -> {
                        System.out.print("Enter Specialization: ");
                        String spec = scanner.nextLine();
                        if (spec.isBlank()) {
                            System.out.println("Specialization cannot be blank.");
                        } else {
                            var results = doctorPatientService.searchDoctorsBySpecialization(spec);
                            System.out.println("\n--- Search Results ---");
                            doctorPatientService.printDoctorSummaries(results);
                        }
                    }
                    case 3 -> {
                        System.out.print("Enter Patient ID: ");
                        try {
                            int patientId = Integer.parseInt(scanner.nextLine().strip());
                            doctorPatientService.searchPatientById(patientId)
                                    .ifPresentOrElse(
                                            p -> System.out.println("Patient Found -> " + p),
                                            () -> System.out.println("No patient found with ID: " + patientId)
                                    );
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid Patient ID format.");
                        }
                    }
                    case 4 -> handleBookAppointment(scanner, appointmentService);
                    case 5 -> {
                        var all = appointmentService.getAllAppointments();
                        System.out.println("\n========== ALL APPOINTMENTS ==========");
                        if (all.isEmpty()) {
                            System.out.println("No appointments found.");
                        } else {
                            all.forEach(System.out::println);
                        }
                    }
                    case 6 -> {
                        System.out.print("Enter Appointment ID: ");
                        try {
                            int appId = Integer.parseInt(scanner.nextLine().strip());
                            appointmentService.searchAppointmentById(appId)
                                    .ifPresentOrElse(
                                            System.out::println,
                                            () -> System.out.println("Appointment not found with ID: " + appId)
                                    );
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid Appointment ID format.");
                        }
                    }
                    case 7 -> {
                        System.out.print("Enter Appointment ID to Cancel: ");
                        try {
                            int appId = Integer.parseInt(scanner.nextLine().strip());
                            System.out.println(appointmentService.cancelAppointment(appId));
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid Appointment ID format.");
                        }
                    }
                    case 8 -> {
                        var todayList = appointmentService.getTodaysAppointments();
                        System.out.println("\n========== TODAY'S APPOINTMENTS (" + LocalDate.now() + ") ==========");
                        if (todayList.isEmpty()) {
                            System.out.println("No appointments scheduled for today.");
                        } else {
                            todayList.forEach(System.out::println);
                        }
                    }
                    case 9 -> System.out.println("\n" + analyticsService.generateHospitalReport());
                    case 10 -> {
                        System.out.println("Generating asynchronous report in background...");
                        analyticsService.generateAsyncReport().join();
                    }
                    case 11 -> {
                        running = false;
                        analyticsService.shutdown();
                        System.out.println("Exiting Hospital Appointment Management System. Goodbye!");
                    }
                    default -> System.out.println("Invalid choice! Please select between 1 and 11.");
                }
            }
        }
    }

    private static void handleBookAppointment(Scanner scanner, AppointmentService appointmentService) {
        try {
            System.out.println("\n========== BOOK APPOINTMENT ==========");
            System.out.print("Enter Patient ID: ");
            int patientId = Integer.parseInt(scanner.nextLine().strip());

            System.out.print("Enter Doctor ID: ");
            int doctorId = Integer.parseInt(scanner.nextLine().strip());

            System.out.print("Enter Date (YYYY-MM-DD): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().strip());

            System.out.print("Enter Time (HH:MM): ");
            LocalTime time = LocalTime.parse(scanner.nextLine().strip());


            BookingOutcome outcome = appointmentService.bookAppointment(patientId, doctorId, date, time);
            switch (outcome) {
                case BookingOutcome.Success s ->
                        System.out.println(appointmentService.formatConfirmation(s.appointment()));
                case BookingOutcome.DuplicateSlot d ->
                        System.out.println("Booking Failed: " + d.message());
                case BookingOutcome.NotFound nf ->
                        System.out.println("Booking Failed: " + nf.message());
            }
        } catch (NumberFormatException e) {
            System.out.println("Booking Failed: Patient ID and Doctor ID must be numeric.");
        } catch (DateTimeParseException e) {
            System.out.println("Booking Failed: Use YYYY-MM-DD for date (e.g., 2026-12-10) and HH:MM for time (e.g., 10:30).");
        }
    }
}
