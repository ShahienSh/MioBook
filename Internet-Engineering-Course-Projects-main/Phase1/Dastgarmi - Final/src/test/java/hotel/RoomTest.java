package hotel;

import org.example.Room;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    @Test
    void testRoomCapacity() {
        Room room = new Room(101, 2);

        assertEquals(101, room.getId());
        assertEquals(2, room.getCapacity());
    }

    @Test
    void testInvalidRoomCapacity() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
                new Room(102, 0)); // Invalid room capacity (zero)

        assertTrue(exception.getMessage().contains("Room capacity must be greater than zero"));

        Exception exception2 = assertThrows(IllegalArgumentException.class, () -> 
                new Room(103, -3)); // Invalid room capacity (negative)

        assertTrue(exception2.getMessage().contains("Room capacity must be greater than zero"));
    }

    @Test
    void testValidRoomCreation() {
        Room room = new Room(202, 4);

        assertEquals(202, room.getId());
        assertEquals(4, room.getCapacity());
    }
}
