public class Ticket {
    private String bookingRef;
    private String passengerName;
    private String flightNumber;
    private int seatNumber;
    private String origin;
    private String destination;
    private String departureDate;
    private String departureTime;

    public Ticket() {
        bookingRef = "N/A";
        passengerName = "N/A";
        flightNumber = "N/A";
        seatNumber = 0;
        origin = "N/A";
        destination = "N/A";
        departureDate = "N/A";
        departureTime = "N/A";
    }

    public Ticket(String bookingRef, String passengerName,
                  String flightNumber, int seatNumber,
                  String origin, String destination,
                  String departureDate, String departureTime) {
        this.bookingRef = bookingRef;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.seatNumber = seatNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
    }

    public String getBookingRef() { return bookingRef; }
    public String getPassengerName() { return passengerName; }
    public String getFlightNumber() { return flightNumber; }
    public int getSeatNumber() { return seatNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureDate() { return departureDate; }
    public String getDepartureTime() { return departureTime; }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public boolean setSeatNumber(int seatNumber) {
        if (seatNumber > 0) {
            this.seatNumber = seatNumber;
            return true;
        }
        return false;
    }

    public String print() {
        return "==============================\n"
                + "       BOARDING TICKET        \n"
                + "==============================\n"
                + "Booking Ref : " + bookingRef + "\n"
                + "Passenger   : " + passengerName + "\n"
                + "Flight      : " + flightNumber + "\n"
                + "Route       : " + origin + " -> " + destination + "\n"
                + "Date & Time : " + departureDate + " at " + departureTime + "\n"
                + "Seat Number : " + seatNumber + "\n"
                + "==============================";
    }

    @Override
    public String toString() {
        return bookingRef + "|"
                + passengerName + "|"
                + flightNumber + "|"
                + seatNumber + "|"
                + origin + "|"
                + destination + "|"
                + departureDate + "|"
                + departureTime;
    }
}