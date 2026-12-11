import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PassengerPage extends JFrame {
    private Passenger passenger;
    private JTextArea display = new JTextArea();

    public PassengerPage(Passenger passenger) {
        this.passenger = passenger;
        setTitle("Passenger - " + passenger.getName());
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        display.setEditable(false);
        add(new JScrollPane(display), BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(2, 3, 6, 6));
        JButton b1 = new JButton("All Flights");
        JButton b2 = new JButton("Search Flights");
        JButton b3 = new JButton("Book Flight");
        JButton b4 = new JButton("My Bookings");
        JButton b5 = new JButton("View Ticket / Cancel");
        JButton b6 = new JButton("Logout");

        b1.addActionListener(e -> showFlights(DataStore.getFlights()));
        b2.addActionListener(e -> searchFlights());
        b3.addActionListener(e -> bookFlight());
        b4.addActionListener(e -> showMyBookings());
        b5.addActionListener(e -> ticketOrCancel());
        b6.addActionListener(e -> { DataStore.saveAll(); new LoginPage().setVisible(true); dispose(); });

        btns.add(b1); btns.add(b2); btns.add(b3);
        btns.add(b4); btns.add(b5); btns.add(b6);
        add(btns, BorderLayout.SOUTH);

        showFlights(DataStore.getFlights());
    }

    private void showFlights(ArrayList<Flight> list) {
        StringBuilder sb = new StringBuilder("=== FLIGHTS ===\n");
        for (Flight f : list) sb.append(passenger.getFlightDetails(f)).append("\n");
        display.setText(sb.toString());
    }

    private void searchFlights() {
        String from = JOptionPane.showInputDialog(this, "From:");
        if (from == null) return;
        String to = JOptionPane.showInputDialog(this, "To:");
        String date = JOptionPane.showInputDialog(this, "Date (or leave blank):");
        showFlights(passenger.searchFlights(DataStore.getFlights(), from, to, date));
    }

    private void bookFlight() {
        try {
            String fNum = JOptionPane.showInputDialog(this, "Flight Number:");
            Flight f = DataStore.findFlightByNumber(fNum);
            if (f == null) { JOptionPane.showMessageDialog(this, "Flight not found."); return; }

            String seatName = JOptionPane.showInputDialog(this, "Seat Class:");
            Seat seat = f.getSeatTypeByName(seatName);
            int seatNum = Integer.parseInt(JOptionPane.showInputDialog(this, "Seat Number:"));

            Reservation r = passenger.bookReservation(DataStore.getReservations(), f, seat, seatNum);
            if (r != null) {
                DataStore.saveAll();
                JOptionPane.showMessageDialog(this, r.getTicket().print());
                showMyBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Booking failed (seat taken, full, or already booked).");
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }

    private void showMyBookings() {
        StringBuilder sb = new StringBuilder("=== MY RESERVATIONS ===\n");
        for (Reservation r : passenger.getMyReservations(DataStore.getReservations())) {
            sb.append(r).append("\n");
        }
        display.setText(sb.toString());
    }

    private void ticketOrCancel() {
        String ref = JOptionPane.showInputDialog(this, "Enter Booking Ref:");
        if (ref == null) return;
        for (Reservation r : passenger.getMyReservations(DataStore.getReservations())) {
            if (r.getBookingRef().equalsIgnoreCase(ref.trim())) {
                int choice = JOptionPane.showConfirmDialog(this,
                        r.getTicket().print() + "\n\nDo you want to CANCEL this booking?",
                        "Ticket", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    passenger.cancelReservation(r);
                    DataStore.saveAll();
                    showMyBookings();
                }
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Booking not found.");
    }
}