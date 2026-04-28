package hotel;

import org.example.Customer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void testCustomerDetails() {
        Customer customer = new Customer(12345, "Alice", "987654321", 25);

        assertEquals(12345, customer.getSsn());
        assertEquals("Alice", customer.getName());
        assertEquals("987654321", customer.getPhone());
        assertEquals(25, customer.getAge());
    }

    @Test
    void testInvalidAge() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
                new Customer(67890, "Bob", "123123123", -5)); // Invalid age

        assertTrue(exception.getMessage().contains("Age must be positive"));
    }

    @Test
    void testNullOrEmptyName() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> 
                new Customer(54321, "", "555666777", 30)); // Empty name

        assertTrue(exception.getMessage().contains("Name cannot be empty"));

        Exception exception2 = assertThrows(IllegalArgumentException.class, () -> 
                new Customer(98765, null, "999888777", 40)); // Null name

        assertTrue(exception2.getMessage().contains("Name cannot be null"));
    }
}
