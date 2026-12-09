package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import chatDAO.ContactDAO;
import util.ChatHttp;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/chat/contacts")
public class ChatContactsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String user = ChatHttp.currentUser(req);
        if (user == null) {
            ChatHttp.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Non connecte");
            return;
        }

        try {   
            String emailUtilisateur = user + "@73mail.mg";

            List<String> contacts = ContactDAO.getChatContacts(emailUtilisateur);

            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < contacts.size(); i++) {
                if (i > 0)
                    json.append(",");
                json.append(ChatHttp.quote(contacts.get(i)));
            }
            json.append("]");

            ChatHttp.writeJson(resp, HttpServletResponse.SC_OK, json.toString());

        } catch (SQLException e) {
            getServletContext().log("Erreur chargement contacts pour " + user, e);
            ChatHttp.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur serveur");
        }
    }
}
