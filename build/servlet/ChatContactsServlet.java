package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import chatDAO.MessageDAO;
import util.ChatHttp;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET /chat/contacts
 * Reponse : ["alice","bob"]
 */
@WebServlet("/chat/contacts")
public class ChatContactsServlet extends HttpServlet {

    private final MessageDAO dao = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Qui est connecte ? (lu dans la session)
        String user = ChatHttp.currentUser(req);
        if (user == null) {
            ChatHttp.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Non connecte");
            return;
        }

        try {
            // 2. Lire les contacts en base
            List<String> contacts = dao.getChatContacts(user);

            // TODO (avec le duo) : fusionner avec la liste de TOUS les utilisateurs,
            // sinon deux personnes qui ne se sont jamais ecrit ne se voient pas.

            // 3. Construire le tableau JSON : ["alice","bob"]
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < contacts.size(); i++) {
                if (i > 0) json.append(",");
                json.append(ChatHttp.quote(contacts.get(i)));
            }
            json.append("]");

            ChatHttp.writeJson(resp, HttpServletResponse.SC_OK, json.toString());

        } catch (SQLException e) {
            // On garde le detail dans les logs, mais on ne l'envoie pas au navigateur
            getServletContext().log("Erreur chargement contacts pour " + user, e);
            ChatHttp.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur serveur");
        }
    }
}
