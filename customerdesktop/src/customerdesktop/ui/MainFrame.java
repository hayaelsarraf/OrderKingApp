package customerdesktop.ui;

import customerdesktop.model.Customer;
import customerdesktop.service.ApiService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final ApiService apiService = new ApiService();

    private JTable table;
    private DefaultTableModel tableModel;

    public MainFrame() {

        setTitle("Customer Management");
        setSize(700, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Phone"},
                0
        );

        table = new JTable(tableModel);

        // Buttons
        JButton refreshBtn = new JButton("Refresh");
        JButton addBtn = new JButton("Add");
        JButton deleteBtn = new JButton("Delete");
        JButton updateBtn = new JButton("Update");

        // Search UI
        JComboBox<String> searchField = new JComboBox<>(
                new String[]{"Name", "Email", "Phone"}
        );

        JTextField searchValue = new JTextField(10);

        JButton searchBtn = new JButton("Search");
        JButton resetBtn = new JButton("Reset");

        // Actions
        refreshBtn.addActionListener(e -> loadCustomers());
        addBtn.addActionListener(e -> addCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        updateBtn.addActionListener(e -> updateCustomer());

        searchBtn.addActionListener(e ->
                searchCustomers(
                        (String) searchField.getSelectedItem(),
                        searchValue.getText()
                )
        );

        resetBtn.addActionListener(e -> loadCustomers());

        // Panel
        JPanel panel = new JPanel();

        panel.add(refreshBtn);
        panel.add(addBtn);
        panel.add(deleteBtn);
        panel.add(updateBtn);

        panel.add(searchField);
        panel.add(searchValue);
        panel.add(searchBtn);
        panel.add(resetBtn);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        loadCustomers();
    }
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{6,15}");
    }

    private boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    // ================= LOAD =================
    private void loadCustomers() {
        try {
            tableModel.setRowCount(0);

            List<Customer> customers = apiService.getCustomers();

            for (Customer c : customers) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        c.getName(),
                        c.getEmail(),
                        c.getPhone()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cannot connect to backend API");
        }
    }

    // ================= SEARCH =================
    private void searchCustomers(String field, String value) {

        try {
            List<Customer> customers = apiService.getCustomers();

            tableModel.setRowCount(0);

            for (Customer c : customers) {

                boolean match = switch (field) {
                    case "Name" -> c.getName().toLowerCase().contains(value.toLowerCase());
                    case "Email" -> c.getEmail().toLowerCase().contains(value.toLowerCase());
                    case "Phone" -> c.getPhone().toLowerCase().contains(value.toLowerCase());
                    default -> false;
                };

                if (match) {
                    tableModel.addRow(new Object[]{
                            c.getId(),
                            c.getName(),
                            c.getEmail(),
                            c.getPhone()
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Search failed");
        }
    }

    // ================= ADD =================
    private void addCustomer() {

        String name = JOptionPane.showInputDialog("Name");
        String email = JOptionPane.showInputDialog("Email");
        String phone = JOptionPane.showInputDialog("Phone");

        if (!isNotEmpty(name) || !isNotEmpty(email) || !isNotEmpty(phone)) {
            JOptionPane.showMessageDialog(this, "All fields are required");
            return;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid email format");
            return;
        }

        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Phone must be 6–15 digits");
            return;
        }

        try {
            apiService.addCustomer(new Customer(name, email, phone));
            loadCustomers();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding customer");
        }
    }

    // ================= DELETE =================
    private void deleteCustomer() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        Long id = Long.valueOf(tableModel.getValueAt(row, 0).toString());

        try {
            apiService.deleteCustomer(id);
            loadCustomers();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting customer");
        }
    }

    // ================= UPDATE =================
    private void updateCustomer() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer first");
            return;
        }

        Long id = Long.valueOf(tableModel.getValueAt(row, 0).toString());

        String[] fields = {"Name", "Email", "Phone"};

        String field = (String) JOptionPane.showInputDialog(
                this,
                "Select field to update:",
                "Update Customer",
                JOptionPane.QUESTION_MESSAGE,
                null,
                fields,
                fields[0]
        );

        if (field == null) return;

        String currentValue = switch (field) {
            case "Name" -> tableModel.getValueAt(row, 1).toString();
            case "Email" -> tableModel.getValueAt(row, 2).toString();
            case "Phone" -> tableModel.getValueAt(row, 3).toString();
            default -> "";
        };

        String newValue = JOptionPane.showInputDialog(
                this,
                "Enter new " + field,
                currentValue
        );

        if (newValue == null || newValue.isBlank()) return;
        
        if (!isNotEmpty(newValue)) {
            JOptionPane.showMessageDialog(this, "Value cannot be empty");
            return;
        }

        if (field.equals("Email") && !isValidEmail(newValue)) {
            JOptionPane.showMessageDialog(this, "Invalid email format");
            return;
        }

        if (field.equals("Phone") && !isValidPhone(newValue)) {
            JOptionPane.showMessageDialog(this, "Phone must be numeric (6–15 digits)");
            return;
        }

        Customer updated = new Customer();

        updated.setName(tableModel.getValueAt(row, 1).toString());
        updated.setEmail(tableModel.getValueAt(row, 2).toString());
        updated.setPhone(tableModel.getValueAt(row, 3).toString());

        switch (field) {
            case "Name" -> updated.setName(newValue);
            case "Email" -> updated.setEmail(newValue);
            case "Phone" -> updated.setPhone(newValue);
        }

        try {
            apiService.updateCustomer(id, updated);
            loadCustomers();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating customer");
        }
    }
}