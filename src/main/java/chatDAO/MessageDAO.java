package chatDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.Message;


public class MessageDAO {

    private static final String COLUMNS = "id, sender, recipient, text, sent_at";

    private Message mapRow(ResultSet result) throws SQLException {
        Message message = new Message();
        message.setId(result.getLong("id"));
        message.setSender(result.getString("sender"));
        message.setRecipient(result.getString("recipient"));
        message.setText(result.getString("text"));
        message.setSentat(result.getTimestamp("sent_at"));
        return message;
    }

    /* ----------------------------------------------------------
       Tous les messages envoyes par un utilisateur
       ---------------------------------------------------------- */
    public List<Message> getMessageBySender(String sender) throws SQLException {

        List<Message> messages = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM chat_messages "
                   + "WHERE sender = ? ORDER BY sent_at ASC, id ASC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, sender);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    messages.add(mapRow(result));
                }
            }
        }
        return messages;
    }

    /* ----------------------------------------------------------
       Enregistre un message.
       Apres l'appel, message.getId() et message.getSentat() sont
       remplis : le serveur peut les renvoyer au navigateur.
       ---------------------------------------------------------- */
    public boolean saveMessage(Message message) throws SQLException {

        String insertSql = "INSERT INTO chat_messages (sender, recipient, text) VALUES (?, ?, ?)";
        String readSql   = "SELECT sent_at FROM chat_messages WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement insert = connection.prepareStatement(
                     insertSql, Statement.RETURN_GENERATED_KEYS)) {

            insert.setString(1, message.getSender());
            insert.setString(2, message.getRecipient());
            insert.setString(3, message.getText());

            if (insert.executeUpdate() == 0) {
                return false;
            }

            // 1. Recuperer l'id genere par la base
            try (ResultSet keys = insert.getGeneratedKeys()) {
                if (!keys.next()) {
                    return false;
                }
                message.setId(keys.getLong(1));
            }

            // 2. Relire la date posee par la base (DEFAULT CURRENT_TIMESTAMP)
            try (PreparedStatement read = connection.prepareStatement(readSql)) {
                read.setLong(1, message.getId());
                try (ResultSet result = read.executeQuery()) {
                    if (result.next()) {
                        message.setSentat(result.getTimestamp("sent_at"));
                    }
                }
            }
            return true;
        }
    }

    /* ----------------------------------------------------------
       Historique entre deux utilisateurs, du plus ancien au plus recent
       ---------------------------------------------------------- */
    public List<Message> getConversation(String user1, String user2) throws SQLException {

        List<Message> conversation = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM chat_messages "
                   + "WHERE (sender = ? AND recipient = ?) "
                   + "   OR (sender = ? AND recipient = ?) "
                   + "ORDER BY sent_at ASC, id ASC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user1);
            statement.setString(2, user2);
            statement.setString(3, user2);
            statement.setString(4, user1);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    conversation.add(mapRow(result));   // <-- ligne qui manquait
                }
            }
        }
        return conversation;
    }

    /* ----------------------------------------------------------
       Dernier message entre deux utilisateurs (null s'il n'y en a pas)
       ---------------------------------------------------------- */
    public Message getLastMessage(String user1, String user2) throws SQLException {

        String sql = "SELECT " + COLUMNS + " FROM chat_messages "
                   + "WHERE (sender = ? AND recipient = ?) "
                   + "   OR (sender = ? AND recipient = ?) "
                   + "ORDER BY sent_at DESC, id DESC "
                   + "LIMIT 1";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user1);
            statement.setString(2, user2);
            statement.setString(3, user2);
            statement.setString(4, user1);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRow(result) : null;
            }
        }
    }

    /* ----------------------------------------------------------
       Personnes avec qui l'utilisateur a deja echange,
       la plus recente en premier
       ---------------------------------------------------------- */
    public List<String> getChatContacts(String username) throws SQLException {

        List<String> contacts = new ArrayList<>();
        String sql = "SELECT CASE WHEN sender = ? THEN recipient ELSE sender END AS contact, "
                   + "       MAX(sent_at) AS last_activity "          // <-- "sent_as" corrige
                   + "FROM chat_messages "
                   + "WHERE sender = ? OR recipient = ? "
                   + "GROUP BY contact "
                   + "ORDER BY last_activity DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, username);
            statement.setString(3, username);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    contacts.add(result.getString("contact"));
                }
            }
        }
        return contacts;
    }
}