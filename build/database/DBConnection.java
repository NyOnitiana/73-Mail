package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String USER = "73chat_user";
    private static final String Password = "73chat";
    private static final String URL = "jdbc:mysql://localhost:3306/73chat";

    public static Connection getConnection() throws SQLException {

        try {
            // Charger explicitement le pilote MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (ClassNotFoundException e) {

            throw new SQLException(
                "Pilote MySQL introuvable dans l'application.", e
            );
        }

        return DriverManager.getConnection(URL, USER, Password);
    }
}