package com.ticketflow.eventservice.entities;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event as stored in the in-memory catalogue used by TP4.
 * It becomes a JPA entity when the catalogue gets a database.
 */
public class Event {

    private final Long id;
    private final String title;
    private final String city;
    private final String venue;
    private final Instant eventDate;
    private final BigDecimal price;
    private final int capacity;

    public Event(Long id, String title, String city, String venue,
                 Instant eventDate, BigDecimal price, int capacity) {
        this.id = id;
        this.title = title;
        this.city = city;
        this.venue = venue;
        this.eventDate = eventDate;
        this.price = price;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCity() {
        return city;
    }

    public String getVenue() {
        return venue;
    }

    public Instant getEventDate() {
        return eventDate;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getCapacity() {
        return capacity;
    }
}
