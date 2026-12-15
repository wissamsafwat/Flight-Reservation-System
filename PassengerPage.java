import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PassengerPage extends JFrame {
    private Passenger passenger;
    private JTextArea outputArea = new JTextArea();

    public PassengerPage(Passenger passenger) {
        this.passenger = passenger;
        setTitle("Passenger - " + passenger.getName());
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 6, 6));
        JButton allFlightsButton = new JButton("All Flights");
        JButton searchFlightsButton = new JButton("Search Flights");
        JButton bookFlightButton = new JButton("Book Flight");
        JButton myBookingsButton = new JButton("My Bookings");
        JButton viewTicketOrCancelButton = new JButton("View Ticket / Cancel");
        JButton logoutButton = new JButton("Logout");

        allFlightsButton.addActionListener(e -> showFlights(DataStore.getFlights()));
        searchFlightsButton.addActionListener(e -> searchFlights());
        bookFlightButton.addActionListener(e -> bookFlight());
        myBookingsButton.addActionListener(e -> showMyBookings());
        viewTicketOrCancelButton.addActionListener(e -> ticketOrCancel());
        logoutButton.addActionListener(e -> { DataStore.saveAll(); new LoginPage().setVisible(true); dispose(); });

        buttonPanel.add(allFlightsButton); buttonPanel.add(searchFlightsButton); buttonPanel.add(bookFlightButton);
        buttonPanel.add(myBookingsButton); buttonPanel.add(viewTicketOrCancelButton); buttonPanel.add(logoutButton);
        add(buttonPanel, BorderLayout.SOUTH);

        showFlights(DataStore.getFlights());
    }

    private void showFlights(ArrayList<Flight> flights) {
        StringBuilder output = new StringBuilder("=== FLIGHTS ===\n");
        for (Flight flight : flights) output.append(passenger.getFlightDetails(flight)).append("\n");
        outputArea.setText(output.toString());
    }

    private void searchFlights() {
        String fromCity = JOptionPane.showInputDialog(this, "From:");
        if (fromCity == null) return;
        String toCity = JOptionPane.showInputDialog(this, "To:");
        if (toCity == null) return;
        String departureDate = JOptionPane.showInputDialog(this, "Date (or leave blank):");
        showFlights(passenger.searchFlights(DataStore.getFlights(), fromCity, toCity, departureDate));
    }

    private void bookFlight() {
        try {
            String flightNumber = JOptionPane.showInputDialog(this, "Flight Number:");
            if (flightNumber == null) return;
            Flight flight = DataStore.findFlightByNumber(flightNumber.trim());
            if (flight == null) { JOptionPane.showMessageDialog(this, "Flight not found."); return; }

            String seatClass = JOptionPane.showInputDialog(this, "Seat Class:");
            if (seatClass == null) return;
            Seat selectedSeat = flight.getSeatTypeByName(seatClass.trim());

            String seatInput = JOptionPane.showInputDialog(this, "Seat Number:");
            if (seatInput == null) return;
            int seatNumber = Integer.parseInt(seatInput.trim());

            Reservation newReservation = passenger.bookReservation(DataStore.getReservations(), flight, selectedSeat, seatNumber);
            if (newReservation != null) {
                DataStore.saveAll();
                JOptionPane.showMessageDialog(this, newReservation.getTicket().print());
                showMyBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Booking failed (seat taken, full, or already booked).");
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }

    private void showMyBookings() {
        StringBuilder output = new StringBuilder("=== MY RESERVATIONS ===\n");
        for (Reservation reservation : passenger.getMyReservations(DataStore.getReservations())) {
            output.append(reservation).append("\n");
        }
        outputArea.setText(output.toString());
    }

    private void ticketOrCancel() {
        String bookingRef = JOptionPane.showInputDialog(this, "Enter Booking Ref:");
        if (bookingRef == null) return;
        for (Reservation reservation : passenger.getMyReservations(DataStore.getReservations())) {
            if (reservation.getBookingRef().equalsIgnoreCase(bookingRef.trim())) {
                int choice = JOptionPane.showConfirmDialog(this,
                        reservation.getTicket().print() + "\n\nDo you want to CANCEL this booking?",
                        "Ticket", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    passenger.cancelReservation(reservation);
                    DataStore.saveAll();
                    showMyBookings();
                }
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Booking not found.");
    }
}