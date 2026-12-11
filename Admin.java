import java.util.ArrayList;

public class Admin extends Person {
    public Admin(int id, String username, String name, String password, String phone) {
        super(id, username, name, password, phone);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    public boolean addUser(ArrayList<Person> users, Person nUser) {
        for (Person user : users) {
            if (user.getId() == nUser.getId()) {
                return false;
            }
        }
        users.add(nUser);
        return true;
    }

    public Person getUserById(ArrayList<Person> users, int id) {
        for (Person user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    public boolean updateUser(ArrayList<Person> users, int id, Person updatedUser) {
        if (getUserById(users, id) != null) {
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId() == id) {
                    for (int j = 0; j < users.size(); j++) {
                        if (users.get(j).getId() == updatedUser.getId() && j != i) {
                            return false;
                        }
                    }
                    users.set(i, updatedUser);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean deleteUser(ArrayList<Person> users, int id) {
        Person userToDelete = getUserById(users, id);
        if (userToDelete != null) {
            users.remove(userToDelete);
            return true;
        }
        return false;
    }

    public ArrayList<Person> searchUsers(ArrayList<Person> users, String keyword) {
        ArrayList<Person> result = new ArrayList<>();
        String key = keyword.toLowerCase();
        for (Person user : users) {
            if (user.getName().toLowerCase().contains(key) ||
                    user.getPhone().toLowerCase().contains(key) ||
                    user.getRole().toLowerCase().contains(key) ||
                    String.valueOf(user.getId()).contains(key)) {
                result.add(user);
            }
        }
        return result;
    }

    public boolean addFlight(ArrayList<Flight> flights, Flight flight) {
        for (Flight f : flights) {
            if (f.getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {
                return false;
            }
        }
        flights.add(flight);
        return true;
    }

    public Flight getFlightByNumber(ArrayList<Flight> flights, String flightNumber) {
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                return flight;
            }
        }
        return null;
    }

    public boolean updateFlight(ArrayList<Flight> flights, String flightNumber, Flight flight) {
        for (int i = 0; i < flights.size(); i++) {
            if (flights.get(i).getFlightNumber().equalsIgnoreCase(flightNumber)) {
                if (flight.getSeatTypes().isEmpty()) {
                    for (Seat s : flights.get(i).getSeatTypes()) {
                        flight.addSeat(s);
                    }
                }
                flights.set(i, flight);
                return true;
            }
        }
        return false;
    }

    public boolean deleteFlight(ArrayList<Flight> flights, String flightNumber) {
        Flight flightToDelete = getFlightByNumber(flights, flightNumber);
        if (flightToDelete != null) {
            flights.remove(flightToDelete);
            return true;
        }
        return false;
    }

    public ArrayList<Flight> searchFlights(ArrayList<Flight> flights, String keyword) {
        ArrayList<Flight> result = new ArrayList<>();
        String key = keyword.toLowerCase().trim();
        for (Flight f : flights) {
            if (f.getFlightNumber().toLowerCase().contains(key) ||
                    f.getFrom().toLowerCase().contains(key) ||
                    f.getTo().toLowerCase().contains(key) ||
                    f.getDate().toLowerCase().contains(key) ||
                    f.getStatus().toLowerCase().contains(key)) {
                result.add(f);
            }
        }
        return result;
    }

    public boolean addSeatToFlight(ArrayList<Flight> flights, String flightNumber, Seat seat) {
        Flight flight = getFlightByNumber(flights, flightNumber);
        if (flight != null) {
            return flight.addSeat(seat);
        }
        return false;
    }

    public boolean updateSeat(ArrayList<Flight> flights, String flightNumber, String seatName, double newPrice, int newTotalSeats) {
        Flight flight = getFlightByNumber(flights, flightNumber);
        if (flight != null) {
            Seat seat = flight.getSeatTypeByName(seatName);
            if (seat != null) {
                if (newPrice <= 0 || newTotalSeats < seat.getBookedSeats()) {
                    return false;
                }
                seat.setPrice(newPrice);
                seat.setTotalSeats(newTotalSeats);
                return true;
            }
        }
        return false;
    }

    public double getTotalRevenue(ArrayList<Reservation> reservations) {
        double total = 0;
        for (Reservation r : reservations) {
            if (r.isActive()) {
                total += r.getTotal();
            }
        }
        return total;
    }

    public String getFlightReport(ArrayList<Flight> flights, ArrayList<Reservation> reservations) {
        int scheduled = 0, delayed = 0, cancelled = 0;
        StringBuilder sb = new StringBuilder("=== Flight Report ===\n");
        for (Flight f : flights) {
            if (f.getStatus().equalsIgnoreCase("Scheduled")) scheduled++;
            else if (f.getStatus().equalsIgnoreCase("Delayed")) delayed++;
            else if (f.getStatus().equalsIgnoreCase("Cancelled")) cancelled++;

            int activeCount = 0;
            for (Reservation r : reservations) {
                if (r.isActive() && r.getFlight().getFlightNumber().equalsIgnoreCase(f.getFlightNumber())) {
                    activeCount++;
                }
            }
            sb.append(f.getFlightNumber()).append(" (").append(f.getFrom()).append(" -> ").append(f.getTo())
                    .append(") | Status: ").append(f.getStatus())
                    .append(" | Active Reservations: ").append(activeCount).append("\n");
        }
        sb.append("Summary -> Scheduled: ").append(scheduled)
                .append(", Delayed: ").append(delayed)
                .append(", Cancelled: ").append(cancelled);
        return sb.toString();
    }
}