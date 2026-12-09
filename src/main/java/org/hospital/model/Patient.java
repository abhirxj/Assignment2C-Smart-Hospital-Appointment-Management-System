package org.hospital.model;

public record Patient(
        int id,
        String name,
        int age,
        String phone
) {
    @Override
    public String toString() {
        return String.format("ID: %d | Name: %-10s | Age: %d | Phone: %s", id, name, age, phone);
    }
}
