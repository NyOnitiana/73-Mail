package chatws;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

/**
 * Appelé UNE fois, au moment où le navigateur demande à ouvrir le WebSocket
 * (la "poignée de main", ou handshake). C'est la seule étape où l'on a encore
 * accès à la session HTTP : on y lit qui est connecté, et on le recopie là où
 * l'endpoint pourra le retrouver.
 */
public class ChatConfigurator extends ServerEndpointConfig.Configurator {

    /** Clé sous laquelle le nom d'utilisateur est rangé pour la connexion. */
    public static final String USER_KEY = "chat.user";

    @Override
    public void modifyHandshake(ServerEndpointConfig config,
                                HandshakeRequest request,
                                HandshakeResponse response) {

        // On repart toujours de zéro : aucune valeur ancienne ne doit survivre.
        config.getUserProperties().remove(USER_KEY);

        // 1. Refuser si la demande ne vient pas de notre propre site
        //    (empêche une page malveillante d'ouvrir le chat à ta place).
        if (!originMatchesHost(request)) {
            return;   // pas d'utilisateur enregistré -> l'endpoint fermera la connexion
        }

        // 2. Lire l'utilisateur dans la SESSION HTTP (jamais dans l'URL ni le message)
        Object rawSession = request.getHttpSession();
        if (!(rawSession instanceof HttpSession session)) {
            return;
        }

        Object user = session.getAttribute("chatUser");
        if (user instanceof String name && !name.isBlank()) {
            config.getUserProperties().put(USER_KEY, name);
        }
    }

    /** L'en-tête Origin doit avoir la même "adresse:port" que l'en-tête Host. */
    private boolean originMatchesHost(HandshakeRequest request) {
        String origin = firstHeader(request.getHeaders(), "Origin");
        String host   = firstHeader(request.getHeaders(), "Host");

        if (origin == null || host == null) {
            return false;
        }
        try {
            return host.equalsIgnoreCase(URI.create(origin).getAuthority());
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Lit un en-tête sans tenir compte des majuscules. */
    private String firstHeader(Map<String, List<String>> headers, String name) {
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name) && !entry.getValue().isEmpty()) {
                return entry.getValue().get(0);
            }
        }
        return null;
    }
}
