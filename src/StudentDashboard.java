//import javax.swing.*;
//
//public class StudentDashboard extends JFrame {
//    public StudentDashboard() {
//        setTitle("Student Dashboard");
//        setSize(400, 300);
//        setDefaultCloseOperation(EXIT_ON_CLOSE);
//        setLocationRelativeTo(null);
//
//        JLabel label = new JLabel("Student Dashboard - Course Enrollment Coming Soon", SwingConstants.CENTER);
//        add(label);
//
//        setVisible(true);
//    }
//}

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {
    private int studentId; // student’s user_id from login
    private String studentName;

    public StudentDashboard(int studentId, String studentName) {
        this.studentId = studentId;
        this.studentName = studentName;

        setTitle("Student Dashboard - " + studentName);
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 10, 10));

        // Welcome Label
        JLabel label = new JLabel("Welcome, " + studentName + " (ID: " + studentId + ")", SwingConstants.CENTER);
        panel.add(label);

        // Profile Button
        JButton btnProfile = new JButton("View My Profile");
        btnProfile.addActionListener(e -> showProfile());
        panel.add(btnProfile);

        // Enroll Button (to be implemented later)
        JButton btnEnroll = new JButton("Enroll in Course");
        btnEnroll.addActionListener(e -> enrollCourse());
        panel.add(btnEnroll);

        // View Courses Button (to be implemented later)
        JButton btnViewCourses = new JButton("View My Courses");
        btnViewCourses.addActionListener(e-> viewMyCourses());
        panel.add(btnViewCourses);

        // Logout Button
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame(); // 👈 use your actual login class name
        });
        panel.add(btnLogout);

        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }

    // ✅ Profile feature
    private void showProfile() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/student_portal",
                    "root",
                    "My@098pass"
            );

            String query = "SELECT name, email, course FROM students WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, studentId); // 👈 fixed here
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String profile = "Name: " + rs.getString("name") + "\n"
                        + "Email: " + rs.getString("email") + "\n"
                        + "Course: " + rs.getString("course");

                JOptionPane.showMessageDialog(this, profile, "My Profile", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Profile not found!");
            }

            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching profile!");
        }
    }


    // Enroll in a course
    private void enrollCourse() {
        JTextField courseField = new JTextField();

        Object[] fields = {
                "Course Name:", courseField
        };

        int option = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Enroll in a Course",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {
            String course = courseField.getText();

            if (course.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Course name cannot be empty!");
                return;
            }

            try {
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/student_portal",
                        "root",
                        "My@098pass"
                );

                String query = "INSERT INTO enrollments (student_id, course_name) VALUES (?, ?)";
                PreparedStatement pst = conn.prepareStatement(query);
                pst.setInt(1, studentId);   // studentId comes from login
                pst.setString(2, course);

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Enrolled in " + course + " successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to enroll in course.");
                }

                conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error enrolling in course!");
            }
        }
    }


    // View all courses enrolled by this student
    private void viewMyCourses() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/student_portal",
                    "root",
                    "My@098pass"
            );

            String query = "SELECT course_name FROM enrollments WHERE student_id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, studentId);  // studentId is passed when login happens
            ResultSet rs = pst.executeQuery();

            // Table model
            DefaultTableModel model = new DefaultTableModel(new String[]{"Course Name"}, 0);

            while (rs.next()) {
                model.addRow(new Object[]{rs.getString("course_name")});
            }

            JTable table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "My Enrolled Courses",
                    JOptionPane.PLAIN_MESSAGE
            );

            conn.close();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching courses!");
        }
    }


}
