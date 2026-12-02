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

@WebServlet("/conversation")
public class ReadServlet extends HttpServlet 
{

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		int num;
		String dossier;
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
			dossier = req.getParameter("folder");
			if(!"Sent".equals(dossier))
			{
				dossier = "INBOX";
			}
		}
		catch(NumberFormatException e)
		{
			resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Mail introuvable");
			return;
		}
		
		try
		{
			Store store = MailService.connecter(user, pass);
			MailMessage msg = MailService.lireMessage(store, dossier, num);
			
			//Charger l'original et ses reponses
			List<MailMessage> messages = MailService.lireConversation(store, dossier, num);
			store.close();
			
			// Information de la conversation
			req.setAttribute("conversation", new MailResume(num, msg.getSenderName(), msg.getSubject(), "", msg.getDateLabel(), true, false));
			req.setAttribute("currentFolder", dossier);
			
			//Liste complete des messages
			req.setAttribute("messages", messages);
			
			//Nombre reel de messages
			req.setAttribute("messageCount", messages.size());
			
			//Destinataire de la reponse = expediteur du mail original
			req.setAttribute("replyRecipientName", msg.getSenderEmail());
			req.setAttribute("replyRecipientEmail", msg.getSenderName());
			
			req.getRequestDispatcher("/WEB-INF/views/conversation.jsp").forward(req, resp);
		}
		catch (MessagingException e)
		{
			throw new ServletException(e);
		}
	}
}
