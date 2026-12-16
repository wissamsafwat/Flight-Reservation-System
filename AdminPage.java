import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class AdminPage extends JFrame {
    private Admin admin;
    private JTextArea outputArea = new JTextArea();

    public AdminPage(Admin admin) {
        this.admin = admin;
        setTitle("Admin - " + admin.getName());
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 3, 6, 6));
        JButton viewUsersButton = new JButton("View Users");
        JButton addUserButton = new JButton("Add User");
        JButton updateUserButton = new JButton("Update User");
        JButton deleteUserButton = new JButton("Delete User");
        JButton viewFlightsButton = new JButton("View Flights");
        JButton addFlightButton = new JButton("Add Flight");
        JButton updateFlightButton = new JButton("Update Flight");
        JButton deleteFlightButton = new JButton("Delete Flight");
        JButton manageSeatButton = new JButton("Add/Update Seat");
        JButton searchButton = new JButton("Search User/Flight");
        JButton reportsButton = new JButton("Reports");
        JButton logoutButton = new JButton("Logout");

        viewUsersButton.addActionListener(e -> showUsers());
        addUserButton.addActionListener(e -> addUser());
        updateUserButton.addActionListener(e -> updateUser());
        deleteUserButton.addActionListener(e -> deleteUser());
        viewFlightsButton.addActionListener(e -> showFlights());
        addFlightButton.addActionListener(e -> addFlight());
        updateFlightButton.addActionListener(e -> updateFlight());
        deleteFlightButton.addActionListener(e -> deleteFlight());
        manageSeatButton.addActionListener(e -> manageSeat());
        searchButton.addActionListener(e -> searchRecords());
        reportsButton.addActionListener(e -> outputArea.setText(
                DataStore.generateFlightReport() + "\n" + DataStore.generateRevenueReport()
        ));
        logoutButton.addActionListener(e -> { DataStore.saveAll(); new LoginPage().setVisible(true); dispose(); });

        buttonPanel.add(viewUsersButton); buttonPanel.add(addUserButton); buttonPanel.add(updateUserButton);
        buttonPanel.add(deleteUserButton); buttonPanel.add(viewFlightsButton); buttonPanel.add(addFlightButton);
        buttonPanel.add(updateFlightButton); buttonPanel.add(deleteFlightButton); buttonPanel.add(manageSeatButton);
        buttonPanel.add(searchButton); buttonPanel.add(reportsButton); buttonPanel.add(logoutButton);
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

    private void searchRecords() {
        String[] options = {"Users", "Flights"};
        int choice = JOptionPane.showOptionDialog(this, "What do you want to search?", "Search",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == -1) return;

        String keyword = JOptionPane.showInputDialog(this, "Enter search keyword:");
        if (keyword == null || keyword.trim().isEmpty()) return;

        if (choice == 0) {
            ArrayList<Person> matches = admin.searchUsers(DataStore.getUsers(), keyword);
            StringBuilder output = new StringBuilder("=== USER SEARCH RESULTS ===\n");
            if (matches.isEmpty()) output.append("No matching users found.\n");
            for (Person user : matches) output.append(user).append("\n");
            outputArea.setText(output.toString());
        } else {
            ArrayList<Flight> matches = admin.searchFlights(DataStore.getFlights(), keyword);
            StringBuilder output = new StringBuilder("=== FLIGHT SEARCH RESULTS ===\n");
            if (matches.isEmpty()) output.append("No matching flights found.\n");
            for (Flight flight : matches) output.append(flight).append("\n");
            outputArea.setText(output.toString());
        }
    }

    private void addUser() {
        try {
            int newId = DataStore.nextId();
            String name = JOptionPane.showInputDialog(this, "Name:");
            if (name == null || name.trim().isEmpty()) return;
            String password = JOptionPane.showInputDialog(this, "Password:");
            if (password == null || password.trim().isEmpty()) return;
            String phone = JOptionPane.showInputDialog(this, "Phone:");
            if (phone == null) return;
            String role = JOptionPane.showInputDialog(this, "Role (Admin/Employee/Passenger):");
            if (role == null) return;

            Person newUser;
            if ("Admin".equalsIgnoreCase(role.trim())) {
                newUser = new Admin(newId, name.trim(), password.trim(), phone.trim());
            } else if ("Employee".equalsIgnoreCase(role.trim())) {
                newUser = new Employee(newId, name.trim(), password.trim(), phone.trim());
            } else if ("Passenger".equalsIgnoreCase(role.trim())) {
                newUser = new Passenger(newId, name.trim(), password.trim(), phone.trim());
            } else {
                JOptionPane.showMessageDialog(this, "Invalid role! Please enter Admin, Employee, or Passenger.");
                return;
            }

            JOptionPane.showMessageDialog(this, admin.addUser(DataStore.getUsers(), newUser) ? "Added! Assigned ID: " + newId : "Failed.");
            DataStore.saveAll();
            showUsers();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }

    private void updateUser() {
        try {
            String idInput = JOptionPane.showInputDialog(this, "User ID to update:");
            if (idInput == null) return;
            int userId = Integer.parseInt(idInput.trim());

            Person existing = admin.getUserById(DataStore.getUsers(), userId);
            if (existing == null) {
                JOptionPane.showMessageDialog(this, "User not found.");
                return;
            }
            String name = JOptionPane.showInputDialog(this, "New Name:", existing.getName());
            if (name == null || name.trim().isEmpty()) return;
            String password = JOptionPane.showInputDialog(this, "New Password:", existing.getPassword());
            if (password == null || password.trim().isEmpty()) return;
            String phone = JOptionPane.showInputDialog(this, "New Phone:", existing.getPhone());
            if (phone == null) return;

            Person updated = existing instanceof Admin ? new Admin(userId, name.trim(), password.trim(), phone.trim())
                    : existing instanceof Employee ? new Employee(userId, name.trim(), password.trim(), phone.trim())
                    : new Passenger(userId, name.trim(), password.trim(), phone.trim());

            JOptionPane.showMessageDialog(this, admin.updateUser(DataStore.getUsers(), userId, updated) ? "Updated!" : "Update failed.");
            DataStore.saveAll();
            showUsers();
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid ID."); }
    }

    private void deleteUser() {
        try {
            String idInput = JOptionPane.showInputDialog(this, "User ID:");
            if (idInput == null) return;
            int userId = Integer.parseInt(idInput.trim());

            boolean deleted = admin.deleteUser(DataStore.getUsers(), userId);
            JOptionPane.showMessageDialog(this, deleted ? "Deleted!" : "Cannot delete Main Admin / yourself, or User not found.");
            DataStore.saveAll();
            showUsers();
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid ID."); }
    }

    private void addFlight() {
        String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
        if (flightNumber == null || flightNumber.trim().isEmpty()) return;
        String fromCity = JOptionPane.showInputDialog(this, "From:");
        if (fromCity == null) return;
        String toCity = JOptionPane.showInputDialog(this, "To:");
        if (toCity == null) return;
        String departureDate = JOptionPane.showInputDialog(this, "Date:");
        if (departureDate == null) return;
        String departureTime = JOptionPane.showInputDialog(this, "Time:");
        if (departureTime == null) return;

        JOptionPane.showMessageDialog(this, admin.addFlight(DataStore.getFlights(), new Flight(flightNumber.trim(), fromCity.trim(), toCity.trim(), departureDate.trim(), departureTime.trim(), "Scheduled")) ? "Added!" : "Exists.");
        DataStore.saveAll();
        showFlights();
    }

    private void updateFlight() {
        String flightNumber = JOptionPane.showInputDialog(this, "Flight Number to update:");
        if (flightNumber == null) return;
        Flight existing = admin.getFlightByNumber(DataStore.getFlights(), flightNumber.trim());
        if (existing == null) {
            JOptionPane.showMessageDialog(this, "Flight not found.");
            return;
        }
        String fromCity = JOptionPane.showInputDialog(this, "From:", existing.getFrom());
        if (fromCity == null) return;
        String toCity = JOptionPane.showInputDialog(this, "To:", existing.getTo());
        if (toCity == null) return;
        String departureDate = JOptionPane.showInputDialog(this, "Date:", existing.getDate());
        if (departureDate == null) return;
        String departureTime = JOptionPane.showInputDialog(this, "Time:", existing.getTime());
        if (departureTime == null) return;

        Flight updated = new Flight(existing.getFlightNumber(), fromCity.trim(), toCity.trim(), departureDate.trim(), departureTime.trim(), existing.getStatus());
        JOptionPane.showMessageDialog(this, admin.updateFlight(DataStore.getFlights(), existing.getFlightNumber(), updated) ? "Flight Updated!" : "Update failed.");
        DataStore.saveAll();
        showFlights();
    }

    private void deleteFlight() {
        String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
        if (flightNumber == null) return;
        JOptionPane.showMessageDialog(this, admin.deleteFlight(DataStore.getFlights(), flightNumber.trim()) ? "Deleted!" : "Not found.");
        DataStore.saveAll();
        showFlights();
    }

    private void manageSeat() {
        try {
            String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
            if (flightNumber == null) return;
            String seatClass = JOptionPane.showInputDialog(this, "Seat Class:");
            if (seatClass == null) return;
            String priceInput = JOptionPane.showInputDialog(this, "Price:");
            if (priceInput == null) return;
            double seatPrice = Double.parseDouble(priceInput.trim());
            String seatsInput = JOptionPane.showInputDialog(this, "Total Seats:");
            if (seatsInput == null) return;
            int totalSeats = Integer.parseInt(seatsInput.trim());

            boolean seatSaved = admin.addSeatToFlight(DataStore.getFlights(), flightNumber.trim(), new Seat(seatClass.trim(), seatPrice, totalSeats));
            if (!seatSaved) seatSaved = admin.updateSeat(DataStore.getFlights(), flightNumber.trim(), seatClass.trim(), seatPrice, totalSeats);
            JOptionPane.showMessageDialog(this, seatSaved ? "Saved!" : "Failed (check flight number, price > 0, or seats >= booked).");
            DataStore.saveAll();
            showFlights();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }
}