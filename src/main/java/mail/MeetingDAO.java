
package mail;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MeetingDAO {

    private static final String CARACTERES =
        "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    private static String extraireLogin(String email) {
        if (email == null) {
            return null;
        }

        email = email.trim().toLowerCase();

        if (email.endsWith("@73mail.mg")) {
            return email.substring(0, email.indexOf('@'));
        }

        return email;
    }

    private static int trouverUtilisateur(Connection c, String user)
            throws SQLException {

        String login = extraireLogin(user);

        String sql = "SELECT id FROM utilisateurs WHERE login = ?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        throw new SQLException("Utilisateur introuvable : " + login);
    }

    private static String genererCode() {
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 8; i++) {
            code.append(
                CARACTERES.charAt(
                    RANDOM.nextInt(CARACTERES.length())
                )
            );
        }

        return code.toString();
    }

    public static String creer(String utilisateur) throws SQLException {

        try (Connection c = BaseDeDonnees.connecter()) {

            c.setAutoCommit(false);

            try {
                int createurId = trouverUtilisateur(c, utilisateur);
                String code = null;

                for (int tentative = 0; tentative < 5; tentative++) {
                    String candidat = genererCode();

                    String sql =
                        "INSERT INTO reunions (code, createur_id) VALUES (?, ?)";

                    try (PreparedStatement ps = c.prepareStatement(
                            sql, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, candidat);
                        ps.setInt(2, createurId);
                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                code = candidat;
                                break;
                            }
                        }
                    } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                        // Collision de code : on réessaie.
                    }
                }

                if (code == null) {
                    throw new SQLException(
                        "Impossible de générer un code de réunion unique."
                    );
                }

                String sqlParticipant =
                    "INSERT INTO participants_reunion " +
                    "(reunion_id, utilisateur_id, role) " +
                    "SELECT id, ?, 'HOTE' FROM reunions WHERE code = ?";

                try (PreparedStatement ps =
                        c.prepareStatement(sqlParticipant)) {

                    ps.setInt(1, createurId);
                    ps.setString(2, code);
                    ps.executeUpdate();
                }

                c.commit();
                return code;

            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public static boolean rejoindre(String code, String utilisateur)
            throws SQLException {

        if (code == null || code.isBlank()) {
            return false;
        }

        try (Connection c = BaseDeDonnees.connecter()) {

            c.setAutoCommit(false);

            try {
                int utilisateurId = trouverUtilisateur(c, utilisateur);

                String sql =
                    "SELECT id FROM reunions " +
                    "WHERE code = ? AND statut = 'ACTIVE' FOR UPDATE";

                long reunionId;

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, code.trim().toUpperCase());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            c.rollback();
                            return false;
                        }

                        reunionId = rs.getLong("id");
                    }
                }

                String insertion =
                    "INSERT INTO participants_reunion " +
                    "(reunion_id, utilisateur_id, role) " +
                    "VALUES (?, ?, 'PARTICIPANT') " +
                    "ON DUPLICATE KEY UPDATE rejoint_le = CURRENT_TIMESTAMP";

                try (PreparedStatement ps =
                        c.prepareStatement(insertion)) {

                    ps.setLong(1, reunionId);
                    ps.setInt(2, utilisateurId);
                    ps.executeUpdate();
                }

                c.commit();
                return true;

            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
