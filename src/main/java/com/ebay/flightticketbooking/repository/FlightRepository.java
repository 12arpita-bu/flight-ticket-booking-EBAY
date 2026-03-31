package com.ebay.flightticketbooking.repository;

import com.ebay.flightticketbooking.model.Flight;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class FlightRepository {

    private final Map<String, Flight> flights = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        flights.put("EK501", new Flight(1L, "EK501", 150));
        flights.put("BA202", new Flight(2L, "BA202", 200));
        flights.put("LH303", new Flight(3L, "LH303", 180));
        flights.put("AA404", new Flight(4L, "AA404", 50));
    }

    public Optional<Flight> findByFlightNumber(String flightNumber) {
        return Optional.ofNullable(flights.get(flightNumber));
    }

    public List<Flight> findAll() {
        return new ArrayList<>(flights.values());
    }
}
