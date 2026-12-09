package chatDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mail.BaseDeDonnees;
import database.DBConnection;

public class ContactDAO {

    // Vérifie l'existence de l'utilisateur dans la base mail73.
    private static boolean utilisateurExiste(String login) throws SQLException {

        String sql = "SELECT login FROM utilisateurs WHERE login = ?";

        try (Connection conn = BaseDeDonnees.connecter();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Ajoute un contact après avoir vérifié son existence et son unicité.
    public static String ajouterContact(String utilisateur, String email)
            throws SQLException {

        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            return "INVALID_EMAIL";
        }

        email = email.trim();

        String loginContact = email.substring(0, email.indexOf('@'));

        if (utilisateur.equalsIgnoreCase(loginContact)) {
            return "SELF_CONTACT";
        }

        if (!utilisateurExiste(loginContact)) {
            return "NOT_FOUND";
        }

        String sql = """
                INSERT INTO chat_contacts (user_id, contact_id)
                VALUES (?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, utilisateur);
            ps.setString(2, loginContact);

            ps.executeUpdate();

            return "ADDED";

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                return "ALREADY_EXISTS";
            }

            throw e;
        }
    }

    // Récupère les contacts enregistrés d'un utilisateur.
    public static List<String> getChatContacts(String utilisateur) throws SQLException {

        List<String> contacts = new ArrayList<>();

        String sql = """
                SELECT contact_id
                FROM chat_contacts
                WHERE user_id = ?
                ORDER BY added_at DESC
                """;

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, utilisateur);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    contacts.add(rs.getString("contact_id"));
                }
            }
        }

        return contacts;
    }

    // Vérifie si un utilisateur est déjà enregistré comme contact pour les users qui 
    public static boolean estContact(String utilisateur, String contact)
            throws SQLException {

        String sql = """
                SELECT 1
                FROM chat_contacts
                WHERE user_id = ? AND contact_id = ?
                """;

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, utilisateur);
            ps.setString(2, contact);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
