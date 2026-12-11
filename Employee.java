import java.util.ArrayList;

public class Employee extends Person {
    public Employee(int id, String username, String name, String password, String phone) {
        super(id, username, name, password, phone);
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    public Passenger getPassengerById(ArrayList<Person> users, int id) {
        for (Person p : users) {
            if (p instanceof Passenger && p.getId() == id) {
                return (Passenger) p;
            }
        }
        return null;
    }

    public ArrayList<Flight> searchFlight(ArrayList<Flight> flights, String from, String to, String date) {
        ArrayList<Flight> result = new ArrayList<>();
        for (Flight f : flights) {
            if (f.getFrom().equalsIgnoreCase(from.trim()) &&
                    f.getTo().equalsIgnoreCase(to.trim()) &&
                    f.getDate().equalsIgnoreCase(date.trim()) &&
                    !f.getStatus().equalsIgnoreCase("Cancelled")) {
                result.add(f);
            }
        }
        return result;
    }

    public boolean updateFlightStatus(ArrayList<Flight> flights, ArrayList<Reservation> reservations,
                                      String flightNumber, String newStatus) {
        for (Flight f : flights) {
            if (f.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                f.setStatus(newStatus);
                if (newStatus.equalsIgnoreCase("Cancelled")) {
                    for (Reservation r : reservations) {
                        if (r.getFlight() != null &&
                                r.getFlight().getFlightNumber().equalsIgnoreCase(flightNumber) &&
                                r.isActive()) {
                            r.cancel();
                        }
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean bookFlight(ArrayList<Reservation> reservations, String bookingRef,
                              Passenger passenger, Flight flight, String seatTypeName, int seatNumber) {
        if (passenger == null || flight == null || flight.getStatus().equalsIgnoreCase("Cancelled")) {
            return false;
        }

        for (Reservation r : reservations) {
            if (r.getBookingRef().equalsIgnoreCase(bookingRef)) {
                return false;
            }
            if (r.isActive() &&
                    r.getFlight() != null &&
                    r.getFlight().getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {
                if (r.getPassenger().getId() == passenger.getId()) {
                    return false;
                }
                if (r.getSeatType() != null &&
                        r.getSeatType().getName().equalsIgnoreCase(seatTypeName) &&
                        r.getSeatNumber() == seatNumber) {
                    return false;
                }
            }
        }

        Seat seat = flight.getSeatTypeByName(seatTypeName);
        if (seat == null || seatNumber < 1 || seatNumber > seat.getTotalSeats()) {
            return false;
        }

        if (!seat.bookSeat()) {
            return false;
        }

        Reservation newReservation = new Reservation(bookingRef, passenger, flight, seat, seatNumber);
        reservations.add(newReservation);
        return true;
    }

    public Reservation getReservationByRef(ArrayList<Reservation> reservations, String bookingRef) {
        for (Reservation r : reservations) {
            if (r.getBookingRef().equalsIgnoreCase(bookingRef)) {
                return r;
            }
        }
        return null;
    }

    public boolean cancelReservation(ArrayList<Reservation> reservations, String bookingRef) {
        Reservation reservation = getReservationByRef(reservations, bookingRef);
        if (reservation != null) {
            return reservation.cancel();
        }
        return false;
    }
}