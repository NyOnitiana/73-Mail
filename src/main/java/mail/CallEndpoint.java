
package mail;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint(
    value = "/call-signal",
    configurator = CallConfigurator.class
)
public class CallEndpoint {

    private static final ConcurrentHashMap<String, Set<Session>> USERS =
        new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session,
                       jakarta.websocket.EndpointConfig config) {

        Object user = config.getUserProperties().get("user");

        if (user == null) {
            try {
                session.close(new CloseReason(
                    CloseReason.CloseCodes.VIOLATED_POLICY,
                    "Authentification requise"
                ));
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        String username = user.toString();

        session.getUserProperties().put("user", username);

        USERS.computeIfAbsent(
            username,
            key -> ConcurrentHashMap.newKeySet()
        ).add(session);

        System.out.println("WebSocket connecté : " + username);
    }

    @OnMessage
    public void onMessage(String message, Session session) {

        String sender = (String) session.getUserProperties().get("user");

        if (sender == null) {
            return;
        }

        try {
            JsonObject data = JsonParser.parseString(message).getAsJsonObject();

            if (!data.has("to") || !data.has("type")) {
                return;
            }

            String recipient = data.get("to").getAsString();
            System.out.println(
            	    "Appel signalisation : " + sender +
            	    " -> " + recipient +
            	    " | type : " + data.get("type").getAsString()
            	);

            if (recipient.isBlank()) {
                return;
            }

            Set<Session> recipientSessions = USERS.get(recipient);

            
            if (recipientSessions == null) {
                System.out.println("DESTINATAIRE INTROUVABLE : " + recipient);
                return;
            }

            System.out.println(
                "Sessions destinataire : " + recipientSessions.size()
            );

            data.addProperty("from", sender);

            String forwardedMessage = data.toString();

            for (Session recipientSession : recipientSessions) {
                if (recipientSession.isOpen()) {
                    recipientSession.getBasicRemote()
                        .sendText(forwardedMessage);
                }
            }

        } catch (Exception e) {
            System.err.println("Erreur de signalisation : " + e.getMessage());
        }
    }

    @OnClose
    public void onClose(Session session) {

        String username = (String) session.getUserProperties().get("user");

        if (username != null) {
            Set<Session> sessions = USERS.get(username);

            if (sessions != null) {
                sessions.remove(session);

                if (sessions.isEmpty()) {
                    USERS.remove(username, sessions);
                }
            }

            System.out.println("WebSocket déconnecté : " + username);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        System.err.println("Erreur WebSocket : " + error.getMessage());
    }
}
