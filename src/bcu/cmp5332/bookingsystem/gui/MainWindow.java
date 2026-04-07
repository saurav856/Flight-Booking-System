package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.data.FlightBookingSystemData;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;

/**
 * Main GUI window for the Flight Booking Management System with logo branding.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class MainWindow extends JFrame implements ActionListener {

    private JMenuBar menuBar;
    private JMenu adminMenu;
    private JMenu flightsMenu;
    private JMenu bookingsMenu;
    private JMenu customersMenu;

    private JMenuItem adminExit;

    private JMenuItem flightsView;
    private JMenuItem flightsAdd;
    private JMenuItem flightsDel;
    
    private JMenuItem bookingsIssue;
    private JMenuItem bookingsUpdate;
    private JMenuItem bookingsCancel;

    private JMenuItem custView;
    private JMenuItem custAdd;
    private JMenuItem custDel;

    private FlightBookingSystem fbs;

    /**
     * Constructs the main window with the given flight booking system.
     * 
     * @param fbs the flight booking system
     */
    public MainWindow(FlightBookingSystem fbs) {
        initialize();
        this.fbs = fbs;
    }
    
    /**
     * Gets the flight booking system.
     * 
     * @return the flight booking system
     */
    public FlightBookingSystem getFlightBookingSystem() {
        return fbs;
    }

    /**
     * Initialize the contents of the frame with professional branding.
     */
    private void initialize() {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Ignore exception
        }

        setTitle("Jet2Holiday - Flight Booking Management System");

        // Create header panel with logo
        JPanel headerPanel = createHeaderPanel();

        menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        //adding adminMenu menu and menu items
        adminMenu = new JMenu("Admin");
        menuBar.add(adminMenu);

        adminExit = new JMenuItem("Exit");
        adminMenu.add(adminExit);
        adminExit.addActionListener(this);

        // adding Flights menu and menu items
        flightsMenu = new JMenu("Flights");
        menuBar.add(flightsMenu);

        flightsView = new JMenuItem("View");
        flightsAdd = new JMenuItem("Add");
        flightsDel = new JMenuItem("Delete");
        flightsMenu.add(flightsView);
        flightsMenu.add(flightsAdd);
        flightsMenu.add(flightsDel);
        // adding action listener for Flights menu items
        for (int i = 0; i < flightsMenu.getItemCount(); i++) {
            flightsMenu.getItem(i).addActionListener(this);
        }
        
        // adding Bookings menu and menu items
        bookingsMenu = new JMenu("Bookings");
        menuBar.add(bookingsMenu);
        
        bookingsIssue = new JMenuItem("Issue");
        bookingsUpdate = new JMenuItem("Update");
        bookingsCancel = new JMenuItem("Cancel");
        bookingsMenu.add(bookingsIssue);
        bookingsMenu.add(bookingsUpdate);
        bookingsMenu.add(bookingsCancel);
        // adding action listener for Bookings menu items
        for (int i = 0; i < bookingsMenu.getItemCount(); i++) {
            bookingsMenu.getItem(i).addActionListener(this);
        }

        // adding Customers menu and menu items
        customersMenu = new JMenu("Customers");
        menuBar.add(customersMenu);

        custView = new JMenuItem("View");
        custAdd = new JMenuItem("Add");
        custDel = new JMenuItem("Delete");

        customersMenu.add(custView);
        customersMenu.add(custAdd);
        customersMenu.add(custDel);
        // adding action listener for Customers menu items
        custView.addActionListener(this);
        custAdd.addActionListener(this);
        custDel.addActionListener(this);

        // Add header to frame
        this.getContentPane().add(headerPanel, BorderLayout.NORTH);

        setSize(900, 650);

        setVisible(true);
        setAutoRequestFocus(true);
        toFront();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
/* Uncomment the following line to not terminate the console app when the window is closed */
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);        

    }	

