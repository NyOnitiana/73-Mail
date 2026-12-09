package chat;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import chatDAO.ContactDAO;
import util.ChatHttp;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Récupérer l'utilisateur connecté.
        String username = ChatHttp.currentUser(request);

        if (username == null) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Vous devez vous connecter pour accéder au chat."
            );
            return;
        }

        try {
            // Construire l'adresse e-mail de l'utilisateur connecté.
            String emailUtilisateur = username + "@73mail.mg";

            // Récupérer les contacts enregistrés dans chat_contacts.
            List<String> emailsContacts =
                    ContactDAO.getChatContacts(emailUtilisateur);

            // Convertir les adresses e-mail en noms d'utilisateur.
            List<String> contacts = new ArrayList<>();

            for (String email : emailsContacts) {
                int position = email.indexOf("@");

                if (position > 0) {
                    contacts.add(email.substring(0, position));
                }
            }

            // Transmettre les données à la JSP.
            request.setAttribute("contacts", contacts);
            request.setAttribute("username", username);

            request.getRequestDispatcher("/WEB-INF/jspfile/chat.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            getServletContext().log(
                    "Impossible de charger les contacts de " + username,
                    e
            );

            throw new ServletException(
                    "Erreur lors du chargement du chat.",
                    e
            );
        }
    }
}