import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class DataStore {
    private static ArrayList<Person> users = new ArrayList<>();
    private static ArrayList<Flight> flights = new ArrayList<>();
    private static ArrayList<Reservation> reservations = new ArrayList<>();
    private static ArrayList<Ticket> tickets = new ArrayList<>();

    private static final String USERS_FILE = "users.txt";
    private static final String FLIGHTS_FILE = "flights.txt";
    private static final String RESERVATIONS_FILE = "reservations.txt";

    public static ArrayList<Person> getUsers() {
        return users;
    }

    public static ArrayList<Flight> getFlights() {
        return flights;
    }

    public static ArrayList<Reservation> getReservations() {
        return reservations;
    }

    public static ArrayList<Ticket> getTickets() {
        return tickets;
    }

    public static Person login(int id, String password) {
        for (Person user : users) {
            if (user.getId() == id && user.checkPassword(password)) {
                return user;
            }
        }
        return null;
    }

    public static int nextId() {
        int maxId = 0;
        for (Person user : users) {
            if (user.getId() > maxId) {
                maxId = user.getId();
            }
        }
        return maxId + 1;
    }

    public static Person findUserById(int id) {
        for (Person user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    public static Flight findFlightByNumber(String flightNumber) {
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                return flight;
            }
        }
        return null;
    }

    public static Reservation findReservationByRef(String bookingRef) {
        for (Reservation reservation : reservations) {
            if (reservation.getBookingRef().equalsIgnoreCase(bookingRef)) {
                return reservation;
            }
        }
        return null;
    }

    public static void saveAll() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (Person user : users) {
                writer.println(user.toString());
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(FLIGHTS_FILE))) {
            for (Flight flight : flights) {
                writer.println(flight.toString());
            }
        } catch (IOException e) {
            System.out.println("Error saving flights: " + e.getMessage());
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(RESERVATIONS_FILE))) {
            for (Reservation reservation : reservations) {
                writer.println(reservation.toString());
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }

    public static void loadAll() {
        users.clear();
        flights.clear();
        reservations.clear();
        tickets.clear();

        File usersFile = new File(USERS_FILE);
        if (usersFile.exists()) {
            try (Scanner scanner = new Scanner(usersFile)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] fields = line.split("\\|");
                    int id = Integer.parseInt(fields[0]);
                    String name = fields[1];
                    String password = fields[2];
                    String phone = fields[3];
                    String role = fields[4];

                    if (role.equalsIgnoreCase("Admin")) {
                        users.add(new Admin(id, name, password, phone));
                    } else if (role.equalsIgnoreCase("Employee")) {
                        users.add(new Employee(id, name, password, phone));
                    } else if (role.equalsIgnoreCase("Passenger")) {
                        users.add(new Passenger(id, name, password, phone));
                    }
                }
            } catch (Exception e) {
                System.out.println("Error loading users: " + e.getMessage());
            }
        }

        if (users.isEmpty()) {
            users.add(new Admin(1, "System Admin", "admin123", "01000000000"));
        }

        File flightsFile = new File(FLIGHTS_FILE);
        if (flightsFile.exists()) {
            try (Scanner scanner = new Scanner(flightsFile)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    Flight flight = new Flight(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                    if (parts.length > 6 && !parts[6].isEmpty()) {
                        for (String seatData : parts[6].split(";")) {
                            String[] seatFields = seatData.split("\\|");
                            Seat seat = new Seat(seatFields[0], Double.parseDouble(seatFields[1]), Integer.parseInt(seatFields[2]));
                            int bookedCount = Integer.parseInt(seatFields[3]);
                            for (int i = 0; i < bookedCount; i++) {
                                seat.bookSeat();
                            }
                            flight.addSeat(seat);
                        }
                    }
                    flights.add(flight);
                }
            } catch (Exception e) {
                System.out.println("Error loading flights: " + e.getMessage());
            }
        }

        File reservationsFile = new File(RESERVATIONS_FILE);
        if (reservationsFile.exists()) {
            try (Scanner scanner = new Scanner(reservationsFile)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] fields = line.split("\\|");
                    String bookingRef = fields[0];
                    int passengerId = Integer.parseInt(fields[1]);
                    String flightNumber = fields[2];
                    String seatTypeName = fields[3];
                    int seatNumber = Integer.parseInt(fields[4]);
                    String status = fields[5];
                    String bookingDate = fields[6];

                    Person user = findUserById(passengerId);
                    Flight flight = findFlightByNumber(flightNumber);
                    if (user instanceof Passenger && flight != null) {
                        Seat seat = flight.getSeatTypeByName(seatTypeName);
                        Reservation reservation = new Reservation(bookingRef, (Passenger) user, flight, seat, seatNumber, bookingDate);
                        if (status.equalsIgnoreCase("CANCELLED")) {
                            reservation.cancel();
                            if (seat != null) seat.bookSeat();
                        } else if (reservation.getTicket() != null) {
                            tickets.add(reservation.getTicket());
                        }
                        reservations.add(reservation);
                    }
                }
            } catch (Exception e) {
                System.out.println("Error loading reservations: " + e.getMessage());
            }
        }
    }

    public static String generateFlightReport() {
        int scheduledCount = 0, delayedCount = 0, cancelledCount = 0;
        StringBuilder report = new StringBuilder("=== FLIGHT STATUS & RESERVATION REPORT ===\n");

        for (Flight flight : flights) {
            String st = flight.getStatus();
            if (st.equalsIgnoreCase("Scheduled")) scheduledCount++;
            else if (st.equalsIgnoreCase("Delayed")) delayedCount++;
            else if (st.equalsIgnoreCase("Cancelled")) cancelledCount++;

            int activeReservations = 0;
            for (Reservation r : reservations) {
                if (r.isActive() && r.getFlight() != null
                        && r.getFlight().getFlightNumber().equalsIgnoreCase(flight.getFlightNumber())) {
                    activeReservations++;
                }
            }

            report.append("Flight ").append(flight.getFlightNumber())
                    .append(" (").append(flight.getFrom()).append(" -> ").append(flight.getTo()).append(")")
                    .append(" | Status: ").append(st)
                    .append(" | Active Reservations: ").append(activeReservations)
                    .append("\n");
        }

        report.append("\nSummary -> Scheduled: ").append(scheduledCount)
                .append(" | Delayed: ").append(delayedCount)
                .append(" | Cancelled: ").append(cancelledCount)
                .append("\n");
        return report.toString();
    }

    public static String generateRevenueReport() {
        double totalRevenue = 0;
        StringBuilder report = new StringBuilder("=== REVENUE & SEAT REPORT ===\n");
        for (Flight flight : flights) {
            report.append("Flight ").append(flight.getFlightNumber()).append(":\n");
            for (Seat seat : flight.getSeatTypes()) {
                report.append("  - ").append(seat.getName())
                        .append(": Booked ").append(seat.getBookedSeats())
                        .append(" / Available ").append(seat.getAvailableSeats()).append("\n");
            }
        }
        for (Reservation reservation : reservations) {
            if (reservation.isActive()) {
                totalRevenue += reservation.getTotal();
            }
        }
        report.append("Total Confirmed Revenue: $").append(totalRevenue);
        return report.toString();
    }

    public static String nextBookingRef() {
        int maxNum = 100;
        for (Reservation r : reservations) {
            try {
                String ref = r.getBookingRef().toUpperCase().replace("BK-", "").trim();
                int num = Integer.parseInt(ref);
                if (num > maxNum) {
                    maxNum = num;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return "BK-" + (maxNum + 1);
    }
}