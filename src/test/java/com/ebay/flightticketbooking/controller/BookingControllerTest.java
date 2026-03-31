package com.ebay.flightticketbooking.controller;

import com.ebay.flightticketbooking.dto.BookingRequest;
import com.ebay.flightticketbooking.dto.BookingResponse;
import com.ebay.flightticketbooking.exception.FlightNotFoundException;
import com.ebay.flightticketbooking.exception.NoSeatsAvailableException;
import com.ebay.flightticketbooking.model.Flight;
import com.ebay.flightticketbooking.repository.FlightRepository;
import com.ebay.flightticketbooking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private FlightRepository flightRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testBookFlight_Returns201() throws Exception {
        BookingResponse response = BookingResponse.builder()
                .bookingId(1L)
                .flightNumber("EK501")
                .passengerName("John Doe")
                .passengerEmail("john@example.com")
                .status("CONFIRMED")
                .bookingTime(LocalDateTime.now())
                .build();

        when(bookingService.bookFlight(any(BookingRequest.class))).thenReturn(response);

        BookingRequest request = new BookingRequest();
        request.setFlightNumber("EK501");
        request.setPassengerName("John Doe");
        request.setPassengerEmail("john@example.com");

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.flightNumber").value("EK501"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void testBookFlight_FlightNotFound_Returns404() throws Exception {
        when(bookingService.bookFlight(any(BookingRequest.class)))
                .thenThrow(new FlightNotFoundException("INVALID"));

        BookingRequest request = new BookingRequest();
        request.setFlightNumber("INVALID");
        request.setPassengerName("John Doe");

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Flight not found: INVALID"));
    }

    @Test
    void testBookFlight_NoSeats_Returns409() throws Exception {
        when(bookingService.bookFlight(any(BookingRequest.class)))
                .thenThrow(new NoSeatsAvailableException("AA404"));

        BookingRequest request = new BookingRequest();
        request.setFlightNumber("AA404");
        request.setPassengerName("John Doe");

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("No seats available on flight: AA404"));
    }

    @Test
    void testBookFlight_ValidationError_Returns400() throws Exception {
        BookingRequest request = new BookingRequest();
        request.setFlightNumber("");
        request.setPassengerName("");

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void testGetFlights_Returns200() throws Exception {
        List<Flight> flights = List.of(
                new Flight(1L, "EK501", 150),
                new Flight(2L, "BA202", 200)
        );
        when(flightRepository.findAll()).thenReturn(flights);

        mockMvc.perform(get("/api/flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].flightNumber").value("EK501"))
                .andExpect(jsonPath("$[0].totalSeats").value(150))
                .andExpect(jsonPath("$[0].availableSeats").value(150));
    }
}
