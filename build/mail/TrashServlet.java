package mail;

import java.io.IOException;
import java.util.List;

import jakarta.mail.MessagingException;
import jakarta.mail.Store;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/trash")
public class TrashServlet extends HttpServlet
{
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		HttpSession session = req.getSession(false);
		
		if(session == null || session.getAttribute("user") == null)
		{
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}
		
		String user = (String) session.getAttribute("user");
		String pass = (String) session.getAttribute("pass");
		Store store = null;
		
		try
		{
			store = MailService.connecter(user, pass);
			List<MailMessage> mails = MailService.listerTrash(store);
			req.setAttribute("mails", mails);
			req.getRequestDispatcher("/WEB-INF/views/trash.jsp").forward(req, resp);
		}
		catch(MessagingException e)
		{
			throw new ServletException("Erreur lors du chargement de la corbeille", e);
		}
		finally
		{
			if(store != null && store.isConnected())
			{
				try
				{
					store.close();
				}
				catch(MessagingException e)
				{
					e.printStackTrace();
				}
			}
		}
	}
}