/* Uncomment the following code to run the GUI version directly from the IDE */
    public static void main(String[] args) throws IOException, FlightBookingSystemException {
        FlightBookingSystem fbs = FlightBookingSystemData.load();
        new MainWindow(fbs);			
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == adminExit) {
            try {
                FlightBookingSystemData.store(fbs);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, ex, "Error", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(0);
            
        } else if (ae.getSource() == flightsView) {
            displayFlights();
            
        } else if (ae.getSource() == flightsAdd) {
            new AddFlightWindow(this);
            
        } else if (ae.getSource() == flightsDel) {
            new DeleteFlightWindow(this);
            
        } else if (ae.getSource() == bookingsIssue) {
            new IssueBookingWindow(this);
            
        } else if (ae.getSource() == bookingsUpdate) {
            new UpdateBookingWindow(this);
            
        } else if (ae.getSource() == bookingsCancel) {
            new CancelBookingWindow(this);
            
        } else if (ae.getSource() == custView) {
            displayCustomers();
            
        } else if (ae.getSource() == custAdd) {
            new AddCustomerWindow(this);
            
        } else if (ae.getSource() == custDel) {
            new DeleteCustomerWindow(this);
        }
    }

    /**
     * Displays all future flights in a table with dynamic pricing.
     * Allows clicking on a flight to view detailed information.
     */
    public void displayFlights() {
        // Get only future flights that haven't departed
        List<Flight> flightsList = fbs.getFutureFlights();
        
        // headers for the table
        String[] columns = new String[]{"ID", "Flight No", "Origin", "Destination", "Date", "Price", "Available Seats", "Class"};

        Object[][] data = new Object[flightsList.size()][8];
        for (int i = 0; i < flightsList.size(); i++) {
            Flight flight = flightsList.get(i);
            double price = flight.calculatePrice(fbs.getSystemDate());
            
            data[i][0] = flight.getId();
            data[i][1] = flight.getFlightNumber();
            data[i][2] = flight.getOrigin();
            data[i][3] = flight.getDestination();
            data[i][4] = flight.getDepartureDate();
            data[i][5] = "£" + String.format("%.2f", price);
            data[i][6] = flight.getAvailableSeats() + "/" + flight.getCapacity();
            data[i][7] = flight.getFlightClass();
        }

        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add mouse listener to show flight details on click
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // Double-click
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        int flightId = (int) table.getValueAt(row, 0);
                        try {
                            Flight flight = fbs.getFlightByID(flightId);
                            new FlightDetailsWindow(flight);
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(MainWindow.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });
        
        this.getContentPane().removeAll();
        
        // Re-add header
        JPanel headerPanel = createHeaderPanel();
        this.getContentPane().add(headerPanel, BorderLayout.NORTH);
        
        this.getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }
    
    /**
     * Displays all active customers in a table with booking count.
     * Allows clicking on a customer to view detailed information.
     */
    public void displayCustomers() {
        // Get only active customers (not deleted)
        List<Customer> customersList = fbs.getActiveCustomers();
        
        // headers for the table
        String[] columns = new String[]{"ID", "Name", "Phone", "Email", "Age Group", "Bookings", "Has Children"};

        Object[][] data = new Object[customersList.size()][7];
        for (int i = 0; i < customersList.size(); i++) {
            Customer customer = customersList.get(i);
            
            data[i][0] = customer.getId();
            data[i][1] = customer.getName();
            data[i][2] = customer.getPhone();
            data[i][3] = customer.getEmail();
            data[i][4] = customer.getAgeGroup();
            data[i][5] = customer.getBookings().size();
            data[i][6] = customer.hasChildren() ? "Yes" : "No";
        }

        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add mouse listener to show customer details on click
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // Double-click
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        int customerId = (int) table.getValueAt(row, 0);
                        try {
                            Customer customer = fbs.getCustomerByID(customerId);
                            new CustomerDetailsWindow(customer);
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(MainWindow.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });
        
        this.getContentPane().removeAll();
        
        // Re-add header
        JPanel headerPanel = createHeaderPanel();
        this.getContentPane().add(headerPanel, BorderLayout.NORTH);
        
        this.getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }
    
    /**
     * Creates the header panel with logo and branding.
     * 
     * @return the header panel
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 118, 210));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        logoPanel.setBackground(new Color(25, 118, 210));
        
        // Try to load logo with better error handling
        boolean logoLoaded = false;
        try {
            URL logoURL = getClass().getResource("/images/logo.png");
            
            if (logoURL != null) {
                ImageIcon logoIcon = new ImageIcon(logoURL);
                Image scaledImage = logoIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                ImageIcon scaledIcon = new ImageIcon(scaledImage);
                JLabel logoLabel = new JLabel(scaledIcon);
                logoPanel.add(logoLabel);
                logoLoaded = true;
                System.out.println("Logo loaded successfully in MainWindow from: " + logoURL);
            } else {
                System.out.println("WARNING: Logo not found at /images/logo.png in MainWindow");
            }
        } catch (Exception e) {
            System.out.println("ERROR loading logo in MainWindow: " + e.getMessage());
        }
        
        // If logo fails, use text icon
        if (!logoLoaded) {
            JLabel logoText = new JLabel("✈");
            logoText.setFont(new Font("Arial", Font.BOLD, 30));
            logoText.setForeground(Color.WHITE);
            logoPanel.add(logoText);
            System.out.println("Using fallback airplane icon in MainWindow");
        }
        
        // Airline name
        JLabel nameLabel = new JLabel("Jet2Holiday");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 24));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        logoPanel.add(nameLabel);
        
        headerPanel.add(logoPanel, BorderLayout.WEST);
        
        // Welcome message
        JLabel welcomeLabel = new JLabel("Flight Booking System");
        welcomeLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        welcomeLabel.setForeground(new Color(200, 230, 255));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 10));
        headerPanel.add(welcomeLabel, BorderLayout.SOUTH);
        
        return headerPanel;
    }
}