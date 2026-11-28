package mail;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import jakarta.mail.MessagingException;
import jakarta.mail.Store;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/inbox")
public class InboxServlet extends HttpServlet
{

	private static final long serialVersionUID = 1L;
	
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		resp.setHeader("Cache-Control", "no-store");
		HttpSession session = req.getSession(false);
		if( session == null || session.getAttribute("user")==null)
		{
			resp.sendRedirect(req.getContextPath() + "/login");
		}
		else
		{
			String user = (String) session.getAttribute("user");
			String pass = (String) session.getAttribute("pass");
			
			resp.setContentType("text/plain; charset=UTF-8");
			
			try
			{				
				Store store = MailService.connecter(user, pass);
				List<MailResume> mails = MailService.listerMails(store);
				store.close();
				
				Collections.reverse(mails);
				req.setAttribute("conversations", mails);
				req.setAttribute("conversationCount", mails.size());
				req.getRequestDispatcher("/WEB-INF/views/inbox.jsp").forward(req, resp);
			}
			catch(MessagingException e)
			{
				throw new ServletException(e);
			}
		}
		
	}

}
