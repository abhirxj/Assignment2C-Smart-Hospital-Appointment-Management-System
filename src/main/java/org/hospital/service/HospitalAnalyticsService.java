package org.hospital.service;

import org.hospital.model.Appointment;
import org.hospital.model.AppointmentStatus;
import org.hospital.repository.HospitalDataStore;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class HospitalAnalyticsService {

    private final HospitalDataStore dataStore;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public HospitalAnalyticsService(HospitalDataStore dataStore) {
        this.dataStore = dataStore;
    }


    public String generateHospitalReport() {
        var appointments = List.copyOf(dataStore.getAppointments());

        long totalAppointments = appointments.size();
        long bookedCount = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.BOOKED)
                .count();
        long cancelledCount = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.CANCELLED)
                .count();

        double totalRevenue = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.BOOKED)
                .collect(Collectors.summingDouble(Appointment::fee));

        Map<String, Long> doctorWiseCounts = appointments.stream()
                .collect(Collectors.groupingBy(
                        Appointment::doctorName,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        String topDoctor = doctorWiseCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue(Comparator.naturalOrder()))
                .map(entry -> entry.getKey() + " (" + entry.getValue() + " appointments)")
                .orElse("N/A");

        var doctorBreakdown = new StringBuilder();
        if (doctorWiseCounts.isEmpty()) {
            doctorBreakdown.append("No appointments recorded yet.\n");
        } else {
            doctorWiseCounts.forEach((doc, count) ->
                    doctorBreakdown.append(String.format("%-10s : %d%n", doc, count)));
        }

        return """
                ========== HOSPITAL REPORT ==========
                Total Appointments   : %d
                Booked Appointments  : %d
                Cancelled            : %d
                Total Revenue        : Rs.%.0f
                Top Doctor           : %s
                Doctor Wise Appointments:
                %sReport Generated Successfully!""".formatted(
                totalAppointments,
                bookedCount,
                cancelledCount,
                totalRevenue,
                topDoctor,
                doctorBreakdown.toString()
        );
    }



    public CompletableFuture<Void> generateAsyncReport() {
        var snapshot = List.copyOf(dataStore.getAppointments());

        // Task 1 (Callable + Future via ExecutorService): Appointment Statistics
        Callable statsTask = () -> {
            Thread.sleep(300);
            long total = snapshot.size();
            long booked = snapshot.stream()
                    .filter(a -> a.status() == AppointmentStatus.BOOKED)
                    .count();
            long cancelled = snapshot.stream()
                    .filter(a -> a.status() == AppointmentStatus.CANCELLED)
                    .count();
            return Map.of("total", total, "booked", booked, "cancelled", cancelled);
        };
        Future statsFuture = executor.submit(statsTask);

        CompletableFuture statsChain = CompletableFuture.supplyAsync(() -> {
            try {
                return statsFuture.get();
            } catch (InterruptedException | ExecutionException e) {
                throw new CompletionException(e);
            }
        }, executor);


        CompletableFuture revenueFuture = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return snapshot.stream()
                    .filter(a -> a.status() == AppointmentStatus.BOOKED)
                    .mapToDouble(Appointment::fee)
                    .sum();
        }, executor);

        return statsChain
                .thenCombine(revenueFuture, (statsObj, revenueObj) -> {
                    @SuppressWarnings("unchecked")
                    Map<String, Long> stats = (Map<String, Long>) statsObj;
                    double revenue = (Double) revenueObj;

                    Map<String, Long> doctorCounts = snapshot.stream()
                            .collect(Collectors.groupingBy(
                                    Appointment::doctorName,
                                    LinkedHashMap::new,
                                    Collectors.counting()
                            ));

                    var doctorLines = new StringBuilder();
                    doctorCounts.forEach((doc, count) ->
                            doctorLines.append(String.format("%-10s : %d%n", doc, count)));

                    return """
                            
                            ========== ASYNC HOSPITAL REPORT ==========
                            Total Appointments   : %d
                            Booked Appointments  : %d
                            Cancelled            : %d
                            Total Revenue        : Rs.%.0f
                            Doctor Wise Appointments:
                            %sAsync Report Generated Successfully!""".formatted(
                            stats.get("total"),
                            stats.get("booked"),
                            stats.get("cancelled"),
                            revenue,
                            doctorLines.isEmpty() ? "No appointments recorded.\n" : doctorLines.toString()
                    );
                })
                .thenApply(raw -> raw.toString().strip())
                .thenAccept(report -> System.out.println("\n" + report));
    }

    public void shutdown() {
        executor.shutdown();
    }
}