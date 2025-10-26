import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class StudentManager {

    private static final String DATABASE_URL = "jdbc:mysql://localhost:3306/studentdb";
    private static final String DATABASE_USERNAME = "root";
    private static final String DATABASE_PASSWORD = "Sonal@890"; 

    public static Connection connectToDatabase() {
        Connection databaseLink = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            databaseLink = DriverManager.getConnection(DATABASE_URL, DATABASE_USERNAME, DATABASE_PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found.");
            System.err.println("Please add the .jar file to your project's path.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Could not connect to the database.");
            System.err.println("Is the database server running? Is the password correct?");
            e.printStackTrace();
        }
        return databaseLink;
    }

    public static void createStudent(int id, String name, String email) {
        String sql = "INSERT INTO students (id, name, email) VALUES (?, ?, ?)";

        try (Connection conn = connectToDatabase();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);
            preparedStatement.setString(2, name);
            preparedStatement.setString(3, email);
            
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Success! " + name + " has been added to the database.");
            }

        } catch (SQLException e) {
            System.err.println("There was a problem adding the student:");
            e.printStackTrace();
        }
    }

    public static void viewAllStudents() {
        String sql = "SELECT * FROM students";

        try (Connection conn = connectToDatabase();
             Statement statement = conn.createStatement();
             ResultSet results = statement.executeQuery(sql)) {

            System.out.println("\n--- Here is the current student list ---");
            boolean foundAny = false;

            while (results.next()) {
                foundAny = true;
                int id = results.getInt("id");
                String name = results.getString("name");
                String email = results.getString("email");
                
                System.out.println("  ID: " + id + ", Name: " + name + ", Email: " + email);
            }
            
            if (!foundAny) {
                System.out.println("  The database is currently empty. No students found.");
            }
            System.out.println("------------------------------------------\n");

        } catch (SQLException e) {
            System.err.println("There was a problem reading the student list:");
            e.printStackTrace();
        }
    }

    public static void updateStudentEmail(int studentId, String newEmail) {
        String sql = "UPDATE students SET email = ? WHERE id = ?";

        try (Connection conn = connectToDatabase();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setString(1, newEmail);
            preparedStatement.setInt(2, studentId);

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Success! Student ID " + studentId + "'s email has been updated.");
            } else {
                System.out.println("Just a heads-up: No student was found with ID " + studentId + ". Nothing was updated.");
            }

        } catch (SQLException e) {
            System.err.println("There was a problem updating the student's email:");
            e.printStackTrace();
        }
    }

    public static void deleteStudent(int studentId) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = connectToDatabase();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setInt(1, studentId);

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Success! Student ID " + studentId + " has been deleted.");
            } else {
                System.out.println("Just a heads-up: No student was found with ID " + studentId + ". Nothing was deleted.");
            }

        } catch (SQLException e) {
            System.err.println("There was a problem deleting the student:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;

        while (isRunning) {
            System.out.println("\n--- Student Database Menu ---");
            System.out.println("1. Add a new student");
            System.out.println("2. View all students");
            System.out.println("3. Update a student's email");
            System.out.println("4. Delete a student");
            System.out.println("5. Exit");
            System.out.print("Please choose an option (1-5): ");

            int choice = scanner.nextInt();
            scanner.nextLine(); 

            switch (choice) {
                case 1:
                    System.out.print("Enter student ID: ");
                    int id = scanner.nextInt();
                    scanner.nextLine(); 
                    System.out.print("Enter student name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter student email: ");
                    String email = scanner.nextLine();
                    createStudent(id, name, email);
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    System.out.print("Enter the ID of the student to update: ");
                    int updateId = scanner.nextInt();
                    scanner.nextLine(); 
                    System.out.print("Enter the new email: ");
                    String newEmail = scanner.nextLine();
                    updateStudentEmail(updateId, newEmail);
                    break;
                case 4:
                    System.out.print("Enter the ID of the student to delete: ");
                    int deleteId = scanner.nextInt();
                    scanner.nextLine(); 
                    deleteStudent(deleteId);
                    break;
                case 5:
                    isRunning = false;
                    System.out.println("Exiting application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 5.");
            }
        }

        scanner.close();
    }
}