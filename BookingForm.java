package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.SimpleDateFormat;

public class BookingForm extends JFrame {
    private JTextField customerNameField;
    private JTextField phoneField;
    private JComboBox<String> gameComboBox;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextField rentalCostField;
    private JButton calculateButton;
    private JButton saveButton;

    public BookingForm() {
        setTitle("Player Booking");
        setSize(400, 400);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel customerNameLabel = new JLabel("Customer Name:");
        customerNameLabel.setBounds(20, 30, 120, 30);
        add(customerNameLabel);

        customerNameField = new JTextField();
        customerNameField.setBounds(150, 30, 200, 30);
        add(customerNameField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(20, 70, 120, 30);
        add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setBounds(150, 70, 200, 30);
        add(phoneField);

        JLabel gameLabel = new JLabel("Select Game:");
        gameLabel.setBounds(20, 110, 120, 30);
        add(gameLabel);

        gameComboBox = new JComboBox<>();
        gameComboBox.setBounds(150, 110, 200, 30);
        add(gameComboBox);
        loadGames();

        JLabel startTimeLabel = new JLabel("Start Time:");
        startTimeLabel.setBounds(20, 150, 120, 30);
        add(startTimeLabel);

        startTimeField = new JTextField("yyyy-MM-dd HH:mm:ss");
        startTimeField.setBounds(150, 150, 200, 30);
        add(startTimeField);

        JLabel endTimeLabel = new JLabel("End Time:");
        endTimeLabel.setBounds(20, 190, 120, 30);
        add(endTimeLabel);

        endTimeField = new JTextField("yyyy-MM-dd HH:mm:ss");
        endTimeField.setBounds(150, 190, 200, 30);
        add(endTimeField);

        JLabel rentalCostLabel = new JLabel("Rental Cost:");
        rentalCostLabel.setBounds(20, 230, 120, 30);
        add(rentalCostLabel);

        rentalCostField = new JTextField();
        rentalCostField.setBounds(150, 230, 200, 30);
        rentalCostField.setEditable(false);
        add(rentalCostField);

        calculateButton = new JButton("Calculate Cost");
        calculateButton.setBounds(50, 280, 120, 30);
        add(calculateButton);

        saveButton = new JButton("Save Booking");
        saveButton.setBounds(200, 280, 120, 30);
        add(saveButton);

        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateRentalCost();
            }
        });

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveBooking();
            }
        });
    }

    private void loadGames() {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT game_name FROM Games";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                gameComboBox.addItem(rs.getString("game_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void calculateRentalCost() {
        try (Connection conn = DBConnection.getConnection()) {
            String selectedGame = (String) gameComboBox.getSelectedItem();
            String query = "SELECT rental_cost_per_hour FROM Games WHERE game_name = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, selectedGame);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                double rentalCostPerHour = rs.getDouble("rental_cost_per_hour");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                long startTime = sdf.parse(startTimeField.getText()).getTime();
                long endTime = sdf.parse(endTimeField.getText()).getTime();

                double hours = (endTime - startTime) / (1000.0 * 60.0 * 60.0);
                double totalCost = hours * rentalCostPerHour;

                rentalCostField.setText(String.format("%.2f", totalCost));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error calculating cost. Check time format!");
        }
    }

    private void saveBooking() {
        try (Connection conn = DBConnection.getConnection()) {
            String customerName = customerNameField.getText();
            String phone = phoneField.getText();
            String selectedGame = (String) gameComboBox.getSelectedItem();
            String startTime = startTimeField.getText();
            String endTime = endTimeField.getText();
            double totalAmount = Double.parseDouble(rentalCostField.getText());

            // Insert customer
            String customerQuery = "INSERT INTO Customers (name, phone_number) VALUES (?, ?)";
            PreparedStatement customerStmt = conn.prepareStatement(customerQuery, Statement.RETURN_GENERATED_KEYS);
            customerStmt.setString(1, customerName);
            customerStmt.setString(2, phone);
            customerStmt.executeUpdate();

            ResultSet rs = customerStmt.getGeneratedKeys();
            int customerId = 0;
            if (rs.next()) {
                customerId = rs.getInt(1);
            }

            // Insert booking
            String gameQuery = "SELECT game_id FROM Games WHERE game_name = ?";
            PreparedStatement gameStmt = conn.prepareStatement(gameQuery);
            gameStmt.setString(1, selectedGame);
            rs = gameStmt.executeQuery();
            int gameId = 0;
            if (rs.next()) {
                gameId = rs.getInt("game_id");
            }

            String bookingQuery = "INSERT INTO Bookings (customer_id, game_id, start_time, end_time, total_amount) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement bookingStmt = conn.prepareStatement(bookingQuery);
            bookingStmt.setInt(1, customerId);
            bookingStmt.setInt(2, gameId);
            bookingStmt.setString(3, startTime);
            bookingStmt.setString(4, endTime);
            bookingStmt.setDouble(5, totalAmount);
            bookingStmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Booking saved successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving booking!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookingForm().setVisible(true));
    }
}
