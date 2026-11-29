package com.ticketflow.eventservice.service;

import com.ticketflow.eventservice.entities.Event;
import com.ticketflow.eventservice.exceptions.EventNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class EventService {

    // In-memory catalogue for TP4: ids 1, 2 and 3 exist, any other id is absent.
    private final Map<Long, Event> events = Map.of(
            1L, new Event(1L, "Spring Concert", "Casablanca", "Mohammed V Theatre",
                    Instant.parse("2027-03-20T19:00:00Z"), new BigDecimal("250.00"), 500),
            2L, new Event(2L, "Jazz Festival", "Rabat", "Chellah Gardens",
                    Instant.parse("2027-05-10T18:00:00Z"), new BigDecimal("180.00"), 1200),
            3L, new Event(3L, "Gala Match", "Marrakech", "Grand Stade",
                    Instant.parse("2027-06-05T20:00:00Z"), new BigDecimal("120.00"), 30000));

    public Event get(Long id) {
        Event event = events.get(id);
        if (event == null) {
            throw new EventNotFoundException(id);
        }
        return event;
    }
}
