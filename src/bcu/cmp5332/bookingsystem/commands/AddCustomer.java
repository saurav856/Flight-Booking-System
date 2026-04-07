package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

/**
 * Command to add a new customer to the flight booking system.
  * @author Saurav GC and Nitesh Yogi
 */
public class AddCustomer implements Command {

    private final String name;
    private final String phone;
    private final String email;
    
    /**
     * Constructs an AddCustomer command with basic customer details.
     * 
     * @param name the customer's name
     * @param phone the customer's phone number
     * @param email the customer's email address
     */
    public AddCustomer(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    /**
     * Executes the add customer command.
     * Generates a new unique ID and adds the customer to the system.
     * 
     * @param flightBookingSystem the flight booking system
     * @throws FlightBookingSystemException if there's an error adding the customer
     */
    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        // Generate a new unique customer ID
        int maxId = 0;
        if (flightBookingSystem.getCustomers().size() > 0) {
            int lastIndex = flightBookingSystem.getCustomers().size() - 1;
            maxId = flightBookingSystem.getCustomers().get(lastIndex).getId();
        }
        
        // Create new customer with incremented ID
        Customer customer = new Customer(++maxId, name, phone, email);
        
        // Add customer to the system
        flightBookingSystem.addCustomer(customer);
        
        System.out.println("Customer #" + customer.getId() + " added successfully.");
    }
}