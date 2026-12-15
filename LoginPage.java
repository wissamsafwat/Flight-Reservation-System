import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {
    private JTextField idTextField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();

    public LoginPage() {
        setTitle("Login");
        setSize(320, 180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 8, 8));

        add(new JLabel(" ID:"));
        add(idTextField);
        add(new JLabel(" Password:"));
        add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> register());

        add(loginButton);
        add(registerButton);
    }

    private void login() {
        try {
            int userId = Integer.parseInt(idTextField.getText().trim());
            Person user = DataStore.login(userId, new String(passwordField.getPassword()));
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Wrong ID or password.");
                return;
            }
            if (user instanceof Admin) new AdminPage((Admin) user).setVisible(true);
            else if (user instanceof Employee) new EmployeePage((Employee) user).setVisible(true);
            else if (user instanceof Passenger) new PassengerPage((Passenger) user).setVisible(true);
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID.");
        }
    }

    private void register() {
        try {
            int newId = DataStore.nextId();
            String name = JOptionPane.showInputDialog(this, "Full Name:");
            if (name == null || name.trim().isEmpty()) return;
            String password = JOptionPane.showInputDialog(this, "Password:");
            if (password == null || password.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.");
                return;
            }
            String phone = JOptionPane.showInputDialog(this, "Phone:");
            if (phone == null) return;

            DataStore.getUsers().add(new Passenger(newId, name.trim(), password.trim(), phone.trim()));
            DataStore.saveAll();
            JOptionPane.showMessageDialog(this, "Registered! Your ID is " + newId);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input.");
        }
    }
}