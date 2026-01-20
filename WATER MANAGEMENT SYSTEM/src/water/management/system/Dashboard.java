/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package water.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import net.miginfocom.swing.MigLayout;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;


public class Dashboard extends javax.swing.JFrame {

     private String username;
    private String role;
    private int userID;
    private int customerID;
    private int staffID;
    private int adminID;
    
    // Components
    private JPanel mainPanel;
    private JPanel headerPanel;
    private JPanel contentPanel;
    private JPanel sidebarPanel;
    private CardLayout cardLayout;
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(74, 31, 61);
    private final Color SECONDARY_COLOR = new Color(186, 79, 84);
    private final Color BG_COLOR = new Color(245, 245, 245);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color SUCCESS_COLOR = new Color(76, 175, 80);
    private final Color WARNING_COLOR = new Color(255, 152, 0);
    private final Color ERROR_COLOR = new Color(244, 67, 54);
    
    public Dashboard(int userID, String username, String role) {
       this.userID = userID;
        this.username = username;
        this.role = role;
        
        // Get role-specific ID
        getRoleSpecificID();
        
        initComponents();
        loadDashboard();
    }
    private void getRoleSpecificID() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            if (role.equalsIgnoreCase("customer")) {
                PreparedStatement pstmt = conn.prepareStatement("SELECT customerID FROM customers WHERE userID = ?");
                pstmt.setInt(1, userID);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) customerID = rs.getInt("customerID");
            } else if (role.equalsIgnoreCase("staff")) {
                PreparedStatement pstmt = conn.prepareStatement("SELECT staffID FROM staff WHERE userID = ?");
                pstmt.setInt(1, userID);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) staffID = rs.getInt("staffID");
            } else if (role.equalsIgnoreCase("admin")) {
                PreparedStatement pstmt = conn.prepareStatement("SELECT adminID FROM admins WHERE userID = ?");
                pstmt.setInt(1, userID);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) adminID = rs.getInt("adminID");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void initComponents() {
        setTitle("Water Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);
        
        createHeader();
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_COLOR);
        
        createSidebar();
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(sidebarPanel, BorderLayout.EAST);
        
        add(mainPanel);
    }
    
    private void createHeader() {
         headerPanel = new JPanel(new MigLayout("fill, insets 10", "[grow][]", "[]"));
        headerPanel.setBackground(PRIMARY_COLOR);
        
        JLabel titleLabel = new JLabel("Water Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel userLabel = new JLabel("Welcome, " + username + " (" + role + ")");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        
        JButton logoutBtn = createStyledButton("Logout", SECONDARY_COLOR);
        logoutBtn.addActionListener(e -> logout());
        
        headerPanel.add(titleLabel, "split 2");
        headerPanel.add(userLabel, "gapleft 20");
        headerPanel.add(logoutBtn, "east");
    }
    
    private void createSidebar() {
        sidebarPanel = new JPanel(new MigLayout("fill, insets 10", "[200!]", "[]10[]10[]10[]"));
        sidebarPanel.setBackground(PRIMARY_COLOR);
        
        JLabel quickActionsLabel = new JLabel("Quick Actions");
        quickActionsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        quickActionsLabel.setForeground(Color.WHITE);
        sidebarPanel.add(quickActionsLabel, "wrap");
        
        if (role.equalsIgnoreCase("customer")) {
            addQuickAction("View Bills", e -> showCustomerBills());
            addQuickAction("Report Issue", e -> showReportIssueForm());
            addQuickAction("View Usage", e -> showUsageHistory());
            addQuickAction("Make Payment", e -> showPaymentForm());
        } else if (role.equalsIgnoreCase("staff")) {
            addQuickAction("View Requests", e -> showServiceRequests());
            addQuickAction("Add Work Order", e -> showAddWorkOrderForm());
            addQuickAction("Update Status", e -> showUpdateStatusForm());
            addQuickAction("Record Reading", e -> showMeterReadingForm());
        } else if (role.equalsIgnoreCase("admin")) {
            addQuickAction("Add Customer", e -> showAddCustomerForm());
            addQuickAction("Generate Bill", e -> showGenerateBillForm());
            addQuickAction("Add Staff", e -> showAddStaffForm());
            addQuickAction("View Reports", e -> showReports());
        }
        
        sidebarPanel.add(Box.createVerticalGlue(), "grow, push, wrap");
        
        JLabel helpLabel = new JLabel("Need Help?");
        helpLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        helpLabel.setForeground(Color.WHITE);
        sidebarPanel.add(helpLabel, "wrap, gapy 20");
        
        JButton helpBtn = createStyledButton("Contact Support", SECONDARY_COLOR);
        sidebarPanel.add(helpBtn, "growx, wrap");
    }
    
    private void addQuickAction(String text, ActionListener action) {
    JButton btn = createStyledButton(text, SECONDARY_COLOR);
    btn.setHorizontalAlignment(SwingConstants.LEFT);
    btn.addActionListener(action);
    sidebarPanel.add(btn, "growx, wrap");
}
    
    private void loadDashboard() {
         if (role.equalsIgnoreCase("customer")) {
            contentPanel.add(createCustomerDashboard(), "customer");
            cardLayout.show(contentPanel, "customer");
        } else if (role.equalsIgnoreCase("staff")) {
            contentPanel.add(createStaffDashboard(), "staff");
            cardLayout.show(contentPanel, "staff");
        } else if (role.equalsIgnoreCase("admin")) {
            contentPanel.add(createAdminDashboard(), "admin");
            cardLayout.show(contentPanel, "admin");
        }
    }
    
    // ==================== CUSTOMER FORMS ====================
    
    private void showReportIssueForm() {
       JDialog dialog = new JDialog(this, "Report Issue", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Report New Issue");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(titleLabel, "span 2, wrap");
        
        panel.add(new JLabel("Issue Type:"));
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Leak", "No Water", "Low Pressure", "Meter Issue", "Billing Issue", "Other"});
        panel.add(typeCombo, "growx, wrap");
        
        panel.add(new JLabel("Priority:"));
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"Low", "Medium", "High", "Urgent"});
        panel.add(priorityCombo, "growx, wrap");
        
        panel.add(new JLabel("Description:"), "top");
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descArea);
        panel.add(scrollPane, "grow, wrap");
        
        JButton submitBtn = createStyledButton("Submit Request", SUCCESS_COLOR);
        submitBtn.addActionListener(e -> {
            String type = (String) typeCombo.getSelectedItem();
            String priority = ((String) priorityCombo.getSelectedItem()).toLowerCase();
            String description = descArea.getText().trim();
            
            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a description!");
                return;
            }
            
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
                String sql = "INSERT INTO service_requests (customerID, request_type, description, priority, status) VALUES (?, ?, ?, ?, 'pending')";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, customerID);
                pstmt.setString(2, type);
                pstmt.setString(3, description);
                pstmt.setString(4, priority);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(dialog, "Service request submitted successfully!");
                dialog.dispose();
                refreshDashboard();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        panel.add(submitBtn, "span 2, align center");
        
        dialog.add(panel);
        dialog.setVisible(true);

    }
    
    private void showUsageHistory() {
    JDialog dialog = new JDialog(this, "Water Usage History", true);
    dialog.setSize(700, 500);
    dialog.setLocationRelativeTo(this);
    
    String[] columns = {"Date", "Previous (m³)", "Current (m³)", "Consumption", "Month"};
    Object[][] data = {};
    
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
        String sql = "SELECT * FROM water_usage WHERE customerID = ? ORDER BY reading_date DESC";
        PreparedStatement pstmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        pstmt.setInt(1, customerID);
        ResultSet rs = pstmt.executeQuery();
        
        rs.last();
        int rowCount = rs.getRow();
        rs.beforeFirst();
        data = new Object[rowCount][5];
        
        int i = 0;
        while (rs.next()) {
            data[i][0] = rs.getDate("reading_date");
            data[i][1] = String.format("%.2f", rs.getDouble("previous_reading"));
            data[i][2] = String.format("%.2f", rs.getDouble("current_reading"));
            data[i][3] = String.format("%.2f m³", rs.getDouble("consumption"));
            data[i][4] = rs.getString("month") + " " + rs.getInt("year");
            i++;
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
    
    JTable table = new JTable(data, columns);
    table.setRowHeight(30);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    
    JScrollPane scrollPane = new JScrollPane(table);
    dialog.add(scrollPane);
    dialog.setVisible(true);
}
    
    private void showPaymentForm() {
        JDialog dialog = new JDialog(this, "Make Payment", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Make Payment");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(titleLabel, "span 2, wrap");
        
        // Get unpaid bills
        JComboBox<String> billCombo = new JComboBox<>();
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            String sql = "SELECT billID, billing_month, amount FROM bills WHERE customerID = ? AND status = 'unpaid'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, customerID);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                billCombo.addItem(rs.getInt("billID") + " - " + rs.getString("billing_month") + " - KES " + rs.getDouble("amount"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        panel.add(new JLabel("Select Bill:"));
        panel.add(billCombo, "growx, wrap");
        
        panel.add(new JLabel("Payment Method:"));
        JComboBox<String> methodCombo = new JComboBox<>(new String[]{"Cash", "Credit Card", "Debit Card", "Mobile Money", "Bank Transfer"});
        panel.add(methodCombo, "growx, wrap");
        
        panel.add(new JLabel("Transaction ID:"));
        JTextField transactionField = new JTextField();
        panel.add(transactionField, "growx, wrap");
        
        JButton payBtn = createStyledButton("Pay Now", SUCCESS_COLOR);
        payBtn.addActionListener(e -> {
            if (billCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(dialog, "No unpaid bills found!");
                return;
            }
            
            String selected = (String) billCombo.getSelectedItem();
            int billID = Integer.parseInt(selected.split(" - ")[0]);
            double amount = Double.parseDouble(selected.split("KES ")[1]);
            String method = (String) methodCombo.getSelectedItem();
            String transID = transactionField.getText().trim();
            
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
                conn.setAutoCommit(false);
                
                // Insert payment
                String sql1 = "INSERT INTO payments (billID, customerID, amount, payment_method, transaction_id) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pstmt1 = conn.prepareStatement(sql1);
                pstmt1.setInt(1, billID);
                pstmt1.setInt(2, customerID);
                pstmt1.setDouble(3, amount);
                pstmt1.setString(4, method);
                pstmt1.setString(5, transID);
                pstmt1.executeUpdate();
                
                // Update bill status
                String sql2 = "UPDATE bills SET status = 'paid', paid_date = NOW() WHERE billID = ?";
                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                pstmt2.setInt(1, billID);
                pstmt2.executeUpdate();
                
                conn.commit();
                
                JOptionPane.showMessageDialog(dialog, "Payment successful! Thank you.");
                dialog.dispose();
                refreshDashboard();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        panel.add(payBtn, "span 2, align center");
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    // ==================== STAFF FORMS ====================
    
    private void showAddWorkOrderForm() {
        JDialog dialog = new JDialog(this, "Add Work Order", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Create Work Order");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(titleLabel, "span 2, wrap");
        
        // Customer selection
        panel.add(new JLabel("Customer:"));
        JComboBox<String> customerCombo = new JComboBox<>();
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            String sql = "SELECT customerID, username FROM customers";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                customerCombo.addItem(rs.getInt("customerID") + " - " + rs.getString("username"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        panel.add(customerCombo, "growx, wrap");
        
        panel.add(new JLabel("Order Type:"));
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Meter Reading", "Leak Repair", "Installation", "Maintenance", "Inspection"});
        panel.add(typeCombo, "growx, wrap");
        
        panel.add(new JLabel("Priority:"));
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"Low", "Medium", "High", "Urgent"});
        panel.add(priorityCombo, "growx, wrap");
        
        panel.add(new JLabel("Scheduled Date:"));
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        panel.add(dateField, "growx, wrap");
        
        panel.add(new JLabel("Description:"), "top");
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descArea);
        panel.add(scrollPane, "grow, wrap");
        
        JButton createBtn = createStyledButton("Create Work Order", SUCCESS_COLOR);
        createBtn.addActionListener(e -> {
            String selected = (String) customerCombo.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a customer!");
                return;
            }
            
            int custID = Integer.parseInt(selected.split(" - ")[0]);
            String type = (String) typeCombo.getSelectedItem();
            String priority = ((String) priorityCombo.getSelectedItem()).toLowerCase();
            String date = dateField.getText().trim();
            String description = descArea.getText().trim();
            
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
                String sql = "INSERT INTO work_orders (staffID, customerID, order_type, description, priority, status, scheduled_date) VALUES (?, ?, ?, ?, ?, 'pending', ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, staffID);
                pstmt.setInt(2, custID);
                pstmt.setString(3, type);
                pstmt.setString(4, description);
                pstmt.setString(5, priority);
                pstmt.setString(6, date);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(dialog, "Work order created successfully!");
                dialog.dispose();
                refreshDashboard();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        panel.add(createBtn, "span 2, align center");
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showMeterReadingForm() {
        JDialog dialog = new JDialog(this, "Record Meter Reading", true);
    dialog.setSize(500, 400);
    dialog.setLocationRelativeTo(this);
    
    JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
    panel.setBackground(Color.WHITE);
    
    JLabel titleLabel = new JLabel("Record Meter Reading");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
    panel.add(titleLabel, "span 2, wrap");
    
    panel.add(new JLabel("Customer:"));
    JComboBox<String> customerCombo = new JComboBox<>();
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
        String sql = "SELECT customerID, username, meter_number FROM customers";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        while (rs.next()) {
            customerCombo.addItem(rs.getInt("customerID") + " - " + rs.getString("username") + " (Meter: " + rs.getString("meter_number") + ")");
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
    panel.add(customerCombo, "growx, wrap");
    
    panel.add(new JLabel("Current Reading (m³):"));
    JTextField readingField = new JTextField();
    panel.add(readingField, "growx, wrap");
    
    panel.add(new JLabel("Reading Date:"));
    JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
    panel.add(dateField, "growx, wrap");
    
    JButton recordBtn = createStyledButton("Record Reading", SUCCESS_COLOR);
    recordBtn.addActionListener(e -> {
        String selected = (String) customerCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(dialog, "Please select a customer!");
            return;
        }
        
        int custID = Integer.parseInt(selected.split(" - ")[0]);
        double currentReading = Double.parseDouble(readingField.getText().trim());
        String date = dateField.getText().trim();
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            // Get previous reading
            String sql1 = "SELECT current_reading FROM water_usage WHERE customerID = ? ORDER BY reading_date DESC LIMIT 1";
            PreparedStatement pstmt1 = conn.prepareStatement(sql1);
            pstmt1.setInt(1, custID);
            ResultSet rs = pstmt1.executeQuery();
            double previousReading = rs.next() ? rs.getDouble("current_reading") : 0;
            double consumption = currentReading - previousReading;
            
            // Insert new reading
            String sql2 = "INSERT INTO water_usage (customerID, reading_date, previous_reading, current_reading, consumption, month, year) VALUES (?, ?, ?, ?, ?, MONTHNAME(?), YEAR(?))";
            PreparedStatement pstmt2 = conn.prepareStatement(sql2);
            pstmt2.setInt(1, custID);
            pstmt2.setString(2, date);
            pstmt2.setDouble(3, previousReading);
            pstmt2.setDouble(4, currentReading);
            pstmt2.setDouble(5, consumption);
            pstmt2.setString(6, date);
            pstmt2.setString(7, date);
            pstmt2.executeUpdate();
            
            JOptionPane.showMessageDialog(dialog, String.format("Meter reading recorded!\nConsumption: %.2f m³ (%,d liters)", consumption, (int)(consumption * 1000)));
            dialog.dispose();
            refreshDashboard();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
        }
    });
    
    panel.add(recordBtn, "span 2, align center");
    
    dialog.add(panel);
    dialog.setVisible(true);
    }
    
    // ==================== ADMIN FORMS ====================
    
    private void showAddCustomerForm() {
        JDialog dialog = new JDialog(this, "Add New Customer", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Add New Customer");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(titleLabel, "span 2, wrap");
        
        panel.add(new JLabel("Username:"));
        JTextField usernameField = new JTextField();
        panel.add(usernameField, "growx, wrap");
        
        panel.add(new JLabel("Email:"));
        JTextField emailField = new JTextField();
        panel.add(emailField, "growx, wrap");
        
        panel.add(new JLabel("Password:"));
        JPasswordField passwordField = new JPasswordField();
        panel.add(passwordField, "growx, wrap");
        
        panel.add(new JLabel("Account Number:"));
        JTextField accountField = new JTextField();
        panel.add(accountField, "growx, wrap");
        
        panel.add(new JLabel("Meter Number:"));
        JTextField meterField = new JTextField();
        panel.add(meterField, "growx, wrap");
        
        panel.add(new JLabel("Address:"));
        JTextField addressField = new JTextField();
        panel.add(addressField, "growx, wrap");
        
        panel.add(new JLabel("Phone:"));
        JTextField phoneField = new JTextField();
        panel.add(phoneField, "growx, wrap");
        
        JButton addBtn = createStyledButton("Add Customer", SUCCESS_COLOR);
        addBtn.addActionListener(e -> {
            String uname = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String account = accountField.getText().trim();
            String meter = meterField.getText().trim();
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();
            
            if (uname.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all required fields!");
                return;
            }
            
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
                conn.setAutoCommit(false);
                
                // Hash password (you need the hashPassword method from Signup)
                String hashedPassword = hashPassword(password);
                
                // Insert into users table
                String sql1 = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, 'customer')";
                PreparedStatement pstmt1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
                pstmt1.setString(1, uname);
                pstmt1.setString(2, email);
                pstmt1.setString(3, hashedPassword);
                pstmt1.executeUpdate();
                
                ResultSet rs = pstmt1.getGeneratedKeys();
                int newUserID = 0;
                if (rs.next()) newUserID = rs.getInt(1);
                
                // Insert into customers table
                String sql2 = "INSERT INTO customers (userID, username, account_number, address, phone, meter_number) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                pstmt2.setInt(1, newUserID);
                pstmt2.setString(2, uname);
                pstmt2.setString(3, account);
                pstmt2.setString(4, address);
                pstmt2.setString(5, phone);
                pstmt2.setString(6, meter);
                pstmt2.executeUpdate();
                
                conn.commit();
                
                JOptionPane.showMessageDialog(dialog, "Customer added successfully!");
                dialog.dispose();
                refreshDashboard();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        panel.add(addBtn, "span 2, align center");
        
        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }
    
    private void showGenerateBillForm() {
        JDialog dialog = new JDialog(this, "Generate Bill", true);
    dialog.setSize(500, 450);
    dialog.setLocationRelativeTo(this);
    
    JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
    panel.setBackground(Color.WHITE);
    
    JLabel titleLabel = new JLabel("Generate Bill");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
    panel.add(titleLabel, "span 2, wrap");
    
    panel.add(new JLabel("Customer:"));
    JComboBox<String> customerCombo = new JComboBox<>();
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
        String sql = "SELECT customerID, username FROM customers";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        while (rs.next()) {
            customerCombo.addItem(rs.getInt("customerID") + " - " + rs.getString("username"));
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
    panel.add(customerCombo, "growx, wrap");
    
    panel.add(new JLabel("Billing Month:"));
    JTextField monthField = new JTextField(new SimpleDateFormat("MMMM yyyy").format(new Date()));
    panel.add(monthField, "growx, wrap");
    
    panel.add(new JLabel("Water Usage (m³):"));
    JTextField usageField = new JTextField();
    usageField.setEditable(false);  // Make it read-only since it's auto-populated
    usageField.setBackground(new Color(240, 240, 240));
    panel.add(usageField, "growx, wrap");
    
    // Add a label to show usage source info
    JLabel usageInfoLabel = new JLabel("(Auto-fetched from latest meter reading)");
    usageInfoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
    usageInfoLabel.setForeground(Color.GRAY);
    panel.add(new JLabel(""), "");
    panel.add(usageInfoLabel, "wrap");
    
    panel.add(new JLabel("Rate per m³ (KES):"));
    JTextField rateField = new JTextField("50");
    rateField.setEditable(false);
    panel.add(rateField, "growx, wrap");
    
    panel.add(new JLabel("Due Date:"));
    JTextField dueDateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)));
    panel.add(dueDateField, "growx, wrap");
    
    // Add calculated amount display
    panel.add(new JLabel("Total Amount (KES):"));
    JTextField amountField = new JTextField();
    amountField.setEditable(false);
    amountField.setBackground(new Color(240, 240, 240));
    amountField.setFont(new Font("Segoe UI", Font.BOLD, 14));
    panel.add(amountField, "growx, wrap");
    
    // Add action listener to customer combo to fetch usage automatically
    customerCombo.addActionListener(e -> {
        String selected = (String) customerCombo.getSelectedItem();
        if (selected == null) return;
        
        int custID = Integer.parseInt(selected.split(" - ")[0]);
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            // Get the latest consumption from water_usage table
            String sql = "SELECT consumption, reading_date, month, year FROM water_usage " +
                        "WHERE customerID = ? ORDER BY reading_date DESC LIMIT 1";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, custID);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                double consumption = rs.getDouble("consumption");
                String readingMonth = rs.getString("month");
                int readingYear = rs.getInt("year");
                
                // Set the usage value
                usageField.setText(String.format("%.2f", consumption));
                
                // Update billing month to match the reading
                monthField.setText(readingMonth + " " + readingYear);
                
                // Calculate and display amount
                double rate = Double.parseDouble(rateField.getText().trim());
                double amount = consumption * rate;
                amountField.setText(String.format("%.2f", amount));
                
                // Update info label
                usageInfoLabel.setText(String.format("(From reading on %s)", rs.getDate("reading_date")));
                usageInfoLabel.setForeground(new Color(0, 150, 0));
            } else {
                usageField.setText("0.00");
                amountField.setText("0.00");
                usageInfoLabel.setText("(No water usage data found for this customer)");
                usageInfoLabel.setForeground(Color.RED);
                JOptionPane.showMessageDialog(dialog, 
                    "No water usage data found for this customer!\nPlease record a meter reading first.",
                    "No Data",
                    JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(dialog, "Error fetching usage data: " + ex.getMessage());
        }
    });
    
    // Trigger the initial load for the first customer
    if (customerCombo.getItemCount() > 0) {
        customerCombo.setSelectedIndex(0);
    }
    
    JButton generateBtn = createStyledButton("Generate Bill", SUCCESS_COLOR);
    generateBtn.addActionListener(e -> {
        String selected = (String) customerCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(dialog, "Please select a customer!");
            return;
        }
        
        int custID = Integer.parseInt(selected.split(" - ")[0]);
        String month = monthField.getText().trim();
        String usageText = usageField.getText().trim();
        
        if (usageText.isEmpty() || usageText.equals("0.00")) {
            JOptionPane.showMessageDialog(dialog, 
                "No water usage data available!\nPlease record a meter reading first.",
                "Cannot Generate Bill",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double usage = Double.parseDouble(usageText);
        double rate = Double.parseDouble(rateField.getText().trim());
        double amount = usage * rate;
        String dueDate = dueDateField.getText().trim();
        
        // Check if bill already exists for this month
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            String checkSql = "SELECT COUNT(*) as count FROM bills WHERE customerID = ? AND billing_month = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, custID);
            checkStmt.setString(2, month);
            ResultSet checkRs = checkStmt.executeQuery();
            
            if (checkRs.next() && checkRs.getInt("count") > 0) {
                int confirm = JOptionPane.showConfirmDialog(dialog,
                    "A bill already exists for " + month + ".\nDo you want to create another bill?",
                    "Duplicate Bill Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            // Insert the bill
            String sql = "INSERT INTO bills (customerID, billing_month, amount, water_usage, status, due_date) " +
                        "VALUES (?, ?, ?, ?, 'unpaid', ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, custID);
            pstmt.setString(2, month);
            pstmt.setDouble(3, amount);
            pstmt.setDouble(4, usage);
            pstmt.setString(5, dueDate);
            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(dialog, 
                String.format("Bill generated successfully!\n\nCustomer: %s\nMonth: %s\nUsage: %.2f m³ (%,d liters)\nRate: KES %.2f/m³\nAmount: KES %,.2f\nDue Date: %s",
                    selected.split(" - ")[1],
                    month,
                    usage,
                    (int)(usage * 1000),
                    rate,
                    amount,
                    dueDate),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            refreshDashboard();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    });
    
    panel.add(generateBtn, "span 2, align center");
    
    dialog.add(panel);
    dialog.setVisible(true);
    }
    
    private void showAddStaffForm() {
        JDialog dialog = new JDialog(this, "Add New Staff", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Add New Staff Member");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(titleLabel, "span 2, wrap");
        
        panel.add(new JLabel("Username:"));
        JTextField usernameField = new JTextField();
        panel.add(usernameField, "growx, wrap");
        
        panel.add(new JLabel("Email:"));
        JTextField emailField = new JTextField();
        panel.add(emailField, "growx, wrap");
        
        panel.add(new JLabel("Password:"));
        JPasswordField passwordField = new JPasswordField();
        panel.add(passwordField, "growx, wrap");
        
        panel.add(new JLabel("Position:"));
        JComboBox<String> positionCombo = new JComboBox<>(new String[]{"Technician", "Field Officer", "Meter Reader", "Supervisor", "Manager"});
        panel.add(positionCombo, "growx, wrap");
        
        panel.add(new JLabel("Phone:"));
        JTextField phoneField = new JTextField();
        panel.add(phoneField, "growx, wrap");
        
        panel.add(new JLabel("Hire Date:"));
        JTextField hireDateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        panel.add(hireDateField, "growx, wrap");
        
        JButton addBtn = createStyledButton("Add Staff", SUCCESS_COLOR);
        addBtn.addActionListener(e -> {
            String uname = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String position = (String) positionCombo.getSelectedItem();
            String phone = phoneField.getText().trim();
            String hireDate = hireDateField.getText().trim();
            
            if (uname.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all required fields!");
                return;
            }
            
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
                conn.setAutoCommit(false);
                
                String hashedPassword = hashPassword(password);
                
                // Insert into users table
                String sql1 = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, 'staff')";
                PreparedStatement pstmt1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
                pstmt1.setString(1, uname);
                pstmt1.setString(2, email);
                pstmt1.setString(3, hashedPassword);
                pstmt1.executeUpdate();
                
                ResultSet rs = pstmt1.getGeneratedKeys();
                int newUserID = 0;
                if (rs.next()) newUserID = rs.getInt(1);
                
                // Insert into staff table
                String sql2 = "INSERT INTO staff (userID, username, position, phone, hire_date) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                pstmt2.setInt(1, newUserID);
                pstmt2.setString(2, uname);
                pstmt2.setString(3, position);
                pstmt2.setString(4, phone);
                pstmt2.setString(5, hireDate);
                pstmt2.executeUpdate();
                
                conn.commit();
                
                JOptionPane.showMessageDialog(dialog, "Staff member added successfully!");
                dialog.dispose();
                refreshDashboard();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        panel.add(addBtn, "span 2, align center");
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showUpdateStatusForm() {
        JDialog dialog = new JDialog(this, "Update Work Order Status", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[right][grow]", "[]10[]10[]10[]"));
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Update Status");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(titleLabel, "span 2, wrap");
        
        panel.add(new JLabel("Work Order:"));
        JComboBox<String> orderCombo = new JComboBox<>();
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            String sql = "SELECT orderID, order_type, status FROM work_orders WHERE staffID = ? AND status != 'completed'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, staffID);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orderCombo.addItem(rs.getInt("orderID") + " - " + rs.getString("order_type") + " (" + rs.getString("status") + ")");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        panel.add(orderCombo, "growx, wrap");
        
        panel.add(new JLabel("New Status:"));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"In Progress", "Completed"});
        panel.add(statusCombo, "growx, wrap");
        
        panel.add(new JLabel("Notes:"), "top");
        JTextArea notesArea = new JTextArea(5, 20);
        notesArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(notesArea);
        panel.add(scrollPane, "grow, wrap");
        
        JButton updateBtn = createStyledButton("Update Status", SUCCESS_COLOR);
        updateBtn.addActionListener(e -> {
            String selected = (String) orderCombo.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "No work orders available!");
                return;
            }
            
            int orderID = Integer.parseInt(selected.split(" - ")[0]);
            String status = ((String) statusCombo.getSelectedItem()).toLowerCase().replace(" ", "_");
            String notes = notesArea.getText().trim();
            
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
                String sql = "UPDATE work_orders SET status = ?, notes = ?, completed_date = ? WHERE orderID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, status);
                pstmt.setString(2, notes);
                if (status.equals("completed")) {
                    pstmt.setDate(3, new java.sql.Date(System.currentTimeMillis()));
                } else {
                    pstmt.setNull(3, java.sql.Types.DATE);
                }
                pstmt.setInt(4, orderID);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(dialog, "Work order status updated!");
                dialog.dispose();
                refreshDashboard();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        panel.add(updateBtn, "span 2, align center");
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    // ==================== VIEW METHODS ====================
    
    private void showCustomerBills() {
        JDialog dialog = new JDialog(this, "My Bills", true);
    dialog.setSize(700, 500);
    dialog.setLocationRelativeTo(this);
    
    String[] columns = {"Bill ID", "Month", "Amount", "Usage", "Status", "Due Date"};
    Object[][] data = {};
    
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
        String sql = "SELECT * FROM bills WHERE customerID = ? ORDER BY created_at DESC";
        PreparedStatement pstmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        pstmt.setInt(1, customerID);
        ResultSet rs = pstmt.executeQuery();
        
        rs.last();
        int rowCount = rs.getRow();
        rs.beforeFirst();
        data = new Object[rowCount][6];
        
        int i = 0;
        while (rs.next()) {
            data[i][0] = rs.getInt("billID");
            data[i][1] = rs.getString("billing_month");
            data[i][2] = "KES " + String.format("%.2f", rs.getDouble("amount"));
            data[i][3] = String.format("%.2f m³", rs.getDouble("water_usage"));
            data[i][4] = rs.getString("status");
            data[i][5] = rs.getDate("due_date");
            i++;
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
    
    JTable table = new JTable(data, columns);
    table.setRowHeight(30);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    
    JScrollPane scrollPane = new JScrollPane(table);
    dialog.add(scrollPane);
    dialog.setVisible(true);
    }
    
    private void showServiceRequests() {
        JDialog dialog = new JDialog(this, "Service Requests", true);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        
        String[] columns = {"ID", "Customer", "Type", "Priority", "Status", "Date"};
        Object[][] data = {};
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            String sql = "SELECT sr.*, c.username FROM service_requests sr JOIN customers c ON sr.customerID = c.customerID WHERE sr.status != 'completed' ORDER BY sr.created_at DESC";
            Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = stmt.executeQuery(sql);
            
            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();
            data = new Object[rowCount][6];
            
            int i = 0;
            while (rs.next()) {
                data[i][0] = rs.getInt("requestID");
                data[i][1] = rs.getString("username");
                data[i][2] = rs.getString("request_type");
                data[i][3] = rs.getString("priority");
                data[i][4] = rs.getString("status");
                data[i][5] = rs.getTimestamp("created_at");
                i++;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        JTable table = new JTable(data, columns);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
private Connection getDBConnection() throws SQLException {
    return DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "");
}
    
    private void showReports() {
       JDialog dialog = new JDialog(this, "System Reports", true);
    dialog.setSize(900, 650);
    dialog.setLocationRelativeTo(this);
    
    JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[]20[]10[]10[]10[]10[]20[]"));
    panel.setBackground(Color.WHITE);
    
    JLabel titleLabel = new JLabel("System Reports & Statistics");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
    panel.add(titleLabel, "wrap");
    
    try (Connection conn = getDBConnection()) {
        // Monthly Revenue
        String sql1 = "SELECT COALESCE(SUM(amount), 0) as total FROM payments WHERE MONTH(payment_date) = MONTH(NOW()) AND YEAR(payment_date) = YEAR(NOW())";
        Statement stmt1 = conn.createStatement();
        ResultSet rs1 = stmt1.executeQuery(sql1);
        if (rs1.next()) {
            JLabel revenueLabel = new JLabel("💰 Monthly Revenue: KES " + String.format("%,.2f", rs1.getDouble("total")));
            revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            revenueLabel.setForeground(SUCCESS_COLOR);
            panel.add(revenueLabel, "wrap");
        }
        
        // Total Customers
        String sql2 = "SELECT COUNT(*) as total FROM customers";
        Statement stmt2 = conn.createStatement();
        ResultSet rs2 = stmt2.executeQuery(sql2);
        if (rs2.next()) {
            JLabel customerLabel = new JLabel("👥 Total Customers: " + rs2.getInt("total"));
            customerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(customerLabel, "wrap");
        }
        
        // Total Staff
        String sql7 = "SELECT COUNT(*) as total FROM staff";
        Statement stmt7 = conn.createStatement();
        ResultSet rs7 = stmt7.executeQuery(sql7);
        if (rs7.next()) {
            JLabel staffLabel = new JLabel("👷 Total Staff Members: " + rs7.getInt("total"));
            staffLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(staffLabel, "wrap");
        }
        
        // Unpaid Bills
        String sql3 = "SELECT COUNT(*) as total FROM bills WHERE status = 'unpaid'";
        Statement stmt3 = conn.createStatement();
        ResultSet rs3 = stmt3.executeQuery(sql3);
        if (rs3.next()) {
            JLabel billLabel = new JLabel("📄 Unpaid Bills: " + rs3.getInt("total"));
            billLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            billLabel.setForeground(WARNING_COLOR);
            panel.add(billLabel, "wrap");
        }
        
        // Pending Service Requests
        String sql4 = "SELECT COUNT(*) as total FROM service_requests WHERE status = 'pending'";
        Statement stmt4 = conn.createStatement();
        ResultSet rs4 = stmt4.executeQuery(sql4);
        if (rs4.next()) {
            JLabel requestLabel = new JLabel("🔧 Pending Service Requests: " + rs4.getInt("total"));
            requestLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            requestLabel.setForeground(ERROR_COLOR);
            panel.add(requestLabel, "wrap");
        }
        
        // Active Work Orders
        String sql5 = "SELECT COUNT(*) as total FROM work_orders WHERE status IN ('pending', 'in_progress')";
        Statement stmt5 = conn.createStatement();
        ResultSet rs5 = stmt5.executeQuery(sql5);
        if (rs5.next()) {
            JLabel workLabel = new JLabel("📋 Active Work Orders: " + rs5.getInt("total"));
            workLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(workLabel, "wrap");
        }
        
        // Total Water Usage This Month
        String sql6 = "SELECT COALESCE(SUM(consumption), 0) as total FROM water_usage WHERE MONTH(reading_date) = MONTH(NOW()) AND YEAR(reading_date) = YEAR(NOW())";
        Statement stmt6 = conn.createStatement();
        ResultSet rs6 = stmt6.executeQuery(sql6);
        if (rs6.next()) {
            double totalM3 = rs6.getDouble("total");
            JLabel usageLabel = new JLabel(String.format("💧 Total Water Usage This Month: %.2f m³ (%,d liters)", totalM3, (int)(totalM3 * 1000)));
            usageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            usageLabel.setForeground(SECONDARY_COLOR);
            panel.add(usageLabel, "wrap");
        }
        
        // Add separator
        panel.add(new JSeparator(), "growx, wrap, gapy 15");
        
        // Recent Activity Section
        JLabel activityLabel = new JLabel("Recent Activity");
        activityLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(activityLabel, "wrap, gapy 10");
        
        // Recent Payments
        String sql8 = "SELECT p.payment_date, c.username, p.amount FROM payments p JOIN customers c ON p.customerID = c.customerID ORDER BY p.payment_date DESC LIMIT 5";
        Statement stmt8 = conn.createStatement();
        ResultSet rs8 = stmt8.executeQuery(sql8);
        
        JTextArea activityArea = new JTextArea(10, 50);
        activityArea.setEditable(false);
        activityArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        StringBuilder activity = new StringBuilder("Recent Payments:\n");
        while (rs8.next()) {
            activity.append(String.format("  • %s - %s paid KES %.2f\n", 
                rs8.getDate("payment_date"), 
                rs8.getString("username"), 
                rs8.getDouble("amount")));
        }
        activityArea.setText(activity.toString());
        
        JScrollPane scrollPane = new JScrollPane(activityArea);
        panel.add(scrollPane, "grow, wrap");
        
    } catch (SQLException ex) {
        ex.printStackTrace();
        JLabel errorLabel = new JLabel("Error loading reports: " + ex.getMessage());
        errorLabel.setForeground(ERROR_COLOR);
        panel.add(errorLabel, "wrap");
    }
    
    JButton closeBtn = createStyledButton("Close", PRIMARY_COLOR);
    closeBtn.addActionListener(e -> dialog.dispose());
    panel.add(closeBtn, "align center");
    
    dialog.add(new JScrollPane(panel));
    dialog.setVisible(true);
    }
    
    // ==================== HELPER METHODS ====================
    
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
    
    private void refreshDashboard() {
        contentPanel.removeAll();
        loadDashboard();
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createCustomerDashboard() {
        
         JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[33%][33%][34%]", "[]20[]"));
    panel.setBackground(BG_COLOR);
    
    JLabel titleLabel = new JLabel("Customer Dashboard");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
    panel.add(titleLabel, "span 3, wrap");
    
    // Fetch real data from database
    String currentBill = "KES 0.00";
    String waterUsage = "0 m³";
    String accountStatus = "Active";
    
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
    // Get current unpaid bill
    String sql1 = "SELECT amount FROM bills WHERE customerID = ? AND status = 'unpaid' ORDER BY created_at DESC LIMIT 1";
    PreparedStatement pstmt1 = conn.prepareStatement(sql1);
    pstmt1.setInt(1, customerID);
    ResultSet rs1 = pstmt1.executeQuery();
    if (rs1.next()) {
        currentBill = "KES " + String.format("%.2f", rs1.getDouble("amount"));
    }
    

        
        // Get latest water usage
        String sql2 = "SELECT consumption FROM water_usage WHERE customerID = ? ORDER BY reading_date DESC LIMIT 1";
        PreparedStatement pstmt2 = conn.prepareStatement(sql2);
        pstmt2.setInt(1, customerID);
        ResultSet rs2 = pstmt2.executeQuery();
        if (rs2.next()) {
            waterUsage = String.format("%.2f m³", rs2.getDouble("consumption"));
        }
        
        // Check account status
        String sql3 = "SELECT COUNT(*) as overdue FROM bills WHERE customerID = ? AND status = 'unpaid' AND due_date < NOW()";
        PreparedStatement pstmt3 = conn.prepareStatement(sql3);
        pstmt3.setInt(1, customerID);
        ResultSet rs3 = pstmt3.executeQuery();
        if (rs3.next() && rs3.getInt("overdue") > 0) {
            accountStatus = "Overdue";
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading dashboard data: " + ex.getMessage());
    }
    
    Color statusColor = accountStatus.equals("Active") ? SUCCESS_COLOR : ERROR_COLOR;
    
    panel.add(createMetricCard("Current Bill", currentBill, ERROR_COLOR), "grow, height 120!");
    panel.add(createMetricCard("Water Usage", waterUsage, SECONDARY_COLOR), "grow, height 120!");
    panel.add(createMetricCard("Account Status", accountStatus, statusColor), "grow, height 120!");
    
    JPanel graphPanel = createWaterUsageGraph();
    panel.add(graphPanel, "span 3, grow, height 300!, wrap");
    
    return panel;
    }
    
    private JPanel createWaterUsageGraph() {
        JPanel graphPanel = new JPanel(new BorderLayout());
        graphPanel.setBackground(CARD_COLOR);
        graphPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel("Water Usage This Month (m³)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        graphPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Create custom graph panel
        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Get data from database
                java.util.List<Double> consumptionData = new java.util.ArrayList<>();
                java.util.List<String> dateLabels = new java.util.ArrayList<>();
                
                try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
                    String sql = "SELECT consumption, reading_date FROM water_usage WHERE customerID = ? " +
                                "AND MONTH(reading_date) = MONTH(NOW()) AND YEAR(reading_date) = YEAR(NOW()) " +
                                "ORDER BY reading_date ASC";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setInt(1, customerID);
                    ResultSet rs = pstmt.executeQuery();
                    
                    while (rs.next()) {
                        consumptionData.add(rs.getDouble("consumption"));
                        java.util.Date date = rs.getDate("reading_date");
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd");
                        dateLabels.add(sdf.format(date));
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                
                if (consumptionData.isEmpty()) {
                    // Draw "No data available" message
                    g2d.setColor(Color.GRAY);
                    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    String msg = "No usage data available for this month";
                    FontMetrics fm = g2d.getFontMetrics();
                    int msgWidth = fm.stringWidth(msg);
                    g2d.drawString(msg, (getWidth() - msgWidth) / 2, getHeight() / 2);
                    return;
                }
                
                int width = getWidth();
                int height = getHeight();
                int padding = 50;
                int graphWidth = width - 2 * padding;
                int graphHeight = height - 2 * padding;
                
                // Find max value for scaling
                double maxConsumption = consumptionData.stream().max(Double::compare).orElse(10.0);
                maxConsumption = Math.ceil(maxConsumption / 5) * 5; // Round up to nearest 5
                
                // Draw axes
                g2d.setColor(Color.GRAY);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(padding, padding, padding, height - padding); // Y-axis
                g2d.drawLine(padding, height - padding, width - padding, height - padding); // X-axis
                
                // Draw Y-axis labels and grid lines
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{3}, 0));
                for (int i = 0; i <= 5; i++) {
                    int y = height - padding - (int) (i * graphHeight / 5.0);
                    double value = i * maxConsumption / 5.0;
                    
                    // Grid line
                    g2d.setColor(new Color(230, 230, 230));
                    g2d.drawLine(padding, y, width - padding, y);
                    
                    // Label
                    g2d.setColor(Color.GRAY);
                    String label = String.format("%.1f", value);
                    g2d.drawString(label, padding - 35, y + 5);
                }
                
                // Draw bars
                int barWidth = graphWidth / (consumptionData.size() * 2);
                int gap = barWidth / 2;
                
                for (int i = 0; i < consumptionData.size(); i++) {
                    double consumption = consumptionData.get(i);
                    int barHeight = (int) ((consumption / maxConsumption) * graphHeight);
                    int x = padding + i * (barWidth + gap) + gap;
                    int y = height - padding - barHeight;
                    
                    // Draw bar with gradient
                    GradientPaint gradient = new GradientPaint(
                        x, y, SECONDARY_COLOR.brighter(),
                        x, height - padding, SECONDARY_COLOR
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(x, y, barWidth, barHeight);
                    
                    // Draw bar border
                    g2d.setColor(SECONDARY_COLOR.darker());
                    g2d.setStroke(new BasicStroke(1));
                    g2d.drawRect(x, y, barWidth, barHeight);
                    
                    // Draw value on top of bar
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    String valueText = String.format("%.1f", consumption);
                    FontMetrics fm = g2d.getFontMetrics();
                    int textWidth = fm.stringWidth(valueText);
                    g2d.drawString(valueText, x + (barWidth - textWidth) / 2, y - 5);
                    
                    // Draw date label
                    g2d.setColor(Color.GRAY);
                    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                    String dateLabel = dateLabels.get(i);
                    int labelWidth = g2d.getFontMetrics().stringWidth(dateLabel);
                    
                    // Rotate label for better fit
                    g2d.rotate(-Math.PI / 4, x + barWidth / 2, height - padding + 15);
                    g2d.drawString(dateLabel, x + barWidth / 2, height - padding + 15);
                    g2d.rotate(Math.PI / 4, x + barWidth / 2, height - padding + 15);
                }
                
                // Draw axis labels
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                
                // Y-axis label
                g2d.rotate(-Math.PI / 2, 15, height / 2);
                g2d.drawString("Consumption (m³)", 15, height / 2);
                g2d.rotate(Math.PI / 2, 15, height / 2);
                
                // X-axis label
                String xLabel = "Reading Date";
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(xLabel);
                g2d.drawString(xLabel, (width - labelWidth) / 2, height - 10);
            }
        };
        
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setPreferredSize(new Dimension(800, 250));
        
        graphPanel.add(chartPanel, BorderLayout.CENTER);
        
        return graphPanel;
    }
    
    private JPanel createStaffDashboard() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[33%][33%][34%]", "[]20[]"));
        panel.setBackground(BG_COLOR);
        
        JLabel titleLabel = new JLabel("Staff Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panel.add(titleLabel, "span 3, wrap");
        
        // Fetch real data from database
        String pendingRequests = "0";
        String todayVisits = "0";
        String completed = "0";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
            // Get pending service requests
            String sql1 = "SELECT COUNT(*) as count FROM service_requests WHERE status = 'pending'";
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery(sql1);
            if (rs1.next()) {
                pendingRequests = String.valueOf(rs1.getInt("count"));
            }
            
            // Get today's work orders for this staff
            String sql2 = "SELECT COUNT(*) as count FROM work_orders WHERE staffID = ? AND DATE(scheduled_date) = CURDATE()";
            PreparedStatement pstmt2 = conn.prepareStatement(sql2);
            pstmt2.setInt(1, staffID);
            ResultSet rs2 = pstmt2.executeQuery();
            if (rs2.next()) {
                todayVisits = String.valueOf(rs2.getInt("count"));
            }
            
            // Get completed work orders this month
            String sql3 = "SELECT COUNT(*) as count FROM work_orders WHERE staffID = ? AND status = 'completed' AND MONTH(completed_date) = MONTH(NOW())";
            PreparedStatement pstmt3 = conn.prepareStatement(sql3);
            pstmt3.setInt(1, staffID);
            ResultSet rs3 = pstmt3.executeQuery();
            if (rs3.next()) {
                completed = String.valueOf(rs3.getInt("count"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading dashboard data: " + ex.getMessage());
        }
        
        panel.add(createMetricCard("Pending Requests", pendingRequests, WARNING_COLOR), "grow, height 120!");
        panel.add(createMetricCard("Today's Visits", todayVisits, SECONDARY_COLOR), "grow, height 120!");
        panel.add(createMetricCard("Completed", completed, SUCCESS_COLOR), "grow, height 120!");
        
        return panel;
    }
    
    private JPanel createAdminDashboard() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[25%][25%][25%][25%]", "[]20[]"));
    panel.setBackground(BG_COLOR);
    
    JLabel titleLabel = new JLabel("Admin Dashboard");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
    panel.add(titleLabel, "span 4, wrap");
    
    // Fetch real data from database
    String totalRevenue = "KES 0.00";
    String activeCustomers = "0";
    String pendingPayments = "0";
    String staffMembers = "0";
    
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/waterdb", "root", "")) {
        // Get total revenue this month
        String sql1 = "SELECT SUM(amount) as total FROM payments WHERE MONTH(payment_date) = MONTH(NOW()) AND YEAR(payment_date) = YEAR(NOW())";
        Statement stmt1 = conn.createStatement();
        ResultSet rs1 = stmt1.executeQuery(sql1);
        if (rs1.next() && rs1.getDouble("total") > 0) {
            totalRevenue = "KES " + String.format("%,.2f", rs1.getDouble("total"));
        }
        
        // Get active customers count
        String sql2 = "SELECT COUNT(*) as count FROM customers";
        Statement stmt2 = conn.createStatement();
        ResultSet rs2 = stmt2.executeQuery(sql2);
        if (rs2.next()) {
            activeCustomers = String.valueOf(rs2.getInt("count"));
        }
        
        // Get unpaid bills count
        String sql3 = "SELECT COUNT(*) as count FROM bills WHERE status = 'unpaid'";
        Statement stmt3 = conn.createStatement();
        ResultSet rs3 = stmt3.executeQuery(sql3);
        if (rs3.next()) {
            pendingPayments = String.valueOf(rs3.getInt("count"));
        }
        
        // Get staff count
        String sql4 = "SELECT COUNT(*) as count FROM staff";
        Statement stmt4 = conn.createStatement();
        ResultSet rs4 = stmt4.executeQuery(sql4);
        if (rs4.next()) {
            staffMembers = String.valueOf(rs4.getInt("count"));
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading dashboard data: " + ex.getMessage());
    }
    
    panel.add(createMetricCard("Total Revenue", totalRevenue, SUCCESS_COLOR), "grow, height 120!");
    panel.add(createMetricCard("Active Customers", activeCustomers, SECONDARY_COLOR), "grow, height 120!");
    panel.add(createMetricCard("Pending Payments", pendingPayments, WARNING_COLOR), "grow, height 120!");
    panel.add(createMetricCard("Staff Members", staffMembers, PRIMARY_COLOR), "grow, height 120!");
    
    return panel;
    }
    
    private JPanel createMetricCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new MigLayout("fill, insets 15", "[]", "[]10[]"));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accentColor);
        
        card.add(titleLabel, "wrap");
        card.add(valueLabel);
        
        return card;
    }
    
    
    private JButton createStyledButton(String text, Color bgColor) {
      JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new login().setVisible(true);
        }
    }
    
   /* @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents
*/
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            // Test with different roles - uncomment to test
            new Dashboard(1, "John Doe", "customer").setVisible(true);
            // new Dashboard(2, "Jane Smith", "staff").setVisible(true);
            // new Dashboard(3, "Admin User", "admin").setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
