package org.hospital.service;

import org.hospital.model.Doctor;
import org.hospital.model.Patient;
import org.hospital.repository.HospitalDataStore;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class DoctorPatientService {


    private final Consumer<Doctor> doctorPrinter = System.out::println;


    private final Function<Doctor, String> doctorSummaryMapper =
            doc -> doc.name() + " (" + doc.specialization() + ") - Rs." + (int) doc.fee();


    private final Supplier<String> noDoctorsFoundMessage =
            () -> "No doctors matched the given criteria.";


    public void displayAllDoctors() {
        System.out.println("\n========== ALL DOCTORS ==========");
        HospitalDataStore.DOCTORS.forEach(doctorPrinter);
    }


    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            return List.of();
        }
        String cleanQuery = specialization.strip().toLowerCase();
        Predicate<Doctor> matchesSpec = doc -> doc.specialization().toLowerCase().contains(cleanQuery);

        return HospitalDataStore.DOCTORS.stream()
                .filter(matchesSpec)
                .toList();
    }


    public Optional<Patient> searchPatientById(int patientId) {
        return Optional.ofNullable(HospitalDataStore.PATIENT_MAP.get(patientId));
    }


    public List<Doctor> getDoctorsAboveFee(double minFee) {
        Predicate<Doctor> highFeePredicate = doc -> doc.fee() > minFee;
        return HospitalDataStore.DOCTORS.stream()
                .filter(highFeePredicate)
                .toList();
    }


    public List<Doctor> getDoctorsSortedByFee(boolean ascending) {
        Comparator<Doctor> comparator = Comparator.comparingDouble(Doctor::fee);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        return HospitalDataStore.DOCTORS.stream()
                .sorted(comparator)
                .toList();
    }

    public void printDoctorSummaries(List<Doctor> doctors) {
        if (doctors.isEmpty()) {
            System.out.println(noDoctorsFoundMessage.get());
            return;
        }
        doctors.stream()
                .map(doctorSummaryMapper)
                .forEach(System.out::println);
    }
}