package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

/**
 * Command to load the GUI interface with splash screen.
 * Shows a branded splash screen before opening the main window.
 * 
 * @author Saurav GC and Nitesh Yogi
 */
public class LoadGUI implements Command {

    @Override
    public void execute(FlightBookingSystem fbs) throws FlightBookingSystemException {
        System.out.println("=== LoadGUI command started ===");
        
        // Show splash screen for 5 seconds
        System.out.println("Creating splash screen...");
        Screen splash = new Screen(5000);
        
        System.out.println("Showing splash screen...");
        splash.showSplash();
        
        System.out.println("Splash screen closed. Opening main window...");
        // Launch the main GUI window
        new MainWindow(fbs);
        
        System.out.println("=== LoadGUI command completed ===");
    }
}