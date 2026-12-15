import javax.swing.*;
import java.awt.*;

public class EmployeePage extends JFrame {
    private Employee employee;
    private JTextArea outputArea = new JTextArea();

    public EmployeePage(Employee employee) {
        this.employee = employee;
        setTitle("Employee - " + employee.getName());
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 6, 6));
        JButton viewFlightsButton = new JButton("View Flights");
        JButton updateStatusButton = new JButton("Update Status");
        JButton bookForPassengerButton = new JButton("Book for Passenger");
        JButton cancelBookingButton = new JButton("Cancel Booking");
        JButton viewReservationsButton = new JButton("View Reservations");
        JButton logoutButton = new JButton("Logout");

        viewFlightsButton.addActionListener(e -> showFlights());
        updateStatusButton.addActionListener(e -> updateStatus());
        bookForPassengerButton.addActionListener(e -> bookForPassenger());
        cancelBookingButton.addActionListener(e -> cancelBooking());
        viewReservationsButton.addActionListener(e -> showReservations());
        logoutButton.addActionListener(e -> { DataStore.saveAll(); new LoginPage().setVisible(true); dispose(); });

        buttonPanel.add(viewFlightsButton); buttonPanel.add(updateStatusButton); buttonPanel.add(bookForPassengerButton);
        buttonPanel.add(cancelBookingButton); buttonPanel.add(viewReservationsButton); buttonPanel.add(logoutButton);
        add(buttonPanel, BorderLayout.SOUTH);

        showFlights();
    }

    private void showFlights() {
        StringBuilder output = new StringBuilder("=== FLIGHTS ===\n");
        for (Flight flight : DataStore.getFlights()) output.append(flight).append("\n");
        outputArea.setText(output.toString());
    }

    private void showReservations() {
        StringBuilder output = new StringBuilder("=== RESERVATIONS ===\n");
        for (Reservation reservation : DataStore.getReservations()) output.append(reservation).append("\n");
        outputArea.setText(output.toString());
    }

    private void updateStatus() {
        String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
        if (flightNumber == null) return;
        String newStatus = JOptionPane.showInputDialog(this, "New Status (Scheduled / Delayed / Cancelled):");
        boolean statusUpdated = employee.updateFlightStatus(DataStore.getFlights(), DataStore.getReservations(), flightNumber, newStatus);
        JOptionPane.showMessageDialog(this, statusUpdated ? "Status Updated!" : "Flight not found.");
        DataStore.saveAll();
        showFlights();
    }

    private void bookForPassenger() {
        try {
            int passengerId = Integer.parseInt(JOptionPane.showInputDialog(this, "Passenger ID:"));
            Passenger passenger = employee.getPassengerById(DataStore.getUsers(), passengerId);
            String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
            Flight flight = DataStore.findFlightByNumber(flightNumber);
            String seatClass = JOptionPane.showInputDialog(this, "Seat Class:");
            int seatNumber = Integer.parseInt(JOptionPane.showInputDialog(this, "Seat Number:"));
            String bookingRef = "BK-" + (DataStore.getReservations().size() + 101);

            boolean bookingSuccess = employee.bookFlight(DataStore.getReservations(), bookingRef, passenger, flight, seatClass, seatNumber);
            JOptionPane.showMessageDialog(this, bookingSuccess ? "Booked! Ref: " + bookingRef : "Booking failed.");
            DataStore.saveAll();
            showReservations();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }

    private void cancelBooking() {
        String bookingRef = JOptionPane.showInputDialog(this, "Booking Reference:");
        if (bookingRef == null) return;
        boolean cancelSuccess = employee.cancelReservation(DataStore.getReservations(), bookingRef);
        JOptionPane.showMessageDialog(this, cancelSuccess ? "Cancelled!" : "Not found or already cancelled.");
        DataStore.saveAll();
        showReservations();
    }
}