import java.util.ArrayList;

public class Admin extends Person {
    public Admin(int id, String name, String password, String phone) {
        super(id, name, password, phone);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    public boolean addUser(ArrayList<Person> users, Person newUser) {
        for (Person user : users) {
            if (user.getId() == newUser.getId()) {
                return false;
            }
        }
        users.add(newUser);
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
            for (int targetIndex = 0; targetIndex < users.size(); targetIndex++) {
                if (users.get(targetIndex).getId() == id) {
                    for (int otherIndex = 0; otherIndex < users.size(); otherIndex++) {
                        if (users.get(otherIndex).getId() == updatedUser.getId() && otherIndex != targetIndex) {
                            return false;
                        }
                    }
                    users.set(targetIndex, updatedUser);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean deleteUser(ArrayList<Person> users, int id) {
        if (id == 1 || id == this.getId()) {
            return false;
        }
        Person userToDelete = getUserById(users, id);
        if (userToDelete != null) {
            users.remove(userToDelete);
            return true;
        }
        return false;
    }

    public ArrayList<Person> searchUsers(ArrayList<Person> users, String keyword) {
        ArrayList<Person> result = new ArrayList<>();
        String searchKey = keyword.toLowerCase().trim();
        for (Person user : users) {
            if (user.getName().toLowerCase().contains(searchKey)
                    || user.getPhone().toLowerCase().contains(searchKey)
                    || user.getRole().toLowerCase().contains(searchKey)
                    || String.valueOf(user.getId()).contains(searchKey)) {
                result.add(user);
            }
        }
        return result;
    }

    public boolean addFlight(ArrayList<Flight> flights, Flight flight) {
        for (Flight existingFlight : flights) {
            if (existingFlight.getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {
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
        for (int flightIndex = 0; flightIndex < flights.size(); flightIndex++) {
            if (flights.get(flightIndex).getFlightNumber().equalsIgnoreCase(flightNumber)) {
                if (flight.getSeatTypes().isEmpty()) {
                    for (Seat existingSeat : flights.get(flightIndex).getSeatTypes()) {
                        flight.addSeat(existingSeat);
                    }
                }
                flights.set(flightIndex, flight);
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
        String searchKey = keyword.toLowerCase().trim();
        for (Flight flight : flights) {
            if (flight.getFlightNumber().toLowerCase().contains(searchKey)
                    || flight.getFrom().toLowerCase().contains(searchKey)
                    || flight.getTo().toLowerCase().contains(searchKey)
                    || flight.getDate().toLowerCase().contains(searchKey)
                    || flight.getStatus().toLowerCase().contains(searchKey)) {
                result.add(flight);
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
        double totalRevenue = 0;
        for (Reservation reservation : reservations) {
            if (reservation.isActive()) {
                totalRevenue += reservation.getTotal();
            }
        }
        return totalRevenue;
    }
}