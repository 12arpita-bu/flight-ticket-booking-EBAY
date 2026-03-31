package com.ebay.flightticketbooking.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class Booking {

    private long id;
    private String flightNumber;
    private String passengerName;
    private String passengerEmail;
    private LocalDateTime bookingTime;
}
