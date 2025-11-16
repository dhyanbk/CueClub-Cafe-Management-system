package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Date;

public class FoodOrderForm extends JFrame {
    private JComboBox<String> customerComboBox;
    private JComboBox<String> foodItemComboBox;
    private JTextField quantityField;
    private JTextField totalCostField;
    private JButton calculateButton;
    private JButton saveButton;

    public FoodOrderForm() {
        setTitle("Food Orders");
        setSize(400, 300);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel customerLabel = new JLabel("Customer:");
        customerLabel.setBounds(20, 30, 100, 30);
        add(customerLabel);

        customerComboBox = new JComboBox<>();
        customerComboBox.setBounds(150, 30, 200, 30);
        add(customerComboBox);
        loadCustomers();

        JLabel foodItemLabel = new JLabel("Food Item:");
        foodItemLabel.setBounds(20, 80, 100, 30);
        add(foodItemLabel);

        foodItemComboBox = new JComboBox<>();
        foodItemComboBox.setBounds(150, 80, 200, 30);
        add(foodItemComboBox);
        loadFoodItems();

        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setBounds(20, 130, 100, 30);
        add(quantityLabel);

        quantityField = new JTextField();
        quantityField.setBounds(150, 130, 200, 30);
        add(quantityField);

        JLabel totalCostLabel = new JLabel("Total Cost:");
        totalCostLabel.setBounds(20, 180, 100, 30);
        add(totalCostLabel);

        totalCostField = new JTextField();
        totalCostField.setBounds(150, 180, 200, 30);
        totalCostField.setEditable(false);
        add(totalCostField);

        calculateButton = new JButton("Calculate Cost");
        calculateButton.setBounds(50, 230, 120, 30);
        add(calculateButton);

        saveButton = new JButton("Save Order");
        saveButton.setBounds(200, 230, 120, 30);
        add(saveButton);

        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateTotalCost();
            }
        });

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveOrder();
            }
        });
    }

    private void loadCustomers() {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT customer_id, name FROM Customers";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                customerComboBox.addItem(rs.getInt("customer_id") + " - " + rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadFoodItems() {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT item_name FROM Food_and_Beverages";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                foodItemComboBox.addItem(rs.getString("item_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void calculateTotalCost() {
        try (Connection conn = DBConnection.getConnection()) {
            String selectedItem = (String) foodItemComboBox.getSelectedItem();
            String query = "SELECT price FROM Food_and_Beverages WHERE item_name = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, selectedItem);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                double price = rs.getDouble("price");
                int quantity = Integer.parseInt(quantityField.getText());
                totalCostField.setText(String.format("%.2f", price * quantity));
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error calculating cost!");
        }
    }

    private void saveOrder() {
        try (Connection conn = DBConnection.getConnection()) {
            String selectedCustomer = (String) customerComboBox.getSelectedItem();
            int customerId = Integer.parseInt(selectedCustomer.split(" - ")[0]);

            String selectedItem = (String) foodItemComboBox.getSelectedItem();
            String query = "SELECT item_id FROM Food_and_Beverages WHERE item_name = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, selectedItem);
            ResultSet rs = stmt.executeQuery();

            int itemId = 0;
            if (rs.next()) {
                itemId = rs.getInt("item_id");
            }

            int quantity = Integer.parseInt(quantityField.getText());
            double totalCost = Double.parseDouble(totalCostField.getText());

            String insertQuery = "INSERT INTO Orders (customer_id, item_id, quantity, order_date, total_price) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
            insertStmt.setInt(1, customerId);
            insertStmt.setInt(2, itemId);
            insertStmt.setInt(3, quantity);
            insertStmt.setDate(4, new java.sql.Date(new Date().getTime()));
            insertStmt.setDouble(5, totalCost);
            insertStmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Order saved successfully!");
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving order!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FoodOrderForm().setVisible(true));
    }
}
