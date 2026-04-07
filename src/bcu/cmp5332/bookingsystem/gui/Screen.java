package bcu.cmp5332.bookingsystem.gui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Splash screen that displays when the application starts.
 * Shows the airline logo and loading animation.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class Screen extends JWindow {
    
    private int duration;
    
    /**
     * Constructs a splash screen with specified duration.
     * 
     * @param duration how long to display splash screen in milliseconds
     */
    public Screen(int duration) {
        this.duration = duration;
    }
    
    /**
     * Shows the splash screen with logo and airline branding.
     */
    public void showSplash() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(25, 118, 210)); // Professional blue color
        
        // Create main panel with padding
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(25, 118, 210));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        // Load and add logo
        boolean logoLoaded = false;
        try {
            // Try to load the logo from classpath
            URL logoURL = getClass().getResource("/images/logo.png");
            
            if (logoURL != null) {
                ImageIcon logoIcon = new ImageIcon(logoURL);
                // Scale the logo to reasonable size
                Image scaledImage = logoIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                ImageIcon scaledIcon = new ImageIcon(scaledImage);
                
                JLabel logoLabel = new JLabel(scaledIcon);
                logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                centerPanel.add(logoLabel);
                centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
                logoLoaded = true;
                
                System.out.println("Logo loaded successfully from: " + logoURL);
            } else {
                System.out.println("WARNING: Logo not found at /images/logo.png");
                System.out.println("Classpath: " + System.getProperty("java.class.path"));
            }
        } catch (Exception e) {
            System.out.println("ERROR loading logo: " + e.getMessage());
            e.printStackTrace();
        }
        
        // If logo can't be loaded, show text instead
        if (!logoLoaded) {
            JLabel logoText = new JLabel("✈");
            logoText.setFont(new Font("Arial", Font.BOLD, 80));
            logoText.setForeground(Color.WHITE);
            logoText.setAlignmentX(Component.CENTER_ALIGNMENT);
            centerPanel.add(logoText);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            System.out.println("Using fallback airplane icon instead of logo");
        }
        
        // Airline name
        JLabel nameLabel = new JLabel("Jet2Holiday");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 36));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(nameLabel);
        
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Tagline
        JLabel taglineLabel = new JLabel("Flight Booking System");
        taglineLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        taglineLabel.setForeground(new Color(200, 230, 255));
        taglineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(taglineLabel);
        
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Loading label
        JLabel loadingLabel = new JLabel("Loading...");
        loadingLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        loadingLabel.setForeground(Color.WHITE);
        loadingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(loadingLabel);
        
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Progress bar
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setMaximumSize(new Dimension(300, 20));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(progressBar);
        
        content.add(centerPanel, BorderLayout.CENTER);
        
        // Copyright footer
        JLabel copyrightLabel = new JLabel("© 2026 Jet2Holiday. All Rights Reserved.");
        copyrightLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        copyrightLabel.setForeground(new Color(200, 230, 255));
        copyrightLabel.setHorizontalAlignment(SwingConstants.CENTER);
        copyrightLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        content.add(copyrightLabel, BorderLayout.SOUTH);
        
        // Set content and display
        setContentPane(content);
        pack();
        setSize(500, 450);
        setLocationRelativeTo(null);
        setVisible(true);
        
        // Wait for specified duration then close
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        setVisible(false);
        dispose();
    }
    
    /**
     * Shows splash screen for default 3 seconds.
     */
    public void showSplashAndExit() {
        showSplash();
    }
}