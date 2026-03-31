package com.ebay.flightticketbooking.model;

import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.atomic.AtomicInteger;

@Getter
@Setter
public class Flight {

    private long id;
    private String flightNumber;
    private int totalSeats;
    private AtomicInteger availableSeats;

    public Flight(long id, String flightNumber, int totalSeats) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.totalSeats = totalSeats;
        this.availableSeats = new AtomicInteger(totalSeats);
    }
}
