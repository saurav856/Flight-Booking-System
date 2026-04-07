package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.commands.AddBooking;
import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

/**
 * GUI window for issuing a new booking.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class IssueBookingWindow extends JFrame implements ActionListener {

    private MainWindow mw;
    private JTextField customerIdText = new JTextField();
    private JTextField flightIdText = new JTextField();
    private JTextField promoCodeText = new JTextField();
    private JComboBox<String> seatClassCombo = new JComboBox<>(new String[]{"Economy", "Business", "First Class"});

    private JButton bookBtn = new JButton("Book");
    private JButton cancelBtn = new JButton("Cancel");

    /**
     * Constructs a new IssueBookingWindow.
     * 
     * @param mw the main window reference
     */
    public IssueBookingWindow(MainWindow mw) {
        this.mw = mw;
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

        setTitle("Issue New Booking");

        setSize(400, 250);
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(5, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Customer ID: "));
        topPanel.add(customerIdText);
        topPanel.add(new JLabel("Flight ID: "));
        topPanel.add(flightIdText);
        topPanel.add(new JLabel("Seat Class: "));
        topPanel.add(seatClassCombo);
        topPanel.add(new JLabel("Promo Code (Optional): "));
        topPanel.add(promoCodeText);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 3));
        bottomPanel.add(new JLabel("     "));
        bottomPanel.add(bookBtn);
        bottomPanel.add(cancelBtn);

        bookBtn.addActionListener(this);
        cancelBtn.addActionListener(this);

        this.getContentPane().add(topPanel, BorderLayout.CENTER);
        this.getContentPane().add(bottomPanel, BorderLayout.SOUTH);
        setLocationRelativeTo(mw);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == bookBtn) {
            issueBooking();
        } else if (ae.getSource() == cancelBtn) {
            this.setVisible(false);
        }
    }

    /**
     * Issues a new booking with the entered details.
     */
    private void issueBooking() {
        try {
            String customerIdStr = customerIdText.getText().trim();
            String flightIdStr = flightIdText.getText().trim();
            
            // Validation
            if (customerIdStr.isEmpty() || flightIdStr.isEmpty()) {
                throw new FlightBookingSystemException("Customer ID and Flight ID are required.");
            }
            
            int customerId = Integer.parseInt(customerIdStr);
            int flightId = Integer.parseInt(flightIdStr);
            
            // Get flight and set the selected class
            bcu.cmp5332.bookingsystem.model.Flight flight = 
                mw.getFlightBookingSystem().getFlightByID(flightId);
            String selectedClass = (String) seatClassCombo.getSelectedItem();
            flight.setFlightClass(selectedClass);
            
            // Apply promo code discount if provided
            String promoCode = promoCodeText.getText().trim();
            double discount = 0.0;
            if (!promoCode.isEmpty()) {
                // Simple promo code validation
                if (promoCode.equalsIgnoreCase("SAVE10")) {
                    discount = 0.10; // 10% discount
                } else if (promoCode.equalsIgnoreCase("SAVE20")) {
                    discount = 0.20; // 20% discount
                } else if (promoCode.equalsIgnoreCase("FIRST50")) {
                    discount = 0.50; // 50% discount for first-time customers
                }
            }
            
            // Create and execute the AddBooking Command
            Command addBooking = new AddBooking(customerId, flightId);
            addBooking.execute(mw.getFlightBookingSystem());
            
            // Apply discount to the booking price if promo code was valid
            if (discount > 0.0) {
                bcu.cmp5332.bookingsystem.model.Customer customer = 
                    mw.getFlightBookingSystem().getCustomerByID(customerId);
                for (bcu.cmp5332.bookingsystem.model.Booking booking : customer.getBookings()) {
                    if (booking.getFlight().getId() == flightId && !booking.isCancelled()) {
                        double originalPrice = booking.getBookingPrice();
                        double discountedPrice = originalPrice * (1 - discount);
                        booking.setBookingPrice(discountedPrice);
                        
                        JOptionPane.showMessageDialog(this, 
                            "Promo code applied! Original: £" + String.format("%.2f", originalPrice) +
                            ", Discounted: £" + String.format("%.2f", discountedPrice), 
                            "Discount Applied", JOptionPane.INFORMATION_MESSAGE);
                        break;
                    }
                }
            }
            
            // Auto-save after issuing booking
            FlightBookingSystemData.safeStore(mw.getFlightBookingSystem());
            
            // Show success message
            JOptionPane.showMessageDialog(this, "Booking issued successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Close the window
            this.setVisible(false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID format. Please enter numbers only.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (FlightBookingSystemException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}