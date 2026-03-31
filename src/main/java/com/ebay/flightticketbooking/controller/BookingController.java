package com.ebay.flightticketbooking.controller;

import com.ebay.flightticketbooking.dto.BookingRequest;
import com.ebay.flightticketbooking.dto.BookingResponse;
import com.ebay.flightticketbooking.dto.FlightResponse;
import com.ebay.flightticketbooking.model.Flight;
import com.ebay.flightticketbooking.repository.FlightRepository;
import com.ebay.flightticketbooking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;
    private final FlightRepository flightRepository;

    public BookingController(BookingService bookingService, FlightRepository flightRepository) {
        this.bookingService = bookingService;
        this.flightRepository = flightRepository;
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> bookFlight(@Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.bookFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/flights")
    public ResponseEntity<List<FlightResponse>> getFlights() {
        List<FlightResponse> flights = flightRepository.findAll().stream()
                .map(this::toFlightResponse)
                .toList();
        return ResponseEntity.ok(flights);
    }

    private FlightResponse toFlightResponse(Flight flight) {
        return FlightResponse.builder()
                .flightNumber(flight.getFlightNumber())
                .totalSeats(flight.getTotalSeats())
                .availableSeats(flight.getAvailableSeats().get())
                .build();
    }
}
