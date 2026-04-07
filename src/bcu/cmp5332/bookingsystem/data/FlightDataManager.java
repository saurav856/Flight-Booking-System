package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Scanner;

public class FlightDataManager implements DataManager {
    
    private final String RESOURCE = "./resources/data/flights.txt";
    
    @Override
    public void loadData(FlightBookingSystem fbs) throws IOException, FlightBookingSystemException {
        try (Scanner sc = new Scanner(new File(RESOURCE))) {
            int line_idx = 1;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] properties = line.split(SEPARATOR, -1);
                try {
                    int id = Integer.parseInt(properties[0]);
                    String flightNumber = properties[1];
                    String origin = properties[2];
                    String destination = properties[3];
                    LocalDate departureDate = LocalDate.parse(properties[4]);
                    Flight flight = new Flight(id, flightNumber, origin, destination, departureDate);
                    
                 // Load additional properties if they exist
                    if (properties.length > 5 && !properties[5].isEmpty()) {
                        int capacity = Integer.parseInt(properties[5]);
                        flight.setCapacity(capacity);
                    }
                    
                    if (properties.length > 6 && !properties[6].isEmpty()) {
                        double basePrice = Double.parseDouble(properties[6]);
                        flight.setBasePrice(basePrice);
                    }
                    
                    if (properties.length > 7) {
                        boolean deleted = Boolean.parseBoolean(properties[7]);
                        flight.setDeleted(deleted);
                    }
                    
                    if (properties.length > 8 && !properties[8].isEmpty()) {
                        flight.setFlightClass(properties[8]);
                    }
                    
                    if (properties.length > 9) {
                        boolean isReturnFlight = Boolean.parseBoolean(properties[9]);
                        flight.setReturnFlight(isReturnFlight);
                    }
                    
                    fbs.addFlight(flight);
                } catch (NumberFormatException ex) {
                    throw new FlightBookingSystemException("Unable to parse book id " + properties[0] + " on line " + line_idx
                        + "\nError: " + ex);
                }
                line_idx++;
            }
        }
    }
    
    @Override
    public void storeData(FlightBookingSystem fbs) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(RESOURCE))) {
            for (Flight flight : fbs.getFlights()) {
                out.print(flight.getId() + SEPARATOR);
                out.print(flight.getFlightNumber() + SEPARATOR);
                out.print(flight.getOrigin() + SEPARATOR);
                out.print(flight.getDestination() + SEPARATOR);
                out.print(flight.getDepartureDate() + SEPARATOR);
                out.print(flight.getCapacity() + SEPARATOR);
                out.print(flight.getBasePrice() + SEPARATOR);
                out.print(flight.isDeleted() + SEPARATOR);
                out.print(flight.getFlightClass() + SEPARATOR);
                out.print(flight.isReturnFlight() + SEPARATOR);
                out.println();
            }
        }
    }
}
