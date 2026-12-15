import java.util.ArrayList;

public class Passenger extends Person {

    public Passenger(int id, String name, String password, String phone) {
        super(id, name, password, phone);
    }

    @Override
    public String getRole() {
        return "Passenger";
    }

    public ArrayList<Flight> searchFlights(ArrayList<Flight> flights, String from, String to, String date) {
        ArrayList<Flight> result = new ArrayList<>();
        for (Flight flight : flights) {
            boolean matchFrom = flight.getFrom().equalsIgnoreCase(from.trim());
            boolean matchTo = flight.getTo().equalsIgnoreCase(to.trim());
            boolean matchDate = (date == null || date.trim().isEmpty()) || flight.getDate().equalsIgnoreCase(date.trim());

            if (matchFrom && matchTo && matchDate) {
                result.add(flight);
            }
        }
        return result;
    }

    public String getFlightDetails(Flight flight) {
        StringBuilder details = new StringBuilder();
        details.append("Flight: ").append(flight.getFlightNumber()).append("\n")
                .append("Route: ").append(flight.getFrom()).append(" -> ").append(flight.getTo()).append("\n")
                .append("Date & Time: ").append(flight.getDate()).append(" at ").append(flight.getTime()).append("\n")
                .append("Status: ").append(flight.getStatus()).append("\n")
                .append("Seat Types:\n");

        for (Seat seat : flight.getSeatTypes()) {
            details.append(" - ").append(seat.getName())
                    .append(": $").append(seat.getPrice())
                    .append(" (Available: ").append(seat.getAvailableSeats())
                    .append("/").append(seat.getTotalSeats()).append(")\n");
        }
        return details.toString();
    }

    public Reservation bookReservation(ArrayList<Reservation> reservations, Flight flight, Seat selectedSeat, int seatNumber) {
        if (flight == null || flight.getStatus().equalsIgnoreCase("Cancelled")) {
            return null;
        }

        if (selectedSeat == null || selectedSeat.getAvailableSeats() <= 0
                || seatNumber < 1 || seatNumber > selectedSeat.getTotalSeats()) {
            return null;
        }

        for (Reservation existingReservation : reservations) {
            if (existingReservation.getStatus().equalsIgnoreCase("Confirmed")
                    && existingReservation.getFlight().getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {

                if (existingReservation.getPassenger().getId() == this.getId()) {
                    return null;
                }

                if (existingReservation.getSeatType().getName().equalsIgnoreCase(selectedSeat.getName())
                        && existingReservation.getSeatNumber() == seatNumber) {
                    return null;
                }
            }
        }

        if (!selectedSeat.bookSeat()) {
            return null;
        }

        String bookingRef = "BK-" + (reservations.size() + 101);
        Reservation newReservation = new Reservation(bookingRef, this, flight, selectedSeat, seatNumber);
        reservations.add(newReservation);
        return newReservation;
    }

    public ArrayList<Reservation> getMyReservations(ArrayList<Reservation> allReservations) {
        ArrayList<Reservation> myReservations = new ArrayList<>();
        for (Reservation reservation : allReservations) {
            if (reservation.getPassenger().getId() == this.getId()) {
                myReservations.add(reservation);
            }
        }
        return myReservations;
    }

    public boolean cancelReservation(Reservation reservation) {
        if (reservation != null
                && reservation.getPassenger().getId() == this.getId()
                && reservation.getStatus().equalsIgnoreCase("Confirmed")) {
            reservation.cancel();
            return true;
        }
        return false;
    }
}