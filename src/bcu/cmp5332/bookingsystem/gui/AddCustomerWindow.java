package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.commands.AddCustomer;
import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

/**
 * GUI window for adding a new customer to the system.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class AddCustomerWindow extends JFrame implements ActionListener {

    private MainWindow mw;
    private JTextField nameText = new JTextField();
    private JTextField phoneText = new JTextField();
    private JTextField emailText = new JTextField();
    private JComboBox<String> ageGroupCombo = new JComboBox<>(new String[]{"Child", "Adult", "Senior"});
    private JCheckBox hasChildrenCheck = new JCheckBox();
    private JComboBox<String> mealPrefCombo = new JComboBox<>(new String[]{"None", "Vegetarian", "Non-Vegetarian", "Vegan"});

    private JButton addBtn = new JButton("Add");
    private JButton cancelBtn = new JButton("Cancel");

    /**
     * Constructs a new AddCustomerWindow.
     * 
     * @param mw the main window reference
     */
    public AddCustomerWindow(MainWindow mw) {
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

        setTitle("Add a New Customer");

        setSize(400, 300);
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(7, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Name: "));
        topPanel.add(nameText);
        topPanel.add(new JLabel("Phone Number: "));
        topPanel.add(phoneText);
        topPanel.add(new JLabel("Email: "));
        topPanel.add(emailText);
        topPanel.add(new JLabel("Age Group: "));
        topPanel.add(ageGroupCombo);
        topPanel.add(new JLabel("Has Children: "));
        topPanel.add(hasChildrenCheck);
        topPanel.add(new JLabel("Meal Preference: "));
        topPanel.add(mealPrefCombo);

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
            addCustomer();
        } else if (ae.getSource() == cancelBtn) {
            this.setVisible(false);
        }
    }

    /**
     * Adds a new customer to the system with the entered details.
     */
    private void addCustomer() {
        try {
            String name = nameText.getText().trim();
            String phone = phoneText.getText().trim();
            String email = emailText.getText().trim();
            
            // Validation
            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                throw new FlightBookingSystemException("All fields are required.");
            }
            
            // Create and execute the AddCustomer Command
            Command addCustomer = new AddCustomer(name, phone, email);
            addCustomer.execute(mw.getFlightBookingSystem());
            
            // Get the newly added customer to set additional properties
            int customerId = mw.getFlightBookingSystem().getCustomers().size();
            bcu.cmp5332.bookingsystem.model.Customer customer = 
                mw.getFlightBookingSystem().getCustomerByID(customerId);
            
            // Set additional properties
            customer.setAgeGroup((String) ageGroupCombo.getSelectedItem());
            customer.setHasChildren(hasChildrenCheck.isSelected());
            customer.setMealPreference((String) mealPrefCombo.getSelectedItem());
            
            // Auto-save after adding customer
            FlightBookingSystemData.safeStore(mw.getFlightBookingSystem());
            
            // Show success message
            JOptionPane.showMessageDialog(this, "Customer added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh the customer view if it's displayed
            mw.displayCustomers();
            
            // Close the window
            this.setVisible(false);
        } catch (FlightBookingSystemException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}