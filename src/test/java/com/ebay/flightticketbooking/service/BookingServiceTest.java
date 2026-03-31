package com.ebay.flightticketbooking.service;

import com.ebay.flightticketbooking.dto.BookingRequest;
import com.ebay.flightticketbooking.dto.BookingResponse;
import com.ebay.flightticketbooking.exception.FlightNotFoundException;
import com.ebay.flightticketbooking.exception.NoSeatsAvailableException;
import com.ebay.flightticketbooking.model.Booking;
import com.ebay.flightticketbooking.model.Flight;
import com.ebay.flightticketbooking.repository.BookingRepository;
import com.ebay.flightticketbooking.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private BookingRequest validRequest;
    private Flight flight;

    @BeforeEach
    void setUp() {
        validRequest = new BookingRequest();
        validRequest.setFlightNumber("EK501");
        validRequest.setPassengerName("John Doe");
        validRequest.setPassengerEmail("john@example.com");

        flight = new Flight(1L, "EK501", 150);
    }

    @Test
    void testBookFlight_Success() {
        when(flightRepository.findByFlightNumber("EK501")).thenReturn(Optional.of(flight));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(1L);
            return booking;
        });

        BookingResponse response = bookingService.bookFlight(validRequest);

        assertNotNull(response);
        assertEquals(1L, response.getBookingId());
        assertEquals("EK501", response.getFlightNumber());
        assertEquals("John Doe", response.getPassengerName());
        assertEquals("CONFIRMED", response.getStatus());
        assertNotNull(response.getBookingTime());
    }

    @Test
    void testBookFlight_FlightNotFound() {
        when(flightRepository.findByFlightNumber("INVALID")).thenReturn(Optional.empty());

        BookingRequest request = new BookingRequest();
        request.setFlightNumber("invalid");
        request.setPassengerName("John Doe");

        assertThrows(FlightNotFoundException.class, () -> bookingService.bookFlight(request));
    }

    @Test
    void testBookFlight_NoSeatsAvailable() {
        Flight fullFlight = new Flight(1L, "EK501", 0);
        when(flightRepository.findByFlightNumber("EK501")).thenReturn(Optional.of(fullFlight));

        assertThrows(NoSeatsAvailableException.class, () -> bookingService.bookFlight(validRequest));
    }

    @Test
    void testBookFlight_CaseInsensitiveFlightNumber() {
        when(flightRepository.findByFlightNumber("EK501")).thenReturn(Optional.of(flight));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(1L);
            return booking;
        });

        BookingRequest request = new BookingRequest();
        request.setFlightNumber("ek501");
        request.setPassengerName("Jane Doe");
        request.setPassengerEmail("jane@example.com");

        BookingResponse response = bookingService.bookFlight(request);

        assertEquals("EK501", response.getFlightNumber());
        assertEquals("CONFIRMED", response.getStatus());
    }
}
