package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import chatDAO.MessageDAO;
import model.Message;
import util.ChatHttp;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET /chat/history?with=alice
 * Reponse : [{"id":1,"from":"alice","text":"Salut !","sentAt":"2026-12-01T10:10:00Z"}, ...]
 * Les messages sont du plus ancien au plus recent.
 */
@WebServlet("/chat/history")
public class ChatHistoryServlet extends HttpServlet {

    private static final int MAX_NAME_LENGTH = 100;

    private final MessageDAO dao = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Qui est connecte ?
        String user = ChatHttp.currentUser(req);
        if (user == null) {
            ChatHttp.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Non connecte");
            return;
        }

        // 2. Avec qui veut-il discuter ? (parametre ?with=...)
        String with = req.getParameter("with");
        if (with == null || with.isBlank() || with.length() > MAX_NAME_LENGTH) {
            ChatHttp.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Parametre 'with' invalide");
            return;
        }
        with = with.trim();

        try {
            // 3. Lire l'historique en base
            List<Message> messages = dao.getConversation(user, with);

            // 4. Construire le JSON, message par message
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < messages.size(); i++) {
                Message m = messages.get(i);
                if (i > 0) json.append(",");

                json.append("{")
                    .append("\"id\":").append(m.getId()).append(",")
                    .append("\"from\":").append(ChatHttp.quote(m.getSender())).append(",")
                    .append("\"text\":").append(ChatHttp.quote(m.getText())).append(",")
                    .append("\"sentAt\":").append(ChatHttp.quote(m.getSentat().toInstant().toString()))
                    .append("}");
            }
            json.append("]");

            ChatHttp.writeJson(resp, HttpServletResponse.SC_OK, json.toString());

        } catch (SQLException e) {
            getServletContext().log("Erreur historique " + user + " / " + with, e);
            ChatHttp.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur serveur");
        }
    }
}
