package com.example.booking_service.exception;

public class SeatAlreadyBookingException extends RuntimeException {

    public SeatAlreadyBookingException(String message) {
        super(message);
    }
}
