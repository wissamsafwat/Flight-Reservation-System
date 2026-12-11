public class Seat {
    private String name;
    private double price;
    private int totalSeats;
    private int bookedSeats;

    public Seat(String name, double price, int totalSeats) {
        this.name = name;
        this.price = price;
        this.totalSeats = totalSeats;
        this.bookedSeats = 0;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getBookedSeats() {
        return bookedSeats;
    }

    public int getAvailableSeats() {
        return totalSeats - bookedSeats;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        if (price > 0) {
            this.price = price;
        }
    }

    public void setTotalSeats(int totalSeats) {
        if (totalSeats >= this.bookedSeats) {
            this.totalSeats = totalSeats;
        }
    }

    public boolean bookSeat() {
        if (this.bookedSeats < this.totalSeats) {
            this.bookedSeats++;
            return true;
        }
        return false;
    }

    public void releaseSeat() {
        if (this.bookedSeats > 0) {
            this.bookedSeats--;
        }
    }

    @Override
    public String toString() {
        return name + "|" + price + "|" + totalSeats + "|" + bookedSeats;
    }
}