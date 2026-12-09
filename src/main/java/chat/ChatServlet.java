package chat;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import chatDAO.ContactDAO;
import chatDAO.MessageDAO;
import util.ChatHttp;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final MessageDAO messageDAO = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Récupérer l'utilisateur connecté.
        String username = ChatHttp.currentUser(request);

        if (username == null) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Vous devez vous connecter pour accéder au chat.");
            return;
        }

        try {
            // Récupérer les personnes avec lesquelles l'utilisateur a échangé.
            List<String> contacts = messageDAO.getChatContacts(username);

            // recupere les personnes present dans ses contacts
            List<String> savedContacts = ContactDAO.getChatContacts(username);
            request.setAttribute("savedContacts", savedContacts);

            // Transmettre les données à la JSP.
            request.setAttribute("contacts", contacts);
            request.setAttribute("username", username);

            request.getRequestDispatcher("/WEB-INF/views/chat.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            getServletContext().log(
                    "Impossible de charger les conversations de " + username,
                    e);

            throw new ServletException(
                    "Erreur lors du chargement du chat.",
                    e);
        }
    }
}