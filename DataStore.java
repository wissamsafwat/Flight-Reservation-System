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

    public static Person login(String username, String password) {
        for (Person u : users) {
            if (u.getUsername().equals(username) && u.checkPassword(password)) {
                return u;
            }
        }
        return null;
    }

    public static Person findUserById(int id) {
        for (Person u : users) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    public static Flight findFlightByNumber(String flightNumber) {
        for (Flight f : flights) {
            if (f.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                return f;
            }
        }
        return null;
    }

    public static void saveAll() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (Person u : users) {
                pw.println(u.toString());
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(FLIGHTS_FILE))) {
            for (Flight f : flights) {
                pw.println(f.toString());
            }
        } catch (IOException e) {
            System.out.println("Error saving flights: " + e.getMessage());
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(RESERVATIONS_FILE))) {
            for (Reservation r : reservations) {
                pw.println(r.toString());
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

        // 1. Load Users
        File uFile = new File(USERS_FILE);
        if (uFile.exists()) {
            try (Scanner sc = new Scanner(uFile)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] p = line.split("\\|");
                    int id = Integer.parseInt(p[0]);
                    String username = p[1];
                    String name = p[2];
                    String password = p[3];
                    String phone = p[4];
                    String role = p[5];

                    if (role.equalsIgnoreCase("Admin")) {
                        users.add(new Admin(id, username, name, password, phone));
                    } else if (role.equalsIgnoreCase("Employee")) {
                        users.add(new Employee(id, username, name, password, phone));
                    } else if (role.equalsIgnoreCase("Passenger")) {
                        String passport = (p.length > 6) ? p[6] : "N/A";
                        users.add(new Passenger(id, username, name, password, phone, passport));
                    }
                }
            } catch (Exception e) {
                System.out.println("Error loading users: " + e.getMessage());
            }
        } else {
            // Seed default Admin account on first run so you can log in
            users.add(new Admin(1, "admin", "System Admin", "admin123", "01000000000"));
        }

        // 2. Load Flights & Seats
        File fFile = new File(FLIGHTS_FILE);
        if (fFile.exists()) {
            try (Scanner sc = new Scanner(fFile)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split(",");
                    Flight f = new Flight(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                    if (parts.length > 6 && !parts[6].isEmpty()) {
                        for (String seatStr : parts[6].split(";")) {
                            String[] s = seatStr.split("\\|");
                            Seat seat = new Seat(s[0], Double.parseDouble(s[1]), Integer.parseInt(s[2]));
                            int booked = Integer.parseInt(s[3]);
                            for (int i = 0; i < booked; i++) {
                                seat.bookSeat();
                            }
                            f.addSeat(seat);
                        }
                    }
                    flights.add(f);
                }
            } catch (Exception e) {
                System.out.println("Error loading flights: " + e.getMessage());
            }
        }

        // 3. Load Reservations & rebuild Tickets
        File rFile = new File(RESERVATIONS_FILE);
        if (rFile.exists()) {
            try (Scanner sc = new Scanner(rFile)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] p = line.split("\\|");
                    String bookingRef = p[0];
                    int passengerId = Integer.parseInt(p[1]);
                    String flightNum = p[2];
                    String seatTypeName = p[3];
                    int seatNumber = Integer.parseInt(p[4]);
                    String status = p[5];
                    String bookingDate = p[6];

                    Person user = findUserById(passengerId);
                    Flight flight = findFlightByNumber(flightNum);
                    if (user instanceof Passenger && flight != null) {
                        Seat seat = flight.getSeatTypeByName(seatTypeName);
                        Reservation r = new Reservation(bookingRef, (Passenger) user, flight, seat, seatNumber, bookingDate);
                        if (status.equalsIgnoreCase("CANCELLED")) {
                            // Set cancelled directly without decrementing seat count a second time
                            r.cancel();
                            if (seat != null) seat.bookSeat();
                        } else if (r.getTicket() != null) {
                            tickets.add(r.getTicket());
                        }
                        reservations.add(r);
                    }
                }
            } catch (Exception e) {
                System.out.println("Error loading reservations: " + e.getMessage());
            }
        }
    }

    public static String generateFlightReport() {
        Admin helper = new Admin(0, "", "", "", "");
        return helper.getFlightReport(flights, reservations);
    }

    public static String generateRevenueReport() {
        double totalRevenue = 0;
        StringBuilder sb = new StringBuilder("=== Revenue & Seat Report ===\n");
        for (Flight f : flights) {
            sb.append("Flight ").append(f.getFlightNumber()).append(":\n");
            for (Seat s : f.getSeatTypes()) {
                sb.append("  - ").append(s.getName())
                        .append(": Booked ").append(s.getBookedSeats())
                        .append(" / Available ").append(s.getAvailableSeats()).append("\n");
            }
        }
        for (Reservation r : reservations) {
            if (r.isActive()) {
                totalRevenue += r.getTotal();
            }
        }
        sb.append("Total Confirmed Revenue: $").append(totalRevenue);
        return sb.toString();
    }
}