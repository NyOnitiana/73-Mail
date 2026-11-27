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

@WebServlet("/login")
public class LoginServlet extends HttpServlet
{

	private static final long serialVersionUID = 1L;

	@Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
    {
	    req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }
	
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		String saisie = req.getParameter("user");
		String pass = req.getParameter("pass");
		
		String login = saisie;
		int arobase = saisie.indexOf('@');
		if(arobase > 0)
		{
			login = saisie.substring(0, arobase);
		}
		
		try
		{
			Store store = MailService.connecter(login, pass);
			store.close();
			HttpSession session = req.getSession();
			session.setAttribute("user", login);
			session.setAttribute("pass", pass);
			resp.sendRedirect("inbox");
		}
	    catch (MessagingException e)
	    {
	    	req.setAttribute("error", "Identifiant ou mot de passe incorrect");
	    	req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
	    }
	}
}