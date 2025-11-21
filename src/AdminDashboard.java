import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 10, 10));

        // View Students
        JButton btnViewStudents = new JButton("View Students");
        btnViewStudents.addActionListener(e -> showStudents());
        panel.add(btnViewStudents);

        // Add Student
        JButton btnAddStudent = new JButton("Add Student");
        btnAddStudent.addActionListener(e -> addStudent());
        panel.add(btnAddStudent);

        // Update Student (we will do later)
        JButton btnUpdateStudent = new JButton("Update Student");
        btnUpdateStudent.addActionListener(e -> updateStudent());
        panel.add(btnUpdateStudent);

        // Delete Student (we will do later)
        JButton btnDeleteStudent = new JButton("Delete Student");
        btnDeleteStudent.addActionListener(e -> deleteStudent());
        panel.add(btnDeleteStudent);

        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }

    // Show all students in a JTable

    private void showStudents() {
        // Show all students in a JTable
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");

                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost/student_portal",
                        "root",
                        "My@098pass"
                );

                String query = "SELECT * FROM students";
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query);

                // Create table model
                DefaultTableModel model = new DefaultTableModel();
                model.addColumn("ID");
                model.addColumn("Name");
                model.addColumn("Email");
                model.addColumn("Course");

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("course")
                    });
                }

                JTable table = new JTable(model);
                JScrollPane scrollPane = new JScrollPane(table);

                JOptionPane.showMessageDialog(
                        null,
                        scrollPane,
                        "Student List",
                        JOptionPane.PLAIN_MESSAGE
                );

                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error fetching students!");
            }

    }



    //addstudent
    private void addStudent() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField courseField = new JTextField();

        Object[] fields = {
                "Name:", nameField,
                "Email:", emailField,
                "Course:", courseField
        };

        int option = JOptionPane.showConfirmDialog(
                null,
                fields,
                "Add New Student",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            String email = emailField.getText();
            String course = courseField.getText();

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");

                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost/student_portal",
                        "root",
                        "My@098pass"
                );

                // Step 1: Insert into users table
                String defaultPassword = "12345";  // or generate one
                String role = "student";

                String userQuery = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
                PreparedStatement userPst = conn.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS);
                userPst.setString(1, email);       // use email as username
                userPst.setString(2, defaultPassword);
                userPst.setString(3, role);
                userPst.executeUpdate();

                // Get the generated user_id
                ResultSet rs = userPst.getGeneratedKeys();
                int userId = 0;
                if (rs.next()) {
                    userId = rs.getInt(1);
                }

                // Step 2: Insert into students table
                String studentQuery = "INSERT INTO students (name, email, course, user_id) VALUES (?, ?, ?, ?)";
                PreparedStatement studentPst = conn.prepareStatement(studentQuery);
                studentPst.setString(1, name);
                studentPst.setString(2, email);
                studentPst.setString(3, course);
                studentPst.setInt(4, userId);
                studentPst.executeUpdate();

                JOptionPane.showMessageDialog(null,
                        "Student added successfully!\nUsername: " + email + " | Password: " + defaultPassword);

                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error adding student!");
            }
        }
    }


    // to update student
    private void updateStudent() {
        String studentId = JOptionPane.showInputDialog("Enter Student ID to update:");

        if (studentId == null || studentId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Student ID is required!");
            return;
        }

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField courseField = new JTextField();

        Object[] fields = {
                "Name:", nameField,
                "Email:", emailField,
                "Course:", courseField
        };

        int option = JOptionPane.showConfirmDialog(
                null,
                fields,
                "Update Student",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {
            try {
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost/student_portal",
                        "root",
                        "My@098pass"
                );

                String query = "UPDATE students SET name=?, email=?, course=? WHERE id=?";
                PreparedStatement pst = conn.prepareStatement(query);
                pst.setString(1, nameField.getText());
                pst.setString(2, emailField.getText());
                pst.setString(3, courseField.getText());
                pst.setInt(4, Integer.parseInt(studentId));

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(null, "Student updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(null, "No student found with that ID.");
                }

                conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error updating student!");
            }
        }
    }

    // delete student
    private void deleteStudent() {
        String studentId = JOptionPane.showInputDialog("Enter Student ID to delete:");

        if (studentId == null || studentId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Student ID is required!");
            return;
        }

        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost/student_portal",
                    "root",
                    "My@098pass"
            );

            String query = "DELETE FROM students WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, Integer.parseInt(studentId));

            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(null, "Student deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "No student found with that ID.");
            }

            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error deleting student!");
        }
    }
}


