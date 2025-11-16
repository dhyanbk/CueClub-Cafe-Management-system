package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminLoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, cancelButton, createUserButton;

    public AdminLoginForm() {
        setTitle("Admin Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // UI Components
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        loginButton = new JButton("Login");
        cancelButton = new JButton("Cancel");
        createUserButton = new JButton("Create New User");

        panel.add(loginButton);
        panel.add(cancelButton);
        panel.add(createUserButton);

        add(panel);

        // Button Actions
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        cancelButton.addActionListener(e -> System.exit(0));

        createUserButton.addActionListener(e -> openCreateUserDialog());
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM Employees WHERE role = 'manager' AND name = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                this.dispose(); // Close login window
                new MainMenu().setVisible(true); // Open Main Menu
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void openCreateUserDialog() {
        JDialog createUserDialog = new JDialog(this, "Create New User", true);
        createUserDialog.setSize(300, 200);
        createUserDialog.setLocationRelativeTo(this);
        createUserDialog.setLayout(new GridLayout(4, 2, 10, 10));

        JTextField newUsernameField = new JTextField();
        JPasswordField newPasswordField = new JPasswordField();
        JTextField roleField = new JTextField(); // For role input

        createUserDialog.add(new JLabel("New Username:"));
        createUserDialog.add(newUsernameField);
        createUserDialog.add(new JLabel("New Password:"));
        createUserDialog.add(newPasswordField);
        createUserDialog.add(new JLabel("Role (e.g., manager):"));
        createUserDialog.add(roleField);

        JButton createButton = new JButton("Create User");
        createButton.addActionListener(e -> {
            String newUsername = newUsernameField.getText();
            String newPassword = new String(newPasswordField.getPassword());
            String role = roleField.getText();

            if (newUsername.isEmpty() || newPassword.isEmpty() || role.isEmpty()) {
                JOptionPane.showMessageDialog(createUserDialog, "Please fill in all fields.");
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "INSERT INTO Employees (name, password, role) VALUES (?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, newUsername);
                pstmt.setString(2, newPassword);
                pstmt.setString(3, role);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(createUserDialog, "User created successfully!");
                createUserDialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(createUserDialog, "Error: " + ex.getMessage());
            }
        });

        createUserDialog.add(createButton);
        createUserDialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminLoginForm().setVisible(true));
    }
}
