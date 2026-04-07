package bcu.cmp5332.bookingsystem.test;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import org.junit.Before;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

/**
 * JUnit test class for Flight model.
 * Tests the new properties added: capacity, basePrice, and related functionality.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class FlightTest {
    
    private Flight testFlight;
    private Customer testCustomer;
    private LocalDate testDate;
    
    /**
     * Set up test objects before each test method.
     */
    @Before
    public void setUp() {
        testDate = LocalDate.of(2020, 11, 11);
        testFlight = new Flight(1, "BA123", "London", "Paris", testDate);
        testCustomer = new Customer(1, "John Doe", "1234567890", "john@example.com");
    }
    
    /**
     * Test that capacity property is set correctly.
     */
    @Test
    public void testCapacityProperty() {
        // Test default capacity
        assertEquals(100, testFlight.getCapacity());
        
        // Test setting custom capacity
        testFlight.setCapacity(150);
        assertEquals(150, testFlight.getCapacity());
    }
    
    /**
     * Test that base price property is set correctly.
     */
    @Test
    public void testBasePriceProperty() {
        // Test default base price
        assertEquals(100.0, testFlight.getBasePrice(), 0.01);
        
        // Test setting custom price
        testFlight.setBasePrice(250.50);
        assertEquals(250.50, testFlight.getBasePrice(), 0.01);
    }
    
    /**
     * Test adding passengers within capacity limit.
     */
    @Test
    public void testAddPassengerWithinCapacity() throws FlightBookingSystemException {
        testFlight.setCapacity(2);
        
        Customer customer2 = new Customer(2, "Jane Smith", "0987654321", "jane@example.com");
        
        testFlight.addPassenger(testCustomer);
        testFlight.addPassenger(customer2);
        
        assertEquals(2, testFlight.getPassengers().size());
        assertEquals(0, testFlight.getAvailableSeats());
    }
    
    /**
     * Test that adding passenger beyond capacity throws exception.
     */
    @Test(expected = FlightBookingSystemException.class)
    public void testAddPassengerExceedingCapacity() throws FlightBookingSystemException {
        testFlight.setCapacity(1);
        
        Customer customer2 = new Customer(2, "Jane Smith", "0987654321", "jane@example.com");
        
        testFlight.addPassenger(testCustomer);
        testFlight.addPassenger(customer2); // Should throw exception
    }
    
    /**
     * Test available seats calculation.
     */
    @Test
    public void testAvailableSeats() throws FlightBookingSystemException {
        testFlight.setCapacity(5);
        
        assertEquals(5, testFlight.getAvailableSeats());
        
        testFlight.addPassenger(testCustomer);
        assertEquals(4, testFlight.getAvailableSeats());
    }
    
    /**
     * Test removing passenger from flight.
     */
    @Test
    public void testRemovePassenger() throws FlightBookingSystemException {
        testFlight.setCapacity(5);
        testFlight.addPassenger(testCustomer);
        
        assertEquals(4, testFlight.getAvailableSeats());
        
        testFlight.removePassenger(testCustomer);
        assertEquals(5, testFlight.getAvailableSeats());
    }
    
    /**
     * Test dynamic pricing calculation.
     */
    @Test
    public void testDynamicPricing() {
        testFlight.setBasePrice(100.0);
        testFlight.setCapacity(100);
        
        LocalDate currentDate = LocalDate.of(2020, 11, 5); // 6 days before departure
        
        double price = testFlight.calculatePrice(currentDate);
        
        // Price should be higher than base price due to proximity to departure
        assertTrue(price > 100.0);
    }
    
    /**
     * Test soft delete functionality.
     */
    @Test
    public void testSoftDelete() {
        assertFalse(testFlight.isDeleted());
        
        testFlight.setDeleted(true);
        assertTrue(testFlight.isDeleted());
    }
    
    /**
     * Test flight class property.
     */
    @Test
    public void testFlightClass() {
        assertEquals("Economy", testFlight.getFlightClass());
        
        testFlight.setFlightClass("Business");
        assertEquals("Business", testFlight.getFlightClass());
    }
    
    /**
     * Test return flight property.
     */
    @Test
    public void testReturnFlight() {
        assertFalse(testFlight.isReturnFlight());
        
        testFlight.setReturnFlight(true);
        assertTrue(testFlight.isReturnFlight());
    }
}