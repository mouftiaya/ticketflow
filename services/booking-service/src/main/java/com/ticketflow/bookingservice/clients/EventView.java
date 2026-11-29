package com.ticketflow.bookingservice.clients;

import java.math.BigDecimal;
import java.time.Instant;

/** Mirror of the JSON returned by GET /api/events/{id}: same fields, nothing invented. */
public record EventView(
        Long id,
        String title,
        String city,
        String venue,
        Instant eventDate,
        BigDecimal price,
        int capacity) {
}
