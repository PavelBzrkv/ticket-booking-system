package com.example.booking_service.exception;

public class SeatAlreadyExistsException extends RuntimeException {

    public SeatAlreadyExistsException(String message) {
        super(message);
    }
}
