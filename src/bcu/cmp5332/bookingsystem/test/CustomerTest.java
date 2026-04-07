package bcu.cmp5332.bookingsystem.test;

import bcu.cmp5332.bookingsystem.model.Booking;

import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import org.junit.Before;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

/**
 * JUnit test class for Customer model.
 * Tests the new email property and other customer functionality.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class CustomerTest {
    
    private Customer testCustomer;
    private Flight testFlight;
    
    /**
     * Set up test objects before each test method.
     */
    @Before
    public void setUp() {
        testCustomer = new Customer(1, "John Doe", "1234567890", "john@example.com");
        testFlight = new Flight(1, "BA123", "London", "Paris", LocalDate.of(2020, 12, 1));
    }
    
    /**
     * Test that email property is set correctly during construction.
     */
    @Test
    public void testEmailProperty() {
        assertEquals("john@example.com", testCustomer.getEmail());
    }
    
    /**
     * Test setting email property.
     */
    @Test
    public void testSetEmail() {
        testCustomer.setEmail("newemail@example.com");
        assertEquals("newemail@example.com", testCustomer.getEmail());
    }
    
    /**
     * Test basic customer properties.
     */
    @Test
    public void testBasicProperties() {
        assertEquals(1, testCustomer.getId());
        assertEquals("John Doe", testCustomer.getName());
        assertEquals("1234567890", testCustomer.getPhone());
    }
    
    /**
     * Test adding a booking to customer.
     */
    @Test
    public void testAddBooking() {
        Booking booking = new Booking(testCustomer, testFlight, LocalDate.now());
        
        assertEquals(0, testCustomer.getBookings().size());
        
        testCustomer.addBooking(booking);
        
        assertEquals(1, testCustomer.getBookings().size());
        assertEquals(booking, testCustomer.getBookings().get(0));
    }
    
    /**
     * Test multiple bookings for a customer.
     */
    @Test
    public void testMultipleBookings() {
        Flight flight2 = new Flight(2, "BA456", "Paris", "Rome", LocalDate.of(2020, 12, 5));
        
        Booking booking1 = new Booking(testCustomer, testFlight, LocalDate.now());
        Booking booking2 = new Booking(testCustomer, flight2, LocalDate.now());
        
        testCustomer.addBooking(booking1);
        testCustomer.addBooking(booking2);
        
        assertEquals(2, testCustomer.getBookings().size());
    }
    
    /**
     * Test soft delete functionality.
     */
    @Test
    public void testSoftDelete() {
        assertFalse(testCustomer.isDeleted());
        
        testCustomer.setDeleted(true);
        assertTrue(testCustomer.isDeleted());
    }
    
    /**
     * Test has children property.
     */
    @Test
    public void testHasChildren() {
        assertFalse(testCustomer.hasChildren());
        
        testCustomer.setHasChildren(true);
        assertTrue(testCustomer.hasChildren());
    }
    
    /**
     * Test age group property.
     */
    @Test
    public void testAgeGroup() {
        assertEquals("Adult", testCustomer.getAgeGroup());
        
        testCustomer.setAgeGroup("Senior");
        assertEquals("Senior", testCustomer.getAgeGroup());
    }
    
    /**
     * Test meal preference property.
     */
    @Test
    public void testMealPreference() {
        assertEquals("None", testCustomer.getMealPreference());
        
        testCustomer.setMealPreference("Vegetarian");
        assertEquals("Vegetarian", testCustomer.getMealPreference());
    }
    
    /**
     * Test getDetailsShort method.
     */
    @Test
    public void testDetailsShort() {
        String details = testCustomer.getDetailsShort();
        
        assertTrue(details.contains("John Doe"));
        assertTrue(details.contains("1234567890"));
        assertTrue(details.contains("Bookings: 0"));
    }
    
    /**
     * Test getDetailsLong method.
     */
    @Test
    public void testDetailsLong() {
        String details = testCustomer.getDetailsLong();
        
        assertTrue(details.contains("John Doe"));
        assertTrue(details.contains("1234567890"));
        assertTrue(details.contains("john@example.com"));
        assertTrue(details.contains("Age Group"));
        assertTrue(details.contains("Meal Preference"));
    }
}