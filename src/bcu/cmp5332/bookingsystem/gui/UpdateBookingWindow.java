package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.commands.EditBooking;
import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

/**
 * GUI window for updating an existing booking to a different flight.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class UpdateBookingWindow extends JFrame implements ActionListener {

    private MainWindow mw;
    private JTextField customerIdText = new JTextField();
    private JTextField oldFlightIdText = new JTextField();
    private JTextField newFlightIdText = new JTextField();

    private JButton updateBtn = new JButton("Update");
    private JButton cancelBtn = new JButton("Cancel");

    /**
     * Constructs a new UpdateBookingWindow.
     * 
     * @param mw the main window reference
     */
    public UpdateBookingWindow(MainWindow mw) {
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

        setTitle("Update Booking");

        setSize(400, 200);
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(4, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Customer ID: "));
        topPanel.add(customerIdText);
        topPanel.add(new JLabel("Current Flight ID: "));
        topPanel.add(oldFlightIdText);
        topPanel.add(new JLabel("New Flight ID: "));
        topPanel.add(newFlightIdText);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 3));
        bottomPanel.add(new JLabel("     "));
        bottomPanel.add(updateBtn);
        bottomPanel.add(cancelBtn);

        updateBtn.addActionListener(this);
        cancelBtn.addActionListener(this);

        this.getContentPane().add(topPanel, BorderLayout.CENTER);
        this.getContentPane().add(bottomPanel, BorderLayout.SOUTH);
        setLocationRelativeTo(mw);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == updateBtn) {
            updateBooking();
        } else if (ae.getSource() == cancelBtn) {
            this.setVisible(false);
        }
    }

    /**
     * Updates the booking with the entered details.
     */
    private void updateBooking() {
        try {
            String customerIdStr = customerIdText.getText().trim();
            String oldFlightIdStr = oldFlightIdText.getText().trim();
            String newFlightIdStr = newFlightIdText.getText().trim();
            
            // Validation
            if (customerIdStr.isEmpty() || oldFlightIdStr.isEmpty() || newFlightIdStr.isEmpty()) {
                throw new FlightBookingSystemException("All fields are required.");
            }
            
            int customerId = Integer.parseInt(customerIdStr);
            int oldFlightId = Integer.parseInt(oldFlightIdStr);
            int newFlightId = Integer.parseInt(newFlightIdStr);
            
            // Confirm update
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to update this booking? A rebooking fee will be applied.", 
                "Confirm Update", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Create and execute the EditBooking Command
                Command editBooking = new EditBooking(customerId, oldFlightId, newFlightId);
                editBooking.execute(mw.getFlightBookingSystem());
                
                // Auto-save after updating booking
                FlightBookingSystemData.safeStore(mw.getFlightBookingSystem());
                
                // Show success message
                JOptionPane.showMessageDialog(this, "Booking updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Close the window
                this.setVisible(false);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID format. Please enter numbers only.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (FlightBookingSystemException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}