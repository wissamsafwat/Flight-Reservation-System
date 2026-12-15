import java.util.ArrayList;

public class Employee extends Person {
    public Employee(int id, String name, String password, String phone) {
        super(id, name, password, phone);
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    public Passenger getPassengerById(ArrayList<Person> users, int id) {
        for (Person person : users) {
            if (person instanceof Passenger && person.getId() == id) {
                return (Passenger) person;
            }
        }
        return null;
    }

    public ArrayList<Flight> searchFlight(ArrayList<Flight> flights, String from, String to, String date) {
        ArrayList<Flight> result = new ArrayList<>();
        for (Flight flight : flights) {
            if (flight.getFrom().equalsIgnoreCase(from.trim()) &&
                    flight.getTo().equalsIgnoreCase(to.trim()) &&
                    flight.getDate().equalsIgnoreCase(date.trim()) &&
                    !flight.getStatus().equalsIgnoreCase("Cancelled")) {
                result.add(flight);
            }
        }
        return result;
    }

    public boolean updateFlightStatus(ArrayList<Flight> flights, ArrayList<Reservation> reservations,
                                      String flightNumber, String newStatus) {
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                flight.setStatus(newStatus);
                if (newStatus.equalsIgnoreCase("Cancelled")) {
                    for (Reservation reservation : reservations) {
                        if (reservation.getFlight() != null &&
                                reservation.getFlight().getFlightNumber().equalsIgnoreCase(flightNumber) &&
                                reservation.isActive()) {
                            reservation.cancel();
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

        for (Reservation existingReservation : reservations) {
            if (existingReservation.getBookingRef().equalsIgnoreCase(bookingRef)) {
                return false;
            }
            if (existingReservation.isActive() &&
                    existingReservation.getFlight() != null &&
                    existingReservation.getFlight().getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {
                if (existingReservation.getPassenger().getId() == passenger.getId()) {
                    return false;
                }
                if (existingReservation.getSeatType() != null &&
                        existingReservation.getSeatType().getName().equalsIgnoreCase(seatTypeName) &&
                        existingReservation.getSeatNumber() == seatNumber) {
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
        for (Reservation reservation : reservations) {
            if (reservation.getBookingRef().equalsIgnoreCase(bookingRef)) {
                return reservation;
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