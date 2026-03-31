package com.ebay.flightticketbooking.service;

import com.ebay.flightticketbooking.dto.BookingRequest;
import com.ebay.flightticketbooking.dto.BookingResponse;
import com.ebay.flightticketbooking.exception.FlightNotFoundException;
import com.ebay.flightticketbooking.exception.NoSeatsAvailableException;
import com.ebay.flightticketbooking.model.Booking;
import com.ebay.flightticketbooking.model.Flight;
import com.ebay.flightticketbooking.repository.BookingRepository;
import com.ebay.flightticketbooking.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class BookingService {

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;

    public BookingService(FlightRepository flightRepository, BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
    }

    public BookingResponse bookFlight(BookingRequest request) {
        if (request.getFlightNumber() == null || request.getFlightNumber().isBlank()) {
            throw new IllegalArgumentException("Flight number is required");
        }
        if (request.getPassengerName() == null || request.getPassengerName().isBlank()) {
            throw new IllegalArgumentException("Passenger name is required");
        }

        Flight flight = flightRepository.findByFlightNumber(request.getFlightNumber())
                .orElseThrow(() -> new FlightNotFoundException(request.getFlightNumber()));

        int remaining = flight.getAvailableSeats().decrementAndGet();
        if (remaining < 0) {
            flight.getAvailableSeats().incrementAndGet();
            throw new NoSeatsAvailableException(request.getFlightNumber());
        }

        Booking booking = Booking.builder()
                .flightNumber(flight.getFlightNumber())
                .passengerName(request.getPassengerName())
                .passengerEmail(request.getPassengerEmail())
                .bookingTime(LocalDateTime.now())
                .build();

        booking = bookingRepository.save(booking);

        return BookingResponse.builder()
                .bookingId(booking.getId())
                .flightNumber(booking.getFlightNumber())
                .passengerName(booking.getPassengerName())
                .passengerEmail(booking.getPassengerEmail())
                .status("CONFIRMED")
                .bookingTime(booking.getBookingTime())
                .build();
    }
}
