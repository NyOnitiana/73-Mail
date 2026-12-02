package mail;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.mail.Store;
import jakarta.mail.MessagingException;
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
		
		if(saisie == null || pass == null)
		{
			req.setAttribute("error", "Identifiant ou mot de passe incorrect");
			req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
			return;
		}
		saisie = saisie.trim();
		
		List<String> candidats = new ArrayList<String>();
		candidats.add(saisie);
		if(saisie.endsWith("@73mail.mg"))
		{
			candidats.add(saisie.substring(0, saisie.indexOf('@')));
		}
		else if(!saisie.contains("@"))
		{
			candidats.add(saisie + "@73mail.mg");
		}
		
		String loginOk = null;
		
		for(String candidat : candidats)
		{
			try
			{
				Store store = MailService.connecter(candidat, pass);
				store.close();
				loginOk = candidat;
				break;
			}
			catch(MessagingException e)
			{
				continue;
			}
		}
		
		if(loginOk == null)
		{
			req.setAttribute("error", "Identifiant ou mot de passe incorrect");
			req.getRequestDispatcher("WEB-INF/views/login.jsp").forward(req, resp);
			return;
		}

				// Identifiant utilisé par 73-Chat
		String chatUser = loginOk;
		
		// Si loginOk contient une adresse email,
		// récupérer uniquement la partie avant @
		int atIndex = chatUser.indexOf('@');
		
		if (atIndex >= 0)
		{
		    chatUser = chatUser.substring(0, atIndex);
		}
		
		// Uniformiser en minuscules
		chatUser = chatUser.toLowerCase(Locale.ROOT);

		
		HttpSession session = req.getSession();
		session.setAttribute("user", loginOk);
		session.setAttribute("pass", pass);

		session.setAttribute("chatUser", chatUser);
		
		resp.sendRedirect(req.getContextPath() + "/inbox");
	}
}
