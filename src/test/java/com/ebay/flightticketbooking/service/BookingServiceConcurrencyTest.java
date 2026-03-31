package com.ebay.flightticketbooking.service;

import com.ebay.flightticketbooking.dto.BookingRequest;
import com.ebay.flightticketbooking.dto.BookingResponse;
import com.ebay.flightticketbooking.exception.NoSeatsAvailableException;
import com.ebay.flightticketbooking.model.Flight;
import com.ebay.flightticketbooking.repository.BookingRepository;
import com.ebay.flightticketbooking.repository.FlightRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingServiceConcurrencyTest {

    @Test
    void testConcurrentBooking_OnlyOneSucceedsForLastSeat() throws InterruptedException {
        Flight flight = new Flight(1L, "TEST01", 1);
        FlightRepository flightRepository = new FlightRepository() {
            @Override
            public Optional<Flight> findByFlightNumber(String flightNumber) {
                return Optional.of(flight);
            }
        };
        BookingRepository bookingRepository = new BookingRepository();
        BookingService bookingService = new BookingService(flightRepository, bookingRepository);

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        List<BookingResponse> successes = Collections.synchronizedList(new ArrayList<>());
        List<NoSeatsAvailableException> failures = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    BookingRequest request = new BookingRequest();
                    request.setFlightNumber("TEST01");
                    request.setPassengerName("Passenger " + index);
                    request.setPassengerEmail("passenger" + index + "@test.com");
                    BookingResponse response = bookingService.bookFlight(request);
                    successes.add(response);
                } catch (NoSeatsAvailableException e) {
                    failures.add(e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
        executor.shutdown();

        assertEquals(1, successes.size(), "Exactly 1 booking should succeed for the last seat");
        assertEquals(9, failures.size(), "9 bookings should fail with NoSeatsAvailableException");
        assertEquals(0, flight.getAvailableSeats().get(), "Available seats should be exactly 0");
    }
}
