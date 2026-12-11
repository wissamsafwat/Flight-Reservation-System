import javax.swing.*;
import java.awt.*;

public class EmployeePage extends JFrame {
    private Employee employee;
    private JTextArea display = new JTextArea();

    public EmployeePage(Employee employee) {
        this.employee = employee;
        setTitle("Employee - " + employee.getName());
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        display.setEditable(false);
        add(new JScrollPane(display), BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(2, 3, 6, 6));
        JButton b1 = new JButton("View Flights");
        JButton b2 = new JButton("Update Status");
        JButton b3 = new JButton("Book for Passenger");
        JButton b4 = new JButton("Cancel Booking");
        JButton b5 = new JButton("View Reservations");
        JButton b6 = new JButton("Logout");

        b1.addActionListener(e -> showFlights());
        b2.addActionListener(e -> updateStatus());
        b3.addActionListener(e -> bookForPassenger());
        b4.addActionListener(e -> cancelBooking());
        b5.addActionListener(e -> showReservations());
        b6.addActionListener(e -> { DataStore.saveAll(); new LoginPage().setVisible(true); dispose(); });

        btns.add(b1); btns.add(b2); btns.add(b3);
        btns.add(b4); btns.add(b5); btns.add(b6);
        add(btns, BorderLayout.SOUTH);

        showFlights();
    }

    private void showFlights() {
        StringBuilder sb = new StringBuilder("=== FLIGHTS ===\n");
        for (Flight f : DataStore.getFlights()) sb.append(f).append("\n");
        display.setText(sb.toString());
    }

    private void showReservations() {
        StringBuilder sb = new StringBuilder("=== RESERVATIONS ===\n");
        for (Reservation r : DataStore.getReservations()) sb.append(r).append("\n");
        display.setText(sb.toString());
    }

    private void updateStatus() {
        String fNum = JOptionPane.showInputDialog(this, "Flight Number:");
        if (fNum == null) return;
        String status = JOptionPane.showInputDialog(this, "New Status (Scheduled / Delayed / Cancelled):");
        boolean ok = employee.updateFlightStatus(DataStore.getFlights(), DataStore.getReservations(), fNum, status);
        JOptionPane.showMessageDialog(this, ok ? "Status Updated!" : "Flight not found.");
        DataStore.saveAll();
        showFlights();
    }

    private void bookForPassenger() {
        try {
            int pId = Integer.parseInt(JOptionPane.showInputDialog(this, "Passenger ID:"));
            Passenger p = employee.getPassengerById(DataStore.getUsers(), pId);
            String fNum = JOptionPane.showInputDialog(this, "Flight Number:");
            Flight f = DataStore.findFlightByNumber(fNum);
            String seatType = JOptionPane.showInputDialog(this, "Seat Class:");
            int seatNum = Integer.parseInt(JOptionPane.showInputDialog(this, "Seat Number:"));
            String ref = "BK-" + (DataStore.getReservations().size() + 101);

            boolean ok = employee.bookFlight(DataStore.getReservations(), ref, p, f, seatType, seatNum);
            JOptionPane.showMessageDialog(this, ok ? "Booked! Ref: " + ref : "Booking failed.");
            DataStore.saveAll();
            showReservations();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }

    private void cancelBooking() {
        String ref = JOptionPane.showInputDialog(this, "Booking Reference:");
        if (ref == null) return;
        boolean ok = employee.cancelReservation(DataStore.getReservations(), ref);
        JOptionPane.showMessageDialog(this, ok ? "Cancelled!" : "Not found or already cancelled.");
        DataStore.saveAll();
        showReservations();
    }
}