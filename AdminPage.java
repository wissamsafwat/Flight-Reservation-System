import javax.swing.*;
import java.awt.*;

public class AdminPage extends JFrame {
    private Admin admin;
    private JTextArea display = new JTextArea();

    public AdminPage(Admin admin) {
        this.admin = admin;
        setTitle("Admin - " + admin.getName());
        setSize(620, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        display.setEditable(false);
        add(new JScrollPane(display), BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(3, 3, 6, 6));
        JButton b1 = new JButton("View Users");
        JButton b2 = new JButton("Add User");
        JButton b3 = new JButton("Delete User");
        JButton b4 = new JButton("View Flights");
        JButton b5 = new JButton("Add Flight");
        JButton b6 = new JButton("Delete Flight");
        JButton b7 = new JButton("Add/Update Seat");
        JButton b8 = new JButton("Reports");
        JButton b9 = new JButton("Logout");

        b1.addActionListener(e -> showUsers());
        b2.addActionListener(e -> addUser());
        b3.addActionListener(e -> deleteUser());
        b4.addActionListener(e -> showFlights());
        b5.addActionListener(e -> addFlight());
        b6.addActionListener(e -> deleteFlight());
        b7.addActionListener(e -> manageSeat());
        b8.addActionListener(e -> display.setText(DataStore.generateFlightReport() + "\n\n" + DataStore.generateRevenueReport()));
        b9.addActionListener(e -> { DataStore.saveAll(); new LoginPage().setVisible(true); dispose(); });

        btns.add(b1); btns.add(b2); btns.add(b3);
        btns.add(b4); btns.add(b5); btns.add(b6);
        btns.add(b7); btns.add(b8); btns.add(b9);
        add(btns, BorderLayout.SOUTH);

        showFlights();
    }

    private void showUsers() {
        StringBuilder sb = new StringBuilder("=== USERS ===\n");
        for (Person p : DataStore.getUsers()) sb.append(p).append("\n");
        display.setText(sb.toString());
    }

    private void showFlights() {
        StringBuilder sb = new StringBuilder("=== FLIGHTS ===\n");
        for (Flight f : DataStore.getFlights()) sb.append(f).append("\n");
        display.setText(sb.toString());
    }

    private void addUser() {
        try {
            int id = DataStore.getUsers().size() + 1;
            String u = JOptionPane.showInputDialog(this, "Username:");
            if (u == null || u.trim().isEmpty()) return;
            String n = JOptionPane.showInputDialog(this, "Name:");
            String p = JOptionPane.showInputDialog(this, "Password:");
            String ph = JOptionPane.showInputDialog(this, "Phone:");
            String r = JOptionPane.showInputDialog(this, "Role (Admin/Employee/Passenger):");

            Person person = "Admin".equalsIgnoreCase(r) ? new Admin(id, u, n, p, ph)
                    : "Employee".equalsIgnoreCase(r) ? new Employee(id, u, n, p, ph)
                    : new Passenger(id, u, n, p, ph, JOptionPane.showInputDialog(this, "Passport:"));

            JOptionPane.showMessageDialog(this, admin.addUser(DataStore.getUsers(), person) ? "Added! Assigned ID: " + id : "ID exists.");
            DataStore.saveAll();
            showUsers();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }

    private void deleteUser() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog(this, "User ID:"));
            JOptionPane.showMessageDialog(this, admin.deleteUser(DataStore.getUsers(), id) ? "Deleted!" : "Not found.");
            DataStore.saveAll();
            showUsers();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid ID."); }
    }

    private void addFlight() {
        String num = JOptionPane.showInputDialog(this, "Flight Number:");
        if (num == null) return;
        String from = JOptionPane.showInputDialog(this, "From:");
        String to = JOptionPane.showInputDialog(this, "To:");
        String date = JOptionPane.showInputDialog(this, "Date:");
        String time = JOptionPane.showInputDialog(this, "Time:");
        JOptionPane.showMessageDialog(this, admin.addFlight(DataStore.getFlights(), new Flight(num, from, to, date, time, "Scheduled")) ? "Added!" : "Exists.");
        DataStore.saveAll();
        showFlights();
    }

    private void deleteFlight() {
        String num = JOptionPane.showInputDialog(this, "Flight Number:");
        if (num == null) return;
        JOptionPane.showMessageDialog(this, admin.deleteFlight(DataStore.getFlights(), num) ? "Deleted!" : "Not found.");
        DataStore.saveAll();
        showFlights();
    }

    private void manageSeat() {
        try {
            String fNum = JOptionPane.showInputDialog(this, "Flight Number:");
            String sName = JOptionPane.showInputDialog(this, "Seat Class:");
            double price = Double.parseDouble(JOptionPane.showInputDialog(this, "Price:"));
            int total = Integer.parseInt(JOptionPane.showInputDialog(this, "Total Seats:"));

            boolean ok = admin.addSeatToFlight(DataStore.getFlights(), fNum, new Seat(sName, price, total));
            if (!ok) ok = admin.updateSeat(DataStore.getFlights(), fNum, sName, price, total);
            JOptionPane.showMessageDialog(this, ok ? "Saved!" : "Failed.");
            DataStore.saveAll();
            showFlights();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input."); }
    }
}