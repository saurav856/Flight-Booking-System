package bcu.cmp5332.bookingsystem.model;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Flight {
    
    private int id;
    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDate departureDate;
    private int capacity;
    private double basePrice;
    private boolean deleted;
    private String flightClass;
    private boolean isReturnFlight;

    private final Set<Customer> passengers;

    public Flight(int id, String flightNumber, String origin, String destination, LocalDate departureDate) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureDate = departureDate;
        this.capacity = 100; // Default capacity
        this.basePrice = 100.0; // Default base price
        this.deleted = false;
        this.flightClass = "Economy";
        this.isReturnFlight = false;
        
        passengers = new HashSet<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }
    
    public String getOrigin() {
        return origin;
    }
    
    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getBasePrice() {
        return basePrice;
    }
    
    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }
    
    public boolean isDeleted() {
        return deleted;
    }
    
    
    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
    
    public String getFlightClass() {
        return flightClass;
    }    
    
    public void setFlightClass(String flightClass) {
        this.flightClass = flightClass;
    }
    
    public boolean isReturnFlight() {
        return isReturnFlight;
    }
    
    public void setReturnFlight(boolean returnFlight) {
        isReturnFlight = returnFlight;
    }
    
    public List<Customer> getPassengers() {
        return new ArrayList<>(passengers);
    }
    
    public int getAvailableSeats() {
        return capacity - passengers.size();
    }
	
    public String getDetailsShort() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/YYYY");
        return "Flight #" + id + " - " + flightNumber + " - " + origin + " to " 
                + destination + " on " + departureDate.format(dtf);
    }

    public String getDetailsLong() {
        // TODO: implementation here
    	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/YYYY");
        StringBuilder details = new StringBuilder();
        
        details.append("Flight #").append(id).append("\n");
        details.append("Flight Number: ").append(flightNumber).append("\n");
        details.append("Origin: ").append(origin).append("\n");
        details.append("Destination: ").append(destination).append("\n");
        details.append("Departure Date: ").append(departureDate.format(dtf)).append("\n");
        details.append("Capacity: ").append(capacity).append("\n");
        details.append("Available Seats: ").append(getAvailableSeats()).append("\n");
        details.append("Base Price: £").append(String.format("%.2f", basePrice)).append("\n");
        details.append("Class: ").append(flightClass).append("\n");
        details.append("Type: ").append(isReturnFlight ? "Return Flight" : "One-Way").append("\n");
        details.append("Passengers:\n");
        
        if (passengers.isEmpty()) {
            details.append("  No passengers booked yet.\n");
        } else {
            for (Customer passenger : passengers) {
                details.append("  ").append(passenger.getName())
                       .append(" (Phone: ").append(passenger.getPhone()).append(")\n");
            }
        }
        return details.toString();
    }
    
    public void addPassenger(Customer passenger) throws FlightBookingSystemException {
        // Check if flight is at full capacity
        if (passengers.size() >= capacity) {
            throw new FlightBookingSystemException("Cannot add passenger. Flight #" + id + " is at full capacity.");
        }
        passengers.add(passenger);
    }
    
    public void removePassenger(Customer passenger) {
        passengers.remove(passenger);
    }
    
    public double calculatePrice(LocalDate currentDate) {
        double price = basePrice;
        
        // Calculate days until departure
        long daysUntilDeparture = java.time.temporal.ChronoUnit.DAYS.between(currentDate, departureDate);
        
        // Price multiplier based on days until departure
        if (daysUntilDeparture <= 7) {
            price *= 1.5; // 50% increase for last week
        } else if (daysUntilDeparture <= 14) {
            price *= 1.3; // 30% increase for 2 weeks before
        } else if (daysUntilDeparture <= 30) {
            price *= 1.15; // 15% increase for a month before
        }
        
        // Price multiplier based on seat availability
        double occupancyRate = (double) passengers.size() / capacity;
        if (occupancyRate >= 0.9) {
            price *= 1.4; // 40% increase when 90% full
        } else if (occupancyRate >= 0.75) {
            price *= 1.25; // 25% increase when 75% full
        } else if (occupancyRate >= 0.5) {
            price *= 1.1; // 10% increase when 50% full
        }
        
        // Additional multiplier for flight class
        if (flightClass.equals("Business")) {
            price *= 2.0; // Business class is 2x economy
        } else if (flightClass.equals("First Class")) {
            price *= 3.5; // First class is 3.5x economy
        }
        
        return Math.round(price * 100.0) / 100.0; // Round to 2 decimal places
    }
}
