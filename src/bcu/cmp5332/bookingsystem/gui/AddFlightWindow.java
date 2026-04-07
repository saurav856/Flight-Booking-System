package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.commands.AddFlight;


import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;

public class AddFlightWindow extends JFrame implements ActionListener {
    
    private MainWindow mw;
    private JTextField flightNoText = new JTextField();
    private JTextField originText = new JTextField();
    private JTextField destinationText = new JTextField();
    private JTextField depDateText = new JTextField();
    private JTextField capacityText = new JTextField("100");
    private JTextField basePriceText = new JTextField("100.00");
    private JComboBox<String> flightClassCombo = new JComboBox<>(new String[]{"Economy", "Business", "First Class"});
    private JCheckBox isReturnFlightCheck = new JCheckBox();

    private JButton addBtn = new JButton("Add");
    private JButton cancelBtn = new JButton("Cancel");

    public AddFlightWindow(MainWindow mw) {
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

        }

        setTitle("Add a New Flight");

        setSize(400, 350);
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(9, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Flight No: "));
        topPanel.add(flightNoText);
        topPanel.add(new JLabel("Origin: "));
        topPanel.add(originText);
        topPanel.add(new JLabel("Destination: "));
        topPanel.add(destinationText);
        topPanel.add(new JLabel("Departure Date (YYYY-MM-DD): "));
        topPanel.add(depDateText);
        topPanel.add(new JLabel("Capacity: "));
        topPanel.add(capacityText);
        topPanel.add(new JLabel("Base Price (£): "));
        topPanel.add(basePriceText);
        topPanel.add(new JLabel("Flight Class: "));
        topPanel.add(flightClassCombo);
        topPanel.add(new JLabel("Return Flight: "));
        topPanel.add(isReturnFlightCheck);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 3));
        bottomPanel.add(new JLabel("     "));
        bottomPanel.add(addBtn);
        bottomPanel.add(cancelBtn);

        addBtn.addActionListener(this);
        cancelBtn.addActionListener(this);

        this.getContentPane().add(topPanel, BorderLayout.CENTER);
        this.getContentPane().add(bottomPanel, BorderLayout.SOUTH);
        setLocationRelativeTo(mw);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == addBtn) {
            addBook();
        } else if (ae.getSource() == cancelBtn) {
            this.setVisible(false);
        }

    }

    private void addBook() {
        try {
            String flightNumber = flightNoText.getText().trim();
            String origin = originText.getText().trim();
            String destination = destinationText.getText().trim();
            
            // Validation
            if (flightNumber.isEmpty() || origin.isEmpty() || destination.isEmpty()) {
                throw new FlightBookingSystemException("Flight number, origin, and destination are required.");
            }
            
            LocalDate departureDate = null;
            try {
                departureDate = LocalDate.parse(depDateText.getText().trim());
            }
            catch (DateTimeParseException dtpe) {
                throw new FlightBookingSystemException("Date must be in YYYY-MM-DD format");
            }
            
            // Parse capacity and price
            int capacity = Integer.parseInt(capacityText.getText().trim());
            double basePrice = Double.parseDouble(basePriceText.getText().trim());
            
            if (capacity <= 0) {
                throw new FlightBookingSystemException("Capacity must be greater than 0.");
            }
            if (basePrice <= 0) {
                throw new FlightBookingSystemException("Base price must be greater than 0.");
            }
            
            // create and execute the AddFlight Command
            Command addFlight = new AddFlight(flightNumber, origin, destination, departureDate);
            addFlight.execute(mw.getFlightBookingSystem());
            
            // Get the newly added flight to set additional properties
            int flightId = mw.getFlightBookingSystem().getFlights().size();
            bcu.cmp5332.bookingsystem.model.Flight flight = 
                mw.getFlightBookingSystem().getFlightByID(flightId);
            
            // Set additional properties
            flight.setCapacity(capacity);
            flight.setBasePrice(basePrice);
            flight.setFlightClass((String) flightClassCombo.getSelectedItem());
            flight.setReturnFlight(isReturnFlightCheck.isSelected());
            
            // Auto-save after adding flight
            FlightBookingSystemData.safeStore(mw.getFlightBookingSystem());
            
            // refresh the view with the list of flights
            mw.displayFlights();
            
            // Show success message
            JOptionPane.showMessageDialog(this, "Flight added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // hide (close) the AddFlightWindow
            this.setVisible(false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format for capacity or price.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (FlightBookingSystemException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}