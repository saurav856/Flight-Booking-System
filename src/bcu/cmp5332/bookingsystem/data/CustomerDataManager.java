package bcu.cmp5332.bookingsystem.data;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class CustomerDataManager implements DataManager {

    private final String RESOURCE = "./resources/data/customers.txt";
    
    @Override
    public void loadData(FlightBookingSystem fbs) throws IOException, FlightBookingSystemException {
    	try (Scanner sc = new Scanner(new File(RESOURCE))) {
            int line_idx = 1;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] properties = line.split(SEPARATOR, -1);
                try {
                    // Parse customer properties
                    int id = Integer.parseInt(properties[0]);
                    String name = properties[1];
                    String phone = properties[2];
                    String email = properties[3];
                    
                    // Create customer object
                    Customer customer = new Customer(id, name, phone, email);
                    
                    // Load additional properties if they exist
                    if (properties.length > 4) {
                        boolean deleted = Boolean.parseBoolean(properties[4]);
                        customer.setDeleted(deleted);
                    }
                    
                    if (properties.length > 5) {
                        boolean hasChildren = Boolean.parseBoolean(properties[5]);
                        customer.setHasChildren(hasChildren);
                    }
                    
                    if (properties.length > 6 && !properties[6].isEmpty()) {
                        customer.setAgeGroup(properties[6]);
                    }
                    
                    if (properties.length > 7 && !properties[7].isEmpty()) {
                        customer.setMealPreference(properties[7]);
                    }
                    
                    // Add customer to the system
                    fbs.addCustomer(customer);
                    
                } catch (NumberFormatException ex) {
                    throw new FlightBookingSystemException("Unable to parse customer id " + properties[0] 
                            + " on line " + line_idx + "\nError: " + ex);
                }
                line_idx++;
            }
        }
    }

    @Override
    public void storeData(FlightBookingSystem fbs) throws IOException {
    	try (PrintWriter out = new PrintWriter(new FileWriter(RESOURCE))) {
            for (Customer customer : fbs.getCustomers()) {
                out.print(customer.getId() + SEPARATOR);
                out.print(customer.getName() + SEPARATOR);
                out.print(customer.getPhone() + SEPARATOR);
                out.print(customer.getEmail() + SEPARATOR);
                out.print(customer.isDeleted() + SEPARATOR);
                out.print(customer.hasChildren() + SEPARATOR);
                out.print(customer.getAgeGroup() + SEPARATOR);
                out.print(customer.getMealPreference() + SEPARATOR);
                out.println();
            }
        }
    }
}
