package com.ticketflow.bookingservice.exceptions;

/** event-service is unreachable, too slow or failing: returned as a 503, never as a success. */
public class UpstreamUnavailableException extends RuntimeException {

    public UpstreamUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
