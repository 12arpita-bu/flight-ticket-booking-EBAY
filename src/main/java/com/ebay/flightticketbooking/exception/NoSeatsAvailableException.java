package com.ebay.flightticketbooking.exception;

public class NoSeatsAvailableException extends RuntimeException {

    public NoSeatsAvailableException(String flightNumber) {
        super("No seats available on flight: " + flightNumber);
    }
}
