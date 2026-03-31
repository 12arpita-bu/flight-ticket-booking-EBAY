# Flight Ticket Booking API

A REST API for booking flight tickets, built with Spring Boot and Java.

## How to Run

### Prerequisites
- Java 17+

### Start the Service
```bash
./mvnw spring-boot:run
```
The application starts on `http://localhost:8080`.

### Run Tests
```bash
./mvnw test
```

## API Endpoints

### Book a Flight
```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "EK501",
    "passengerName": "John Doe",
    "passengerEmail": "john@example.com"
  }'
```

**Success Response (201 Created):**
```json
{
  "bookingId": 1,
  "flightNumber": "EK501",
  "passengerName": "John Doe",
  "passengerEmail": "john@example.com",
  "status": "CONFIRMED",
  "bookingTime": "2026-03-31T10:15:30"
}
```

**Flight Not Found (404):**
```json
{
  "timestamp": "2026-03-31T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Flight not found: INVALID"
}
```

**No Seats Available (409 Conflict):**
```json
{
  "timestamp": "2026-03-31T10:15:30",
  "status": 409,
  "error": "Conflict",
  "message": "No seats available on flight: AA404"
}
```

### List Available Flights
```bash
curl http://localhost:8080/api/flights
```

**Response (200 OK):**
```json
[
  { "flightNumber": "EK501", "totalSeats": 150, "availableSeats": 150 },
  { "flightNumber": "BA202", "totalSeats": 200, "availableSeats": 200 },
  { "flightNumber": "LH303", "totalSeats": 180, "availableSeats": 180 },
  { "flightNumber": "AA404", "totalSeats": 50, "availableSeats": 50 }
]
```

## Available Flights

| Flight Number | Total Seats |
|---------------|-------------|
| EK501         | 150         |
| BA202         | 200         |
| LH303         | 180         |
| AA404         | 50          |

## What I Would Improve With More Time

- **Idempotency**: Prevent duplicate bookings for the same passenger on the same flight
- **Pagination**: Add pagination support for the flights listing endpoint
- **Cancel/refund API**: Allow passengers to cancel their bookings and free up seats
- **Flight management API**: Add endpoints to create, update, and delete flights
- **Persistent storage**: Replace in-memory storage with a database (e.g., H2 or PostgreSQL)
- **API documentation**: Add OpenAPI/Swagger documentation
- **Logging**: Add structured logging for booking operations
