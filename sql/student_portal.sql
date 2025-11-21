-- SQL setup for student_portal database
CREATE DATABASE IF NOT EXISTS student_portal;
USE student_portal;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50),
    password VARCHAR(50),
    role ENUM('admin', 'student')
);

-- Create a new student user
INSERT INTO users (username, password, role) VALUES ('ram', 'ram123', 'student');

INSERT INTO users (username, password, role) VALUES 
('admin', 'admin123', 'admin'),
('student', 'student123', 'student');

CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    course VARCHAR(100)
);

INSERT INTO students (name, email, course, user_id)
VALUES ('Ram Kumar', 'ram@example.com', 'Java',
        (SELECT id FROM users WHERE username='ram'));



DROP TABLE users;
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50),
    password VARCHAR(50),
    role ENUM('admin', 'student')
);

CREATE TABLE enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_name VARCHAR(100) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id)
);


SELECT * FROM users;
SELECT * FROM students;