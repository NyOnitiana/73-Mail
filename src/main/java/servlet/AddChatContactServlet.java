package servlet;

import java.io.IOException;
import java.sql.SQLException;

import chatDAO.ContactDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/chat/add-contact")
public class AddChatContactServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("chatUser") == null) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Utilisateur non connecté");
            return;
        }

        String utilisateur = (String) session.getAttribute("chatUser");
        String emailUtilisateur = utilisateur + "@73mail.mg";
        String email = request.getParameter("email");
        
        try {
            // Demander au DAO d'ajouter le contact.
            String resultat = ContactDAO.ajouterContact(
                    emailUtilisateur,
                    email == null ? null : email.trim());

            // Traiter le résultat retourné par le DAO.
            switch (resultat) {

                case "ADDED":
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.getWriter().write("Contact ajouté avec succès");
                    break;

                case "ALREADY_EXISTS":
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    response.getWriter().write("Ce contact existe déjà");
                    break;

                case "NOT_FOUND":
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write("Utilisateur introuvable");
                    break;

                case "SELF_CONTACT":
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().write("Vous ne pouvez pas vous ajouter vous-même");
                    break;

                case "INVALID_EMAIL":
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().write("Adresse e-mail invalide");
                    break;

                default:
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    response.getWriter().write("Erreur lors de l'ajout du contact");
                    break;
            }

        } catch (SQLException e) {

            // Enregistrer les détails de l'erreur dans les logs de Tomcat.
            getServletContext().log("Erreur lors de l'ajout du contact", e);

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Erreur serveur");
        }
    }
}