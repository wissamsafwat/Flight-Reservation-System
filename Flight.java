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

    public boolean addSeat(Seat seatType) {
        if (seatType == null) {
            return false;
        }
        for (Seat existing : seatTypes) {
            if (existing.getName().equalsIgnoreCase(seatType.getName())) {
                return false;
            }
        }
        seatTypes.add(seatType);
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

    public Seat getSeatTypeByName(String seatTypeName) {
        for (Seat s : seatTypes) {
            if (s.getName().equalsIgnoreCase(seatTypeName)) {
                return s;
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

    public int getAvailableSeats(String seatTypeName) {
        for (Seat s : seatTypes) {
            if (s.getName().equalsIgnoreCase(seatTypeName)) {
                return s.getAvailableSeats();
            }
        }
        return 0;
    }

    public boolean hasSeatOverlap(String seatTypeName, int seatNum) {
        Seat targetTier = getSeatTypeByName(seatTypeName);
        if (targetTier == null || seatNum < 1 || seatNum > targetTier.getTotalSeats()) {
            return true;
        }

        for (Reservation r : DataStore.getReservations()) {
            if (r.getFlight().getFlightNumber().equalsIgnoreCase(this.flightNumber)
                    && r.getSeatType().getName().equalsIgnoreCase(seatTypeName)
                    && r.getSeatNumber() == seatNum
                    && !r.getStatus().equalsIgnoreCase("Cancelled")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder seatsStr = new StringBuilder();
        for (int i = 0; i < seatTypes.size(); i++) {
            seatsStr.append(seatTypes.get(i).toString());
            if (i < seatTypes.size() - 1) {
                seatsStr.append(";");
            }
        }
        return flightNumber + ","
                + from + ","
                + to + ","
                + date + ","
                + time + ","
                + status + ","
                + seatsStr.toString();
    }
}