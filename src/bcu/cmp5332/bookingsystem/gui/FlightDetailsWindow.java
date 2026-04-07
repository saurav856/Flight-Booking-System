package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import javax.swing.*;
import java.awt.*;

/**
 * Popup window displaying detailed information about a flight including passenger list.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class FlightDetailsWindow extends JFrame {

    private Flight flight;

    /**
     * Constructs a new FlightDetailsWindow for the specified flight.
     * 
     * @param flight the flight to display details for
     */
    public FlightDetailsWindow(Flight flight) {
        this.flight = flight;
        initialize();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Ignore exception
        }

        setTitle("Flight Details - " + flight.getFlightNumber());
        setSize(500, 400);
        setLayout(new BorderLayout());

        // Create panel for flight information
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(10, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        infoPanel.add(new JLabel("Flight Number:"));
        infoPanel.add(new JLabel(flight.getFlightNumber()));
        
        infoPanel.add(new JLabel("Origin:"));
        infoPanel.add(new JLabel(flight.getOrigin()));
        
        infoPanel.add(new JLabel("Destination:"));
        infoPanel.add(new JLabel(flight.getDestination()));
        
        infoPanel.add(new JLabel("Departure Date:"));
        infoPanel.add(new JLabel(flight.getDepartureDate().toString()));
        
        infoPanel.add(new JLabel("Capacity:"));
        infoPanel.add(new JLabel(String.valueOf(flight.getCapacity())));
        
        infoPanel.add(new JLabel("Available Seats:"));
        infoPanel.add(new JLabel(String.valueOf(flight.getAvailableSeats())));
        
        infoPanel.add(new JLabel("Base Price:"));
        infoPanel.add(new JLabel("£" + String.format("%.2f", flight.getBasePrice())));
        
        infoPanel.add(new JLabel("Class:"));
        infoPanel.add(new JLabel(flight.getFlightClass()));
        
        infoPanel.add(new JLabel("Type:"));
        infoPanel.add(new JLabel(flight.isReturnFlight() ? "Return Flight" : "One-Way"));

        // Create table for passengers
        JPanel passengerPanel = new JPanel(new BorderLayout());
        passengerPanel.setBorder(BorderFactory.createTitledBorder("Passengers"));

        String[] columns = new String[]{"Name", "Phone Number", "Email"};
        Object[][] data = new Object[flight.getPassengers().size()][3];
        
        int i = 0;
        for (Customer passenger : flight.getPassengers()) {
            data[i][0] = passenger.getName();
            data[i][1] = passenger.getPhone();
            data[i][2] = passenger.getEmail();
            i++;
        }

        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        passengerPanel.add(scrollPane, BorderLayout.CENTER);

        // Add panels to frame
        add(infoPanel, BorderLayout.NORTH);
        add(passengerPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }
}