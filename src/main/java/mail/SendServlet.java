package mail;

import java.io.IOException;

import jakarta.mail.MessagingException;
import jakarta.mail.Store;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/send")
@MultipartConfig
public class SendServlet extends HttpServlet 
{

	private static final long serialVersionUID = 1L;
	
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		HttpSession session = req.getSession(false);
		if(session == null || session.getAttribute("user") == null)
		{
			resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}
		
		req.setCharacterEncoding("UTF-8");
		String to = req.getParameter("to");
		System.out.println("DESTINATAIRE RECU = [" + to + "]");
		String sujet = req.getParameter("subject");
		String corps = req.getParameter("body");
		
		if(to == null || to.isEmpty() || !to.contains("@"))
		{
			resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		if(sujet == null)
		{
			sujet = "";
		}
		if(corps == null)
		{
			corps = "";
		}
		
		String user = (String) session.getAttribute("user");
		String from = user.contains("@") ? user : user + "@yuuki.mg";

		MimeMessage msg;
		try
		{
		    msg = MailService.envoyer(from, to, sujet, corps);
		}
		catch (jakarta.mail.SendFailedException e)
		{
		    e.printStackTrace();
		    resp.sendError(
		        HttpServletResponse.SC_BAD_REQUEST,
		        e.getMessage()
		    );
		    return;
		}
		catch (MessagingException e)
		{
		    e.printStackTrace();
		    resp.sendError(
		        HttpServletResponse.SC_BAD_GATEWAY,
		        e.getMessage()
		    );
		    return;
		}
		try
		{
		    Store store = MailService.connecter(user, (String) session.getAttribute("pass"));
		    MailService.sauverEnvoye(store, msg);
		    store.close();
		}
		catch (MessagingException e)
		{
		    e.printStackTrace();
		}

		resp.setStatus(HttpServletResponse.SC_OK);
	}
	

}
