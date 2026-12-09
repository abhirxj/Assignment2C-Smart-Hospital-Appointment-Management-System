package org.hospital.model;

public sealed interface BookingOutcome
        permits BookingOutcome.Success, BookingOutcome.DuplicateSlot, BookingOutcome.NotFound {

    record Success(Appointment appointment) implements BookingOutcome {}
    record DuplicateSlot(String message) implements BookingOutcome {}
    record NotFound(String message) implements BookingOutcome {}
}
