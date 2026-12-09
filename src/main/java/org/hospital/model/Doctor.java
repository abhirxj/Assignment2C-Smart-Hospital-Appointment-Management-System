package org.hospital.model;

public record Doctor(
        int id,
        String name,
        String specialization,
        double fee
) {
    @Override
    public String toString() {
        return String.format("ID: %d | %-10s | %-14s | Fee: Rs.%.0f", id, name, specialization, fee);
    }
}
