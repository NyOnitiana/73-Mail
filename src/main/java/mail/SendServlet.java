package mail;

import java.io.IOException;

import jakarta.mail.MessagingException;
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
		String from = user + "@73mail.mg";
		
		try
		{
			MailService.envoyer(from, to, sujet, corps);
			resp.setStatus(HttpServletResponse.SC_OK);
		}
		
		catch(MessagingException e)
		{
			resp.sendError(HttpServletResponse.SC_BAD_GATEWAY);
		}
	}
	

}
