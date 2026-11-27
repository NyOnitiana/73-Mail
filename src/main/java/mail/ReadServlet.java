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

@WebServlet("/conversation")
public class ReadServlet extends HttpServlet 
{

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		int num;
		String texte;
		HttpSession session = req.getSession(false);
		if(session == null || session.getAttribute("user") == null)
		{
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}
		
		String user = (String) session.getAttribute("user");
		String pass = (String) session.getAttribute("pass");
		
		try
		{
			num = Integer.parseInt(req.getParameter("id"));			
		}
		catch(NumberFormatException e)
		{
			resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Mail introuvable");
			return;
		}
		resp.setContentType("text/plain; charset=UTF-8");
		
		try
		{
			Store store = MailService.connecter(user, pass);
			texte = MailService.lireMail(store, num);
			store.close();
			resp.getWriter().println(texte);
		}
		catch (MessagingException e)
		{
			throw new ServletException(e);
		}
	}
}
