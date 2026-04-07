package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

/**
 * Command to add a new booking for a customer on a specific flight.
 
* @author Saurav GC and Nitesh Yogi
*/
public class AddBooking implements Command {

    private final int customerId;
    private final int flightId;

    /**
     * Constructs an AddBooking command with the specified customer and flight.
     * 
     * @param customerId the ID of the customer making the booking
     * @param flightId the ID of the flight to book
     */
    public AddBooking(int customerId, int flightId) {
        this.customerId = customerId;
        this.flightId = flightId;
    }

    /**
     * Executes the add booking command.
     * Creates a booking linking the customer and flight, adds the customer to the flight's passenger list,
     * and calculates the dynamic price based on current date and availability.
     * 
     * @param flightBookingSystem the flight booking system
     * @throws FlightBookingSystemException if customer/flight not found or flight is full
     */
    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        // Retrieve customer and flight from the system
        Customer customer = flightBookingSystem.getCustomerByID(customerId);
        Flight flight = flightBookingSystem.getFlightByID(flightId);
        
        // Check if customer is deleted
        if (customer.isDeleted()) {
            throw new FlightBookingSystemException("Cannot book for a deleted customer.");
        }
        
        // Check if flight is deleted
        if (flight.isDeleted()) {
            throw new FlightBookingSystemException("Cannot book a deleted flight.");
        }
        
        // Check if flight has already departed
        if (flight.getDepartureDate().isBefore(flightBookingSystem.getSystemDate())) {
            throw new FlightBookingSystemException("Cannot book a flight that has already departed.");
        }
        
        // Check if customer already has a booking for this flight
        for (Booking existingBooking : customer.getBookings()) {
            if (existingBooking.getFlight().getId() == flightId && !existingBooking.isCancelled()) {
                throw new FlightBookingSystemException("Customer already has a booking for this flight.");
            }
        }
        
        // Create the booking with current system date
        Booking booking = new Booking(customer, flight, flightBookingSystem.getSystemDate());
        
        // Calculate dynamic price based on current date and flight availability
        double calculatedPrice = flight.calculatePrice(flightBookingSystem.getSystemDate());
        booking.setBookingPrice(calculatedPrice);
        
        // Add passenger to flight (this checks capacity)
        flight.addPassenger(customer);
        
        // Add booking to customer's booking list
        customer.addBooking(booking);
        
        System.out.println("Booking completed successfully!");
        System.out.println("Customer: " + customer.getName());
        System.out.println("Flight: " + flight.getFlightNumber() + " (" + flight.getOrigin() 
                          + " to " + flight.getDestination() + ")");
        System.out.println("Price: £" + String.format("%.2f", calculatedPrice));
        System.out.println("Seats remaining: " + flight.getAvailableSeats());
    }
}