package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import javax.swing.*;
import java.awt.*;

/**
 * Popup window displaying detailed information about a customer including booking history.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class CustomerDetailsWindow extends JFrame {

    private Customer customer;

    /**
     * Constructs a new CustomerDetailsWindow for the specified customer.
     * 
     * @param customer the customer to display details for
     */
    public CustomerDetailsWindow(Customer customer) {
        this.customer = customer;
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

        setTitle("Customer Details - " + customer.getName());
        setSize(600, 450);
        setLayout(new BorderLayout());

        // Create panel for customer information
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(7, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        infoPanel.add(new JLabel("Customer ID:"));
        infoPanel.add(new JLabel(String.valueOf(customer.getId())));
        
        infoPanel.add(new JLabel("Name:"));
        infoPanel.add(new JLabel(customer.getName()));
        
        infoPanel.add(new JLabel("Phone:"));
        infoPanel.add(new JLabel(customer.getPhone()));
        
        infoPanel.add(new JLabel("Email:"));
        infoPanel.add(new JLabel(customer.getEmail()));
        
        infoPanel.add(new JLabel("Age Group:"));
        infoPanel.add(new JLabel(customer.getAgeGroup()));
        
        infoPanel.add(new JLabel("Has Children:"));
        infoPanel.add(new JLabel(customer.hasChildren() ? "Yes" : "No"));
        
        infoPanel.add(new JLabel("Meal Preference:"));
        infoPanel.add(new JLabel(customer.getMealPreference()));

        // Create table for bookings
        JPanel bookingPanel = new JPanel(new BorderLayout());
        bookingPanel.setBorder(BorderFactory.createTitledBorder("Booking History"));

        String[] columns = new String[]{"Flight No", "Origin", "Destination", "Date", "Price", "Status"};
        Object[][] data = new Object[customer.getBookings().size()][6];
        
        int i = 0;
        for (Booking booking : customer.getBookings()) {
            Flight flight = booking.getFlight();
            data[i][0] = flight.getFlightNumber();
            data[i][1] = flight.getOrigin();
            data[i][2] = flight.getDestination();
            data[i][3] = flight.getDepartureDate().toString();
            
            double totalPrice = booking.getBookingPrice() + booking.getCancellationFee();
            data[i][4] = "£" + String.format("%.2f", totalPrice);
            data[i][5] = booking.isCancelled() ? "Cancelled" : "Active";
            i++;
        }

        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        bookingPanel.add(scrollPane, BorderLayout.CENTER);

        // Add panels to frame
        add(infoPanel, BorderLayout.NORTH);
        add(bookingPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }
}