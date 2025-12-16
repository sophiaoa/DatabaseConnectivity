package org.example;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    // Цей метод повертає готове з'єднання з базою
    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();

        // Завантажуємо налаштування з файлу властивостей
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("database.properties")) {
            props.load(in);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Повертаємо з'єднання, використовуючи дані з файлу
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password")
        );
    }
}
