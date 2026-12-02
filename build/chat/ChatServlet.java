package chat;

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
 * Affiche la page du chat et lui transmet les contacts de l'utilisateur connecte.
 * URL : /chat
 */
@WebServlet("/chat")
public class ChatServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final MessageDAO dao = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // L'identite vient de la session creee par le systeme de connexion de 73-Mail.
        String username = ChatHttp.currentUser(request);
        if (username == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "Vous devez vous connecter pour acceder au chat.");
            return;
        }

        try {
            // Recuperer les contacts depuis MySQL.
            List<String> contacts = dao.getChatContacts(username);

            // Transmettre les donnees a chat.jsp.
            request.setAttribute("contacts", contacts);
            request.setAttribute("username", username);

            request.getRequestDispatcher("/WEB-INF/jspfile/chat.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            getServletContext().log("Impossible de charger les contacts de " + username, e);
            throw new ServletException("Erreur lors du chargement du chat.", e);
        }
    }
}
