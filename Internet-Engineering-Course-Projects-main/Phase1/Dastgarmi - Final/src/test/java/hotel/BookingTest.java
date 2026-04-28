package hotel;

import org.example.Booking;
import org.example.Customer;
import org.example.Room;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

class BookingTest {

    @Test
    void testStayDuration() {
        LocalDateTime checkIn = LocalDateTime.of(2025, 2, 18, 14, 0); // 2 PM check-in
        LocalDateTime checkOut = LocalDateTime.of(2025, 2, 20, 14, 0); // 11 AM check-out
        Booking booking = new Booking(1, new Customer(123, "John", "123456789", 30), new Room(101, 2), checkIn, checkOut);

        assertEquals(2, booking.getStayDurationInDays(), "Stay duration should be 2 days");
    }

    @Test
    void testInvalidBookingDates() {
        LocalDateTime checkIn = LocalDateTime.of(2025, 2, 20, 15, 0); // 3 PM check-in
        LocalDateTime checkOut = LocalDateTime.of(2025, 2, 18, 10, 0); // 10 AM check-out (Invalid)

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                new Booking(2, new Customer(124, "Alice", "987654321", 25), new Room(102, 3), checkIn, checkOut));

        assertTrue(exception.getMessage().contains("Check-out date must be after check-in date"));
    }

    @Test
    void testBookerNotFound() {
        LocalDateTime checkIn = LocalDateTime.of(2025, 3, 10, 12, 0);
        LocalDateTime checkOut = LocalDateTime.of(2025, 3, 15, 10, 0);

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                new Booking(3, null, new Room(103, 2), checkIn, checkOut));

        assertTrue(exception.getMessage().contains("Booker cannot be null"));
    }

    @Test
    void testRoomNotFound() {
        LocalDateTime checkIn = LocalDateTime.of(2025, 4, 5, 14, 0);
        LocalDateTime checkOut = LocalDateTime.of(2025, 4, 10, 10, 0);

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                new Booking(4, new Customer(125, "Emma", "555444333", 28), null, checkIn, checkOut));

        assertTrue(exception.getMessage().contains("Room cannot be null"));
    }
}