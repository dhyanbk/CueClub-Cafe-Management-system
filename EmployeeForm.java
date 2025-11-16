package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EmployeeForm extends JFrame {
    private JTextField nameField;
    private JTextField roleField;
    private JTextField salaryField;
    private JTextField contactField;
    private JButton saveButton;

    public EmployeeForm() {
        setTitle("Manage Employees");
        setSize(400, 300);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(20, 30, 100, 30);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(150, 30, 200, 30);
        add(nameField);

        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setBounds(20, 80, 100, 30);
        add(roleLabel);

        roleField = new JTextField();
        roleField.setBounds(150, 80, 200, 30);
        add(roleField);

        JLabel salaryLabel = new JLabel("Salary:");
        salaryLabel.setBounds(20, 130, 100, 30);
        add(salaryLabel);

        salaryField = new JTextField();
        salaryField.setBounds(150, 130, 200, 30);
        add(salaryField);

        JLabel contactLabel = new JLabel("Contact:");
        contactLabel.setBounds(20, 180, 100, 30);
        add(contactLabel);

        contactField = new JTextField();
        contactField.setBounds(150, 180, 200, 30);
        add(contactField);

        saveButton = new JButton("Save Employee");
        saveButton.setBounds(150, 230, 120, 30);
        add(saveButton);

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveEmployee();
            }
        });
    }

    private void saveEmployee() {
        String name = nameField.getText();
        String role = roleField.getText();
        double salary = Double.parseDouble(salaryField.getText());
        String contact = contactField.getText();

        try (Connection conn = DBConnection.getConnection()) {
            String query = "INSERT INTO Employees (name, role, salary, contact_number) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, name);
            stmt.setString(2, role);
            stmt.setDouble(3, salary);
            stmt.setString(4, contact);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Employee saved successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving employee!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmployeeForm().setVisible(true));
    }
}
