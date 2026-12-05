CREATE DATABASE IF NOT EXISTS academic_erp; USE academic_erp;
CREATE TABLE Domains (domain_id BIGINT AUTO_INCREMENT PRIMARY KEY, program VARCHAR(100) NOT NULL, batch INT, capacity INT, qualification VARCHAR(100));
CREATE TABLE Specialisation (id BIGINT AUTO_INCREMENT PRIMARY KEY, code VARCHAR(30) NOT NULL UNIQUE, name VARCHAR(100) NOT NULL, description VARCHAR(500), year INT, credits_required INT);
CREATE TABLE Courses (course_id BIGINT AUTO_INCREMENT PRIMARY KEY, course_code VARCHAR(30) NOT NULL UNIQUE, name VARCHAR(150) NOT NULL, credits INT NOT NULL);
CREATE TABLE Grades (grade_id BIGINT AUTO_INCREMENT PRIMARY KEY, letter_grade VARCHAR(3) NOT NULL, grade_points DOUBLE NOT NULL, comment VARCHAR(200));
CREATE TABLE Students (student_id BIGINT AUTO_INCREMENT PRIMARY KEY, roll_number VARCHAR(30) NOT NULL UNIQUE, first_name VARCHAR(60) NOT NULL, last_name VARCHAR(60),
  email VARCHAR(150) NOT NULL UNIQUE, photograph_path VARCHAR(255), cgpa DOUBLE, total_credits INT, graduation_year INT, domain_id BIGINT, specialisation_id BIGINT);
CREATE TABLE Student_Courses (id BIGINT AUTO_INCREMENT PRIMARY KEY, student_id BIGINT NOT NULL, course_id BIGINT NOT NULL, grade_id BIGINT, comments VARCHAR(255));
CREATE TABLE Organisations (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150) NOT NULL, address VARCHAR(255));
CREATE TABLE Placement (id BIGINT AUTO_INCREMENT PRIMARY KEY, organisation_id BIGINT NOT NULL, profile VARCHAR(200) NOT NULL, description VARCHAR(2000), intake INT, minimum_grade DOUBLE);
CREATE TABLE Placement_Filter (id BIGINT AUTO_INCREMENT PRIMARY KEY, placement_id BIGINT NOT NULL, specialisation_id BIGINT, domain_id BIGINT);
CREATE TABLE Placement_Student (id BIGINT AUTO_INCREMENT PRIMARY KEY, placement_id BIGINT NOT NULL, student_id BIGINT NOT NULL, cv_application VARCHAR(255) NOT NULL,
  about VARCHAR(2000), grade_at_application DOUBLE, acceptance VARCHAR(10) NOT NULL DEFAULT 'PENDING', comments VARCHAR(500), date DATETIME NOT NULL);
