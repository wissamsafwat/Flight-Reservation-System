import javax.swing.*;
import java.awt.*;

public class AdminPage extends JFrame {
    private Admin admin;
    private JTextArea outputArea = new JTextArea();

    public AdminPage(Admin admin) {
        this.admin = admin;
        setTitle("Admin - " + admin.getName());
        setSize(620, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 3, 6, 6));
        JButton viewUsersButton = new JButton("View Users");
        JButton addUserButton = new JButton("Add User");
        JButton deleteUserButton = new JButton("Delete User");
        JButton viewFlightsButton = new JButton("View Flights");
        JButton addFlightButton = new JButton("Add Flight");
        JButton deleteFlightButton = new JButton("Delete Flight");
        JButton manageSeatButton = new JButton("Add/Update Seat");
        JButton reportsButton = new JButton("Reports");
        JButton logoutButton = new JButton("Logout");

        viewUsersButton.addActionListener(e -> showUsers());
        addUserButton.addActionListener(e -> addUser());
        deleteUserButton.addActionListener(e -> deleteUser());
        viewFlightsButton.addActionListener(e -> showFlights());
        addFlightButton.addActionListener(e -> addFlight());
        deleteFlightButton.addActionListener(e -> deleteFlight());
        manageSeatButton.addActionListener(e -> manageSeat());
        reportsButton.addActionListener(e -> outputArea.setText(DataStore.generateRevenueReport()));
        logoutButton.addActionListener(e -> { DataStore.saveAll(); new LoginPage().setVisible(true); dispose(); });

        buttonPanel.add(viewUsersButton); buttonPanel.add(addUserButton); buttonPanel.add(deleteUserButton);
        buttonPanel.add(viewFlightsButton); buttonPanel.add(addFlightButton); buttonPanel.add(deleteFlightButton);
        buttonPanel.add(manageSeatButton); buttonPanel.add(reportsButton); buttonPanel.add(logoutButton);
        add(buttonPanel, BorderLayout.SOUTH);

        showFlights();
    }

    private void showUsers() {
        StringBuilder output = new StringBuilder("=== USERS ===\n");
        for (Person user : DataStore.getUsers()) output.append(user).append("\n");
        outputArea.setText(output.toString());
    }

    private void showFlights() {
        StringBuilder output = new StringBuilder("=== FLIGHTS ===\n");
        for (Flight flight : DataStore.getFlights()) output.append(flight).append("\n");
        outputArea.setText(output.toString());
    }

    private void addUser() {
        try {
            int newId = DataStore.nextId();
            String name = JOptionPane.showInputDialog(this, "Name:");
            if (name == null || name.trim().isEmpty()) return;
            String password = JOptionPane.showInputDialog(this, "Password:");
            String phone = JOptionPane.showInputDialog(this, "Phone:");
            String role = JOptionPane.showInputDialog(this, "Role (Admin/Employee/Passenger):");

            Person newUser = "Admin".equalsIgnoreCase(role) ? new Admin(newId, name.trim(), password, phone)
                    : "Employee".equalsIgnoreCase(role) ? new Employee(newId, name.trim(), password, phone)
                    : new Passenger(newId, name.trim(), password, phone);

            JOptionPane.showMessageDialog(this, admin.addUser(DataStore.getUsers(), newUser) ? "Added! Assigned ID: " + newId : "Failed.");
            DataStore.saveAll();
            showUsers();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }

    private void deleteUser() {
        try {
            int userId = Integer.parseInt(JOptionPane.showInputDialog(this, "User ID:"));
            JOptionPane.showMessageDialog(this, admin.deleteUser(DataStore.getUsers(), userId) ? "Deleted!" : "Not found.");
            DataStore.saveAll();
            showUsers();
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid ID."); }
    }

    private void addFlight() {
        String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
        if (flightNumber == null) return;
        String fromCity = JOptionPane.showInputDialog(this, "From:");
        String toCity = JOptionPane.showInputDialog(this, "To:");
        String departureDate = JOptionPane.showInputDialog(this, "Date:");
        String departureTime = JOptionPane.showInputDialog(this, "Time:");
        JOptionPane.showMessageDialog(this, admin.addFlight(DataStore.getFlights(), new Flight(flightNumber, fromCity, toCity, departureDate, departureTime, "Scheduled")) ? "Added!" : "Exists.");
        DataStore.saveAll();
        showFlights();
    }

    private void deleteFlight() {
        String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
        if (flightNumber == null) return;
        JOptionPane.showMessageDialog(this, admin.deleteFlight(DataStore.getFlights(), flightNumber) ? "Deleted!" : "Not found.");
        DataStore.saveAll();
        showFlights();
    }

    private void manageSeat() {
        try {
            String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
            String seatClass = JOptionPane.showInputDialog(this, "Seat Class:");
            double seatPrice = Double.parseDouble(JOptionPane.showInputDialog(this, "Price:"));
            int totalSeats = Integer.parseInt(JOptionPane.showInputDialog(this, "Total Seats:"));

            boolean seatSaved = admin.addSeatToFlight(DataStore.getFlights(), flightNumber, new Seat(seatClass, seatPrice, totalSeats));
            if (!seatSaved) seatSaved = admin.updateSeat(DataStore.getFlights(), flightNumber, seatClass, seatPrice, totalSeats);
            JOptionPane.showMessageDialog(this, seatSaved ? "Saved!" : "Failed.");
            DataStore.saveAll();
            showFlights();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }
}