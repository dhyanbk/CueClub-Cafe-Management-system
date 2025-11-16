package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class PaymentForm extends JFrame {
    private JTextField paymentIdField;
    private JTextField customerIdField;
    private JTextField amountPaidField;
    private JTextField paymentDateField;
    private JComboBox<String> paymentMethodBox;
    private JTable paymentTable;
    private DefaultTableModel tableModel;
    private JButton addPaymentButton;
    private JButton deletePaymentButton;

    public PaymentForm() {
        setTitle("Payment Management");
        setSize(800, 600);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel paymentIdLabel = new JLabel("Payment ID:");
        paymentIdLabel.setBounds(20, 20, 100, 30);
        add(paymentIdLabel);

        paymentIdField = new JTextField();
        paymentIdField.setBounds(140, 20, 150, 30);
        add(paymentIdField);

        JLabel customerIdLabel = new JLabel("Customer ID:");
        customerIdLabel.setBounds(20, 60, 100, 30);
        add(customerIdLabel);

        customerIdField = new JTextField();
        customerIdField.setBounds(140, 60, 150, 30);
        add(customerIdField);

        JLabel amountPaidLabel = new JLabel("Amount Paid:");
        amountPaidLabel.setBounds(20, 100, 100, 30);
        add(amountPaidLabel);

        amountPaidField = new JTextField();
        amountPaidField.setBounds(140, 100, 150, 30);
        add(amountPaidField);

        JLabel paymentDateLabel = new JLabel("Payment Date (YYYY-MM-DD):");
        paymentDateLabel.setBounds(20, 140, 200, 30);
        add(paymentDateLabel);

        paymentDateField = new JTextField();
        paymentDateField.setBounds(220, 140, 150, 30);
        add(paymentDateField);

        JLabel paymentMethodLabel = new JLabel("Payment Method:");
        paymentMethodLabel.setBounds(20, 180, 120, 30);
        add(paymentMethodLabel);

        paymentMethodBox = new JComboBox<>(new String[]{"Cash", "Card"});
        paymentMethodBox.setBounds(140, 180, 150, 30);
        add(paymentMethodBox);

        addPaymentButton = new JButton("Add Payment");
        addPaymentButton.setBounds(20, 230, 150, 30);
        add(addPaymentButton);

        tableModel = new DefaultTableModel(new String[]{"Payment ID", "Customer ID", "Amount Paid", "Date", "Method"}, 0);
        paymentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(paymentTable);
        scrollPane.setBounds(400, 20, 360, 400);
        add(scrollPane);

        deletePaymentButton = new JButton("Delete Payment");
        deletePaymentButton.setBounds(400, 440, 150, 30);
        add(deletePaymentButton);

        loadPayments();

        addPaymentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addPayment();
            }
        });

        deletePaymentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deletePayment();
            }
        });
    }

    private void loadPayments() {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT * FROM Payments";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            tableModel.setRowCount(0); // Clear table
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("payment_id"),
                        rs.getInt("customer_id"),
                        rs.getDouble("amount_paid"),
                        rs.getDate("payment_date"),
                        rs.getString("payment_method")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addPayment() {
        int paymentId = Integer.parseInt(paymentIdField.getText());
        int customerId = Integer.parseInt(customerIdField.getText());
        double amountPaid = Double.parseDouble(amountPaidField.getText());
        String paymentDate = paymentDateField.getText();
        String paymentMethod = (String) paymentMethodBox.getSelectedItem();

        try (Connection conn = DBConnection.getConnection()) {
            String query = "INSERT INTO Payments (payment_id, customer_id, amount_paid, payment_date, payment_method) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, paymentId);
            stmt.setInt(2, customerId);
            stmt.setDouble(3, amountPaid);
            stmt.setDate(4, Date.valueOf(paymentDate));
            stmt.setString(5, paymentMethod);

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment added successfully!");
            loadPayments();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding payment!");
        }
    }

    private void deletePayment() {
        int selectedRow = paymentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "No payment selected!");
            return;
        }

        int paymentId = (int) tableModel.getValueAt(selectedRow, 0);

        try (Connection conn = DBConnection.getConnection()) {
            String query = "DELETE FROM Payments WHERE payment_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, paymentId);

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment deleted successfully!");
            loadPayments();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting payment!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PaymentForm().setVisible(true));
    }
}
