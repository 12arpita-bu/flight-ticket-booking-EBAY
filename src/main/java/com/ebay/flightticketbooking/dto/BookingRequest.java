package com.ebay.flightticketbooking.dto;

import lombok.Data;

@Data
public class BookingRequest {

    private String flightNumber;
    private String passengerName;
    private String passengerEmail;
}
