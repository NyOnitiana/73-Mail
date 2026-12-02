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

@WebServlet("/delete")
public class DeleteServlet extends HttpServlet
{
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		HttpSession session = req.getSession(false);
		if(session == null || session.getAttribute("user") == null)
		{
			resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}
		
		String idParam = req.getParameter("id");
		if(idParam == null || idParam.isBlank())
		{
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		
		int id;
		try
		{
			id = Integer.parseInt(idParam);
		}
		catch(NumberFormatException e)
		{
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		
		if(id <= 0)
		{
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		
		String currentFolder = req.getParameter("currentFolder");
		if(currentFolder == null || currentFolder.isBlank())
		{
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		if(!currentFolder.equals("INBOX") && !currentFolder.equals("Sent") && !currentFolder.equals("Trash"))
		{
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		
		String user = (String) session.getAttribute("user");
		String pass = (String) session.getAttribute("pass");
		Store store = null;
		try
		{
			store = MailService.connecter(user, pass);
			MailService.supprimerMail(store, currentFolder, id);
			resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
		}
		catch(MessagingException e)
		{
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return;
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
