import java.time.LocalDate;

public class Reservation {
    private String bookingRef;
    private Passenger passenger;
    private Flight flight;
    private Seat seatType;
    private int seatNumber;
    private String status;
    private String bookingDate;
    private Ticket ticket;

    public Reservation() {
        this.bookingRef = "000";
        this.passenger = null;
        this.flight = null;
        this.seatType = null;
        this.seatNumber = 0;
        this.status = "PENDING";
        this.bookingDate = LocalDate.now().toString();
        this.ticket = null;
    }

    public Reservation(String bookingRef, Passenger passenger,
                       Flight flight, Seat seatType, int seatNumber) {
        this(bookingRef, passenger, flight, seatType, seatNumber, LocalDate.now().toString());
    }

    public Reservation(String bookingRef, Passenger passenger,
                       Flight flight, Seat seatType,
                       int seatNumber, String bookingDate) {
        this.bookingRef = bookingRef;
        this.passenger = passenger;
        this.flight = flight;
        this.seatType = seatType;
        this.seatNumber = seatNumber;
        this.bookingDate = bookingDate;
        this.status = "CONFIRMED";
        this.ticket = generateTicket();
    }

    public String getBookingRef() {
        return bookingRef;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public Seat getSeatType() {
        return seatType;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public String getStatus() {
        return status;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setSeatType(Seat seatType) {
        this.seatType = seatType;
    }

    public boolean setSeatNumber(int seatNumber) {
        if (seatNumber > 0) {
            this.seatNumber = seatNumber;
            return true;
        }
        return false;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public double getTotal() {
        if (seatType != null) {
            return seatType.getPrice();
        }
        return 0.0;
    }

    public boolean validateBooking() {
        if (passenger == null || flight == null || seatType == null) {
            return false;
        }
        if (flight.getStatus().equalsIgnoreCase("Cancelled")) {
            return false;
        }
        if (seatNumber < 1 || seatNumber > seatType.getTotalSeats()) {
            return false;
        }
        return true;
    }

    public Ticket generateTicket() {
        if (passenger == null || flight == null || !isActive()) {
            return null;
        }
        this.ticket = new Ticket(
                bookingRef,
                passenger.getName(),
                flight.getFlightNumber(),
                seatNumber,
                flight.getFrom(),
                flight.getTo(),
                flight.getDate(),
                flight.getTime()
        );
        return this.ticket;
    }

    public boolean isActive() {
        return status != null && status.equalsIgnoreCase("CONFIRMED");
    }

    public boolean cancel() {
        if (isActive()) {
            status = "CANCELLED";
            if (seatType != null) {
                seatType.releaseSeat();
            }
            ticket = null;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        String passengerIdText = (passenger != null) ? String.valueOf(passenger.getId()) : "0";
        String flightNumberText = (flight != null) ? flight.getFlightNumber() : "N/A";
        String seatTypeName = (seatType != null) ? seatType.getName() : "N/A";
        return bookingRef + "|"
                + passengerIdText + "|"
                + flightNumberText + "|"
                + seatTypeName + "|"
                + seatNumber + "|"
                + status + "|"
                + bookingDate;
    }
}