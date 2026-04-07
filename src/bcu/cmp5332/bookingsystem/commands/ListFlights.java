package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.util.List;

public class ListFlights implements Command {

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
    	// Get only future flights that haven't departed yet
        List<Flight> flights = flightBookingSystem.getFlights();
        
     // Display each flight with calculated price
        for (Flight flight : flights) {
        	double currentPrice = flight.calculatePrice(flightBookingSystem.getSystemDate());
        	System.out.println(flight.getDetailsShort() 
                    + " - Price: £" + String.format("%.2f", currentPrice)
                    + " - Available Seats: " + flight.getAvailableSeats()
                    + " - Class: " + flight.getFlightClass());
        }
        System.out.println(flights.size() + " flight(s)");
    }
}
