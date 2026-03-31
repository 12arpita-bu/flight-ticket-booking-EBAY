package com.ebay.flightticketbooking.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FlightResponse {

    private String flightNumber;
    private int totalSeats;
    private int availableSeats;
}
