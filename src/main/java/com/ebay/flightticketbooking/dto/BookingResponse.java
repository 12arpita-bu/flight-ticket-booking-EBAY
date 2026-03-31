package com.ebay.flightticketbooking.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class BookingResponse {

    private long bookingId;
    private String flightNumber;
    private String passengerName;
    private String passengerEmail;
    private String status;
    private LocalDateTime bookingTime;
}
