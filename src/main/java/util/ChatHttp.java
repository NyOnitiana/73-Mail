	package util;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Petits outils partages par les servlets du chat :
 *   - savoir qui est connecte,
 *   - ecrire une valeur texte en JSON (avec les caracteres speciaux echappes),
 *   - envoyer une reponse JSON.
 */
public final class ChatHttp {

    private ChatHttp() { }

    /** Utilisateur connecte, lu dans la SESSION (jamais dans un parametre du navigateur). */
    public static String currentUser(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session == null) {
            return null;
        }

        Object user = session.getAttribute("chatUser");

        return (user instanceof String s && !s.isBlank()) ? s : null;
    }

    /** Transforme un texte Java en texte JSON : "Il dit \"salut\"\n" devient valide. */
    public static String quote(String text) {
        if (text == null) return "null";

        StringBuilder sb = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"'  -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }

    /** Envoie une reponse JSON avec le bon code HTTP. */
    public static void writeJson(HttpServletResponse resp, int status, String json) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");           // pas de mise en cache
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.getWriter().write(json);
    }

    /** Reponse d'erreur : {"error":"..."} */
    public static void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        writeJson(resp, status, "{\"error\":" + quote(message) + "}");
    }
}
