import java.util.ArrayList;

public class Flight {
    private String flightNumber;
    private String from;
    private String to;
    private String date;
    private String time;
    private String status;
    private ArrayList<Seat> seatTypes;

    public Flight(String flightNumber, String from, String to, String date, String time, String status) {
        this.flightNumber = flightNumber;
        this.from = from;
        this.to = to;
        this.date = date;
        this.time = time;
        this.status = status;
        this.seatTypes = new ArrayList<>();
    }

    public boolean addSeat(Seat newSeat) {
        if (newSeat == null) {
            return false;
        }
        for (Seat existingSeat : seatTypes) {
            if (existingSeat.getName().equalsIgnoreCase(newSeat.getName())) {
                return false;
            }
        }
        seatTypes.add(newSeat);
        return true;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public ArrayList<Seat> getSeatTypes() {
        return seatTypes;
    }

    public Seat getSeatTypeByName(String seatClassName) {
        for (Seat seat : seatTypes) {
            if (seat.getName().equalsIgnoreCase(seatClassName)) {
                return seat;
            }
        }
        return null;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public int getAvailableSeats(String seatClassName) {
        for (Seat seat : seatTypes) {
            if (seat.getName().equalsIgnoreCase(seatClassName)) {
                return seat.getAvailableSeats();
            }
        }
        return 0;
    }

    public boolean hasSeatOverlap(String seatClassName, int seatNumber) {
        Seat targetSeat = getSeatTypeByName(seatClassName);
        if (targetSeat == null || seatNumber < 1 || seatNumber > targetSeat.getTotalSeats()) {
            return true;
        }

        for (Reservation reservation : DataStore.getReservations()) {
            if (reservation.getFlight().getFlightNumber().equalsIgnoreCase(this.flightNumber)
                    && reservation.getSeatType().getName().equalsIgnoreCase(seatClassName)
                    && reservation.getSeatNumber() == seatNumber
                    && !reservation.getStatus().equalsIgnoreCase("Cancelled")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder seatsData = new StringBuilder();
        for (int seatIndex = 0; seatIndex < seatTypes.size(); seatIndex++) {
            seatsData.append(seatTypes.get(seatIndex).toString());
            if (seatIndex < seatTypes.size() - 1) {
                seatsData.append(";");
            }
        }
        return flightNumber + ","
                + from + ","
                + to + ","
                + date + ","
                + time + ","
                + status + ","
                + seatsData.toString();
    }
}