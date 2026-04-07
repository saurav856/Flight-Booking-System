package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Scanner;

public class BookingDataManager implements DataManager {
    
    public final String RESOURCE = "./resources/data/bookings.txt";

    @Override
    public void loadData(FlightBookingSystem fbs) throws IOException, FlightBookingSystemException {
        // TODO: implementation here
        try (Scanner sc = new Scanner(new File(RESOURCE))) {
            int line_idx = 1;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] properties = line.split(SEPARATOR, -1);
                try {
                    // Parse booking properties
                    int customerId = Integer.parseInt(properties[0]);
                    int flightId = Integer.parseInt(properties[1]);
                    LocalDate bookingDate = LocalDate.parse(properties[2]);
                    
                    // Get customer and flight from the system
                    Customer customer = fbs.getCustomerByID(customerId);
                    Flight flight = fbs.getFlightByID(flightId);
                    
                    // Create booking object
                    Booking booking = new Booking(customer, flight, bookingDate);
                    
                    // Load additional properties if they exist
                    if (properties.length > 3) {
                        boolean cancelled = Boolean.parseBoolean(properties[3]);
                        booking.setCancelled(cancelled);
                    }
                    
                    if (properties.length > 4 && !properties[4].isEmpty()) {
                        double bookingPrice = Double.parseDouble(properties[4]);
                        booking.setBookingPrice(bookingPrice);
                    }
                    
                    if (properties.length > 5 && !properties[5].isEmpty()) {
                        double cancellationFee = Double.parseDouble(properties[5]);
                        booking.setCancellationFee(cancellationFee);
                    }
                    
                    // Add booking to customer's booking list
                    customer.addBooking(booking);
                    
                    // Add customer to flight's passenger list only if booking is not cancelled
                    if (!booking.isCancelled()) {
                        flight.addPassenger(customer);
                    }
                    
                } catch (NumberFormatException ex) {
                    throw new FlightBookingSystemException("Unable to parse booking data on line " + line_idx
                        + "\nError: " + ex);
                }
                line_idx++;
            }
        }
    }

    @Override
    public void storeData(FlightBookingSystem fbs) throws IOException {
        // TODO: implementation here
        try (PrintWriter out = new PrintWriter(new FileWriter(RESOURCE))) {
            // Iterate through all customers and their bookings
            for (Customer customer : fbs.getCustomers()) {
                for (Booking booking : customer.getBookings()) {
                    out.print(customer.getId() + SEPARATOR);
                    out.print(booking.getFlight().getId() + SEPARATOR);
                    out.print(booking.getBookingDate() + SEPARATOR);
                    out.print(booking.isCancelled() + SEPARATOR);
                    out.print(booking.getBookingPrice() + SEPARATOR);
                    out.print(booking.getCancellationFee() + SEPARATOR);
                    out.println();
                }
            }
        }
    }
    
}
