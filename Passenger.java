import java.util.ArrayList;

public class Passenger extends Person {
    private String passportNumber;

    public Passenger(int id, String username, String name, String password, String phone, String passportNumber) {
        super(id, username, name, password, phone);
        this.passportNumber = passportNumber;
    }

    @Override
    public String getRole() {
        return "Passenger";
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public ArrayList<Flight> searchFlights(ArrayList<Flight> flights, String from, String to, String date) {
        ArrayList<Flight> result = new ArrayList<>();
        for (Flight f : flights) {
            boolean matchFrom = f.getFrom().equalsIgnoreCase(from.trim());
            boolean matchTo = f.getTo().equalsIgnoreCase(to.trim());
            boolean matchDate = (date == null || date.trim().isEmpty()) || f.getDate().equalsIgnoreCase(date.trim());

            if (matchFrom && matchTo && matchDate) {
                result.add(f);
            }
        }
        return result;
    }

    public String getFlightDetails(Flight flight) {
        StringBuilder sb = new StringBuilder();
        sb.append("Flight: ").append(flight.getFlightNumber()).append("\n")
                .append("Route: ").append(flight.getFrom()).append(" -> ").append(flight.getTo()).append("\n")
                .append("Date & Time: ").append(flight.getDate()).append(" at ").append(flight.getTime()).append("\n")
                .append("Status: ").append(flight.getStatus()).append("\n")
                .append("Seat Types:\n");

        for (Seat seatType : flight.getSeatTypes()) {
            sb.append(" - ").append(seatType.getName())
                    .append(": $").append(seatType.getPrice())
                    .append(" (Available: ").append(seatType.getAvailableSeats())
                    .append("/").append(seatType.getTotalSeats()).append(")\n");
        }
        return sb.toString();
    }

    public Reservation bookReservation(ArrayList<Reservation> reservations, Flight flight, Seat seatType, int seatNumber) {
        if (flight == null || flight.getStatus().equalsIgnoreCase("Cancelled")) {
            return null;
        }

        if (seatType == null || seatType.getAvailableSeats() <= 0
                || seatNumber < 1 || seatNumber > seatType.getTotalSeats()) {
            return null;
        }

        for (Reservation r : reservations) {
            if (r.getStatus().equalsIgnoreCase("Confirmed")
                    && r.getFlight().getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {

                if (r.getPassenger().getId() == this.getId()) {
                    return null;
                }

                if (r.getSeatType().getName().equalsIgnoreCase(seatType.getName())
                        && r.getSeatNumber() == seatNumber) {
                    return null;
                }
            }
        }

        if (!seatType.bookSeat()) {
            return null;
        }

        String bookingRef = "BK-" + (reservations.size() + 101);
        Reservation newReservation = new Reservation(bookingRef, this, flight, seatType, seatNumber);
        reservations.add(newReservation);
        return newReservation;
    }

    public ArrayList<Reservation> getMyReservations(ArrayList<Reservation> allReservations) {
        ArrayList<Reservation> myList = new ArrayList<>();
        for (Reservation r : allReservations) {
            if (r.getPassenger().getId() == this.getId()) {
                myList.add(r);
            }
        }
        return myList;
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

    @Override
    public String toString() {
        return super.toString() + "|" + passportNumber;
    }
}