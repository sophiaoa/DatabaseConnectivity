package org.example;
import java.sql.*;
import java.util.Scanner;

public class Main {
    static void main(String[] args) {
        // Використовуємо try-with-resources, щоб з'єднання закрилося автоматично
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("З'єднання з базою встановлено успішно!");

            // 1. Отримати список всіх співробітників
            getAllEmployees(conn);

            // 2. Отримати список всіх завдань
            getAllTasks(conn);

            // 3. Отримати список співробітників зазначеного відділу
            getEmployeesByDept(conn, 1);

            // 4. Додати завдання для деякого співробітника
            addTask(conn, "Prepare monthly report", 2);

            // 5. Для зазначеного співробітника отримати список його завдань
            getTasksByEmployee(conn, 2);

            // 6. Видалити співробітника
            deleteEmployee(conn, 3);

            // Перевіримо, чи він видалився
            getAllEmployees(conn);

        } catch (SQLException e) {
            System.out.println("Помилка бази даних: " + e.getMessage());
        }
    }

    // --- Методи для виконання запитів ---
    private static void getAllEmployees(Connection conn) throws SQLException {
        System.out.println("\n--- Список всіх співробітників ---");
        String sql = "SELECT * FROM Employees";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getString("Surname") + " " + rs.getString("FirstName") + " - " + rs.getString("Position"));
            }
        }
    }

    private static void getAllTasks(Connection conn) throws SQLException {
        System.out.println("\n--- Список всіх завдань ---");
        String sql = "SELECT * FROM Tasks";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println("Завдання: " + rs.getString("Description") + " (employeesId: " + rs.getInt("employeesId") + ")");
            }
        }
    }

    private static void getEmployeesByDept(Connection conn, int departmentsId) throws SQLException {
        System.out.println("\n--- Співробітники відділу ID: " + departmentsId + " ---");
        // Використовуємо ? (PreparedStatement) для безпечної вставки параметрів
        String sql = "SELECT * FROM Employees WHERE departmentsId = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, departmentsId); // Підставляємо число замість першого ?
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                System.out.println(rs.getString("Surname") + " " + rs.getString("FirstName"));
            }
        }
    }

    private static void addTask(Connection conn, String description, int employeesId) throws SQLException {
        System.out.println("\n--- Додавання завдання ---");
        String sql = "INSERT INTO Tasks (Description, employeesId) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, description);
            pstmt.setInt(2, employeesId);
            int rows = pstmt.executeUpdate();
            System.out.println("Додано завдань: " + rows);
        }
    }

    private static void getTasksByEmployee(Connection conn, int employeesId) throws SQLException {
        System.out.println("\n--- Завдання співробітника ID: " + employeesId + " ---");
        String sql = "SELECT * FROM Tasks WHERE employeesId = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeesId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                System.out.println("- " + rs.getString("Description"));
            }
        }
    }

    private static void deleteEmployee(Connection conn, int employeesId) throws SQLException {
        System.out.println("\n--- Видалення співробітника ID: " + employeesId + " ---");
        String sql = "DELETE FROM Employees WHERE employeesId = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeesId);
            int rows = pstmt.executeUpdate();
            System.out.println("Видалено записів: " + rows);
        }
    }
}
