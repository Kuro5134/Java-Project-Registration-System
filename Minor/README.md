# MIS Portal SVNIT

## How to Run

1. Make sure MySQL is running on your system
2. Open terminal and navigate to the project folder
3. Compile:
javac -cp "lib/mysql-connector-j-9.6.0.jar" src/DBConnection.java src/User.java src/Student.java src/Professor.java src/Admin.java src/TA.java src/Course.java src/Complaint.java src/CourseFullException.java src/InvalidLoginException.java src/DropDeadlinePassedException.java src/StudentMenu.java src/ProfessorMenu.java src/AdminMenu.java src/Main.java -d out
4. Run:
java -cp "out;lib/mysql-connector-j-9.6.0.jar" Main

## Database Setup

- Database name: university
- Tables: users, courses, enrollments, complaints, feedback, prerequisites
- Admin credentials: password is admin123

## OOP Concepts Used

### 1. Classes and Objects
Every entity in the system is a class — User, Student, Professor, Admin, TA, Course, Complaint. Objects of these classes are created when users log in or data is fetched from the database.

### 2. Inheritance
Student, Professor and Admin all extend the abstract User class. TA extends Student, giving it all student capabilities plus a teaching assistant role.

### 3. Abstraction
User is an abstract class with an abstract method showMenu(). This forces every subclass to implement their own version of the menu.

### 4. Polymorphism
The createUser() method in Main.java returns a User reference but the actual object is Student, Professor or Admin depending on the role. Each calls their own showMenu() implementation.

### 5. Encapsulation
All class fields are private with public getters and setters. No field is directly accessible from outside the class.

## Design Patterns Used

### 1. Singleton Pattern
DBConnection.java uses Singleton pattern. Only one database connection is created throughout the entire application lifecycle. The constructor is private and a static method getConnection() returns the same connection every time.

### 2. Factory Pattern
The createUser() method in Main.java acts as a Factory. It takes the database result and creates the appropriate User object (Student/Professor/Admin/TA) without the caller needing to know which type is being created.

## Exception Handling (Assignment 2)

Three custom exception classes are implemented:
- CourseFullException: thrown when a student tries to register for a course that has no seats left
- InvalidLoginException: thrown when login credentials do not match any record in the database
- DropDeadlinePassedException: thrown when a student tries to drop a course that is already graded

## Generic Programming (Assignment 2)

The feedback system accepts both numeric ratings (1-5) and text comments for completed courses. Students can give feedback only on courses they have completed.

## TA Role (Assignment 2)

TA class extends Student class. A TA has all student functionalities and is identified by the role "ta" in the database. TAs are created directly in the database by the administrator.

## Assumptions Made

- Admin account is created directly in the database with a fixed password
- Credits per course are either 2 or 4
- Semester is completed manually by the admin after assigning all grades
- Prerequisites are managed directly in the database
- TA accounts are created directly in the database by admin

## Project Structure
Minor/
lib/
mysql-connector-j-9.6.0.jar
src/
Main.java
DBConnection.java
User.java
Student.java
Professor.java
Admin.java
TA.java
Course.java
Complaint.java
CourseFullException.java
InvalidLoginException.java
DropDeadlinePassedException.java
StudentMenu.java
ProfessorMenu.java
AdminMenu.java
out/
(compiled .class files)
README.md

## Demonstration Details

The system is demonstrated with:
- 3 students
- 3 professors
- 1 administrator
- 1 teaching assistant
- 5 courses across 2 semesters