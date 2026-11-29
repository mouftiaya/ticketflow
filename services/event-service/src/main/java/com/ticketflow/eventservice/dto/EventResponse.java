package com.ticketflow.eventservice.dto;

import com.ticketflow.eventservice.entities.Event;
import java.math.BigDecimal;
import java.time.Instant;

public record EventResponse(
        Long id,
        String title,
        String city,
        String venue,
        Instant eventDate,
        BigDecimal price,
        int capacity) {

    public static EventResponse from(Event e) {
        return new EventResponse(e.getId(), e.getTitle(), e.getCity(), e.getVenue(),
                e.getEventDate(), e.getPrice(), e.getCapacity());
    }
}
