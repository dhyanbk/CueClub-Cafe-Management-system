package ui;

import javax.swing.*;

public class MainMenu extends JFrame {
    public MainMenu() {
        setTitle("Gaming Cafe Management System");
        setSize(500, 400);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton customerButton = new JButton("Manage Customers");
        customerButton.setBounds(150, 50, 200, 40);
        add(customerButton);

        JButton bookingButton = new JButton("Manage Bookings");
        bookingButton.setBounds(150, 100, 200, 40);
        add(bookingButton);

        JButton foodButton = new JButton("Manage Food & Beverages");
        foodButton.setBounds(150, 150, 200, 40);
        add(foodButton);

        JButton employeeButton = new JButton("Manage Employees");
        employeeButton.setBounds(150, 200, 200, 40);
        add(employeeButton);

        JButton paymentButton = new JButton("Manage Payments");
        paymentButton.setBounds(150, 250, 200, 40);
        add(paymentButton);

        customerButton.addActionListener(e -> new CustomerForm().setVisible(true));
        bookingButton.addActionListener(e -> new BookingForm().setVisible(true));
        foodButton.addActionListener(e -> new FoodOrderForm().setVisible(true));
        employeeButton.addActionListener(e -> new EmployeeForm().setVisible(true));
        paymentButton.addActionListener(e -> new PaymentForm().setVisible(true));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}
