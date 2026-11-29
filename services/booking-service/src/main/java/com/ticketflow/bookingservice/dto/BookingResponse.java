package com.ticketflow.bookingservice.dto;

import java.util.UUID;

/** Bookings are not persisted at TP4, so the response is built directly by the service. */
public record BookingResponse(
        UUID id,
        Long customerId,
        Long eventId,
        String eventTitle,
        int quantity,
        String status) {
}
