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
        String flightNumber = request.getFlightNumber().toUpperCase();

        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new FlightNotFoundException(flightNumber));

        int remaining = flight.getAvailableSeats().decrementAndGet();
        if (remaining < 0) {
            flight.getAvailableSeats().incrementAndGet();
            throw new NoSeatsAvailableException(flightNumber);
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
