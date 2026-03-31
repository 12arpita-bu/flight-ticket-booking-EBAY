package com.ebay.flightticketbooking.repository;

import com.ebay.flightticketbooking.model.Booking;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class BookingRepository {

    private final Map<Long, Booking> bookings = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Booking save(Booking booking) {
        long id = idGenerator.getAndIncrement();
        booking.setId(id);
        bookings.put(id, booking);
        return booking;
    }

    public Optional<Booking> findById(long id) {
        return Optional.ofNullable(bookings.get(id));
    }
}
