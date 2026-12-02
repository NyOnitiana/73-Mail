package chatws;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import chatDAO.MessageDAO;
import model.Message;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

/**
 * WebSocket du chat : ws://localhost:8080/NomDuProjet/ws/chat
 *
 * Le navigateur envoie   : {"to":"alice","text":"Salut !"}
 * Le serveur renvoie     : {"id":42,"from":"romi","to":"alice","text":"Salut !","sentAt":"2026-12-01T10:15:00Z"}
 *                          (à l'expéditeur ET au destinataire)
 * En cas de problème     : {"error":"..."}  (à l'expéditeur seulement)
 */
@ServerEndpoint(value = "/ws/chat", configurator = ChatConfigurator.class)
public class ChatEndpoint {

    private static final Logger LOG = Logger.getLogger(ChatEndpoint.class.getName());

    private static final int MAX_TEXT = 2000;
    private static final int MAX_NAME = 100;

    /**
     * Registre des personnes connectées : nom -> ses connexions ouvertes.
     * Un utilisateur peut avoir plusieurs onglets, donc PLUSIEURS sessions.
     * "static" : partagé par toutes les connexions.
     */
    private static final Map<String, Set<Session>> ONLINE = new ConcurrentHashMap<>();

    private final MessageDAO dao = new MessageDAO();


    /* ======================================================
       OUVERTURE : quelqu'un se connecte
       ====================================================== */

    @OnOpen
    public void onOpen(Session session) throws IOException {

        String user = userOf(session);

        if (user == null) {
            // Pas de session valide (ou mauvaise origine) : on coupe tout de suite
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Non connecté"));
            return;
        }

        session.setMaxTextMessageBufferSize(8192);   // refuse les messages énormes

        ONLINE.computeIfAbsent(user, k -> new CopyOnWriteArraySet<>()).add(session);
    }


    /* ======================================================
       MESSAGE REÇU : quelqu'un envoie du texte
       ====================================================== */

    @OnMessage
    public void onMessage(String raw, Session session) {

        // 1. QUI parle ? Toujours lu dans la connexion, jamais dans le message.
        String sender = userOf(session);
        if (sender == null) return;

        // 2. Lire le JSON reçu
        String to;
        String text;
        try {
            JsonObject json = JsonParser.parseString(raw).getAsJsonObject();
            to   = json.get("to").getAsString().trim();
            text = json.get("text").getAsString().trim();
        } catch (RuntimeException e) {
            sendError(session, "Message invalide.");
            return;
        }

        // 3. Vérifier (le serveur ne fait JAMAIS confiance au navigateur)
        if (to.isEmpty() || to.length() > MAX_NAME) {
            sendError(session, "Destinataire invalide.");
            return;
        }
        if (to.equals(sender)) {
            sendError(session, "Vous ne pouvez pas vous écrire à vous-même.");
            return;
        }
        if (text.isEmpty()) {
            sendError(session, "Message vide.");
            return;
        }
        if (text.length() > MAX_TEXT) {
            sendError(session, "Message trop long (" + MAX_TEXT + " caractères maximum).");
            return;
        }
        // TODO (avec le duo) : refuser si "to" n'est pas un utilisateur existant.

        // 4. Enregistrer en base
        Message message = new Message();
        message.setSender(sender);
        message.setRecipient(to);
        message.setText(text);

        try {
            if (!dao.saveMessage(message)) {
                sendError(session, "Message non enregistré.");
                return;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Erreur d'enregistrement du message de " + sender, e);
            sendError(session, "Erreur serveur.");
            return;
        }

        // 5. Construire le message complet : id et date viennent de la base
        JsonObject out = new JsonObject();
        out.addProperty("id", message.getId());
        out.addProperty("from", sender);
        out.addProperty("to", to);
        out.addProperty("text", text);
        out.addProperty("sentAt", message.getSentat().toInstant().toString());
        String payload = out.toString();

        // 6. L'envoyer à l'expéditeur (confirmation) ET au destinataire
        sendToUser(sender, payload);
        sendToUser(to, payload);
    }


    /* ======================================================
       FERMETURE ET ERREUR
       ====================================================== */

    @OnClose
    public void onClose(Session session) {

        String user = userOf(session);
        if (user == null) return;

        // Retire cette connexion ; supprime l'entrée si l'utilisateur n'a plus aucun onglet
        ONLINE.computeIfPresent(user, (name, sessions) -> {
            sessions.remove(session);
            return sessions.isEmpty() ? null : sessions;
        });
    }

    @OnError
    public void onError(Session session, Throwable error) {
        LOG.log(Level.WARNING, "Erreur WebSocket", error);
    }


    /* ======================================================
       OUTILS
       ====================================================== */

    /** Le nom de l'utilisateur de cette connexion (posé par ChatConfigurator). */
    private String userOf(Session session) {
        Object user = session.getUserProperties().get(ChatConfigurator.USER_KEY);
        return (user instanceof String name) ? name : null;
    }

    /** Envoie à TOUS les onglets ouverts d'un utilisateur (rien s'il est hors ligne). */
    private void sendToUser(String user, String payload) {
        Set<Session> sessions = ONLINE.get(user);
        if (sessions == null) return;

        for (Session s : sessions) {
            send(s, payload);
        }
    }

    private void sendError(Session session, String reason) {
        JsonObject error = new JsonObject();
        error.addProperty("error", reason);
        send(session, error.toString());
    }

    /**
     * Écrit dans une connexion.
     * "synchronized" : deux threads ne doivent pas écrire en même temps
     * dans la même connexion, sinon Tomcat lève une exception.
     */
    private void send(Session session, String payload) {
        if (!session.isOpen()) return;

        synchronized (session) {
            try {
                session.getBasicRemote().sendText(payload);
            } catch (IOException e) {
                LOG.log(Level.FINE, "Envoi impossible, connexion fermée ?", e);
            }
        }
    }
}
