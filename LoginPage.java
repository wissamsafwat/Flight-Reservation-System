import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {
    private JTextField userField = new JTextField();
    private JPasswordField passField = new JPasswordField();

    public LoginPage() {
        setTitle("Login");
        setSize(320, 180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 8, 8));

        add(new JLabel(" Username:"));
        add(userField);
        add(new JLabel(" Password:"));
        add(passField);

        JButton loginBtn = new JButton("Login");
        JButton regBtn = new JButton("Register");
        loginBtn.addActionListener(e -> login());
        regBtn.addActionListener(e -> register());

        add(loginBtn);
        add(regBtn);
    }

    private void login() {
        Person u = DataStore.login(userField.getText().trim(), new String(passField.getPassword()));
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Wrong username or password.");
            return;
        }
        if (u instanceof Admin) new AdminPage((Admin) u).setVisible(true);
        else if (u instanceof Employee) new EmployeePage((Employee) u).setVisible(true);
        else if (u instanceof Passenger) new PassengerPage((Passenger) u).setVisible(true);
        dispose();
    }

    private void register() {
        try {
            int id = DataStore.getUsers().size() + 1;
            String user = JOptionPane.showInputDialog(this, "Username:");
            if (user == null || user.trim().isEmpty()) return;
            String name = JOptionPane.showInputDialog(this, "Full Name:");
            String pass = JOptionPane.showInputDialog(this, "Password:");
            String phone = JOptionPane.showInputDialog(this, "Phone:");
            String passport = JOptionPane.showInputDialog(this, "Passport Number:");

            DataStore.getUsers().add(new Passenger(id, user, name, pass, phone, passport));
            DataStore.saveAll();
            JOptionPane.showMessageDialog(this, "Registered! Your ID is " + id);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input.");
        }
    }
}