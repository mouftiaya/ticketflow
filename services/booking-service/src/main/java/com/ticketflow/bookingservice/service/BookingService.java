package com.ticketflow.bookingservice.service;

import com.ticketflow.bookingservice.clients.EventClient;
import com.ticketflow.bookingservice.clients.EventView;
import com.ticketflow.bookingservice.dto.BookingRequest;
import com.ticketflow.bookingservice.dto.BookingResponse;
import com.ticketflow.bookingservice.exceptions.BookingRuleException;
import com.ticketflow.bookingservice.exceptions.ResourceNotFoundException;
import com.ticketflow.bookingservice.exceptions.UpstreamUnavailableException;
import feign.FeignException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final EventClient eventClient;

    public BookingService(EventClient eventClient) {
        this.eventClient = eventClient;
    }

    public BookingResponse create(BookingRequest r) {
        EventView event = fetchEvent(r.eventId());
        // Only fields really present in EventView are used.
        if (r.quantity() > event.capacity()) {
            throw new BookingRuleException("Requested quantity " + r.quantity()
                    + " exceeds the capacity " + event.capacity());
        }
        log.info("Booking for event {} ({})", event.id(), event.title());
        return new BookingResponse(UUID.randomUUID(), r.customerId(), event.id(),
                event.title(), r.quantity(), "PENDING");
    }

    // Synchronous GET: a remote 404 stays a 404, any other failure becomes a 503.
    // A remote error is never turned into a success, and there is no automatic retry.
    private EventView fetchEvent(Long eventId) {
        try {
            return eventClient.getById(eventId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Event " + eventId + " not found");
        } catch (FeignException e) {
            log.warn("Call to event-service failed: status {}", e.status());
            throw new UpstreamUnavailableException("event-service is unavailable", e);
        }
    }
}
