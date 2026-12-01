
package mail;

import java.io.IOException;

import jakarta.mail.MessagingException;
import jakarta.mail.Store;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/restore")
public class RestoreServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String user = (String) session.getAttribute("user");
        String pass = (String) session.getAttribute("pass");

        int id;

        try {
            id = Integer.parseInt(req.getParameter("id"));

            if (id <= 0) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Store store = null;

        try {
            store = MailService.connecter(user, pass);

            MailService.restaurerMail(store, id);

            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (MessagingException e) {
            throw new ServletException("Erreur lors de la restauration du mail", e);

        } finally {
            if (store != null && store.isConnected()) {
                try {
                    store.close();
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
