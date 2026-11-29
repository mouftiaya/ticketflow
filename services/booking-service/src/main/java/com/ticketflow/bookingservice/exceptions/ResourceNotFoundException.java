package com.ticketflow.bookingservice.exceptions;

/** The remote resource (the event) does not exist: returned to the client as a 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
