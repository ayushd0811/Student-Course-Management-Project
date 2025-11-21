//import javax.swing.*;
//import java.awt.event.*;
//import java.sql.*;
//
//public class LoginFrame extends JFrame {
//    public LoginFrame() {
//        setTitle("Login");
//        setSize(300, 150);
//        setDefaultCloseOperation(EXIT_ON_CLOSE);
//        setLocationRelativeTo(null);
//
//        JPanel panel = new JPanel();
//        add(panel);
//        placeComponents(panel);
//
//        setVisible(true);
//    }
//
//    private void placeComponents(JPanel panel) {
//        panel.setLayout(null);
//        JLabel userLabel = new JLabel("User:");
//        userLabel.setBounds(10, 10, 80, 25);
//        panel.add(userLabel);
//
//        JTextField userText = new JTextField(20);
//        userText.setBounds(100, 10, 160, 25);
//        panel.add(userText);
//
//        JLabel passwordLabel = new JLabel("Password:");
//        passwordLabel.setBounds(10, 40, 80, 25);
//        panel.add(passwordLabel);
//
//        JPasswordField passwordText = new JPasswordField(20);
//        passwordText.setBounds(100, 40, 160, 25);
//        panel.add(passwordText);
//
//        JButton loginButton = new JButton("login");
//        loginButton.setBounds(10, 80, 80, 25);
//        panel.add(loginButton);
//
//        loginButton.addActionListener(e -> {
//            String username = userText.getText();
//            String password = new String(passwordText.getPassword());
//
//            if (username.equals("admin") && password.equals("admin123")) {
//                JOptionPane.showMessageDialog(null, "Welcome Admin!");
//                new AdminDashboard();
//                dispose();
//            } else if (username.equals("student") && password.equals("student123")) {
//                JOptionPane.showMessageDialog(null, "Welcome Student!");
//                new StudentDashboard();
//                dispose();
//            } else {
//                JOptionPane.showMessageDialog(null, "Invalid credentials");
//            }
//        });
//    }
//}

import javax.swing.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        setTitle("Login");
        setSize(300, 150);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        add(panel);
        placeComponents(panel);

        setVisible(true);
    }

    private void placeComponents(JPanel panel) {
        panel.setLayout(null);

        JLabel userLabel = new JLabel("User:");
        userLabel.setBounds(10, 10, 80, 25);
        panel.add(userLabel);

        JTextField userText = new JTextField(20);
        userText.setBounds(100, 10, 160, 25);
        panel.add(userText);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(10, 40, 80, 25);
        panel.add(passwordLabel);

        JPasswordField passwordText = new JPasswordField(20);
        passwordText.setBounds(100, 40, 160, 25);
        panel.add(passwordText);

        JButton loginButton = new JButton("login");
        loginButton.setBounds(10, 80, 80, 25);
        panel.add(loginButton);

        // ✅ Login Action
        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passwordText.getPassword());

            // 1. Hardcoded Admin Login
            if (username.equals("admin") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(null, "Welcome Admin!");
                new AdminDashboard();
                dispose();
            } else {
                // 2. Check in Student Table
                try (Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/student_portal", "root", "My@098pass")) {

                    String sql = "SELECT id, username, role FROM users WHERE username=? AND password=?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, username);
                    stmt.setString(2, password);

                    System.out.println("Running query: " + stmt.toString()); // debug line

                    ResultSet rs = stmt.executeQuery();



                    if (rs.next()) {
                        int userId = rs.getInt("id");
                        username = rs.getString("username");
                        String role = rs.getString("role");

                        if ("admin".equalsIgnoreCase(role)) {
                            // open Admin Dashboard
                            JOptionPane.showMessageDialog(this, "Welcome Admin: " + username);
                            new AdminDashboard().setVisible(true);
                            this.dispose();
                        } else if ("student".equalsIgnoreCase(role)) {
                            // open Student Dashboard
                            JOptionPane.showMessageDialog(this, "Welcome Student: " + username);
                            new StudentDashboard(userId, username).setVisible(true); // pass student ID
                            this.dispose();
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid credentials");
                    }

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database error!");
                }
            }
        });
    }
}
