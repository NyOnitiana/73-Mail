package mail;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet
{

	private static final long serialVersionUID = 1L;
	
	private static final Set<String> RESERVES = Set.of("root", "postmaster", "admin", "administrator", "mailer-daemon", "nobody", "abuse", "nyonitiana", "vmail", "www-data", "mysql");
	
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
	}
	
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
	{
		String user = req.getParameter("user");
		String pass = req.getParameter("pass");
		String pass2 = req.getParameter("pass2");
		
		String erreur = null;
		if(user == null || pass == null || pass2 == null)
		{
			erreur = "Formulaire incomplet";

		}
		else if (!user.matches("[a-z][a-z0-9._-]{2,30}"))
		{
			erreur = "Identifiant invalide";
		}
		else if(RESERVES.contains(user))
		{
			erreur = "Cet identifiant n'est pas disponible";
		}
		else if(pass.length() < 8)
		{
			erreur = "Mot de passe trop court (8 caracteres minimum)";
		}
		else if(!pass.equals(pass2))
		{
			erreur = "Les mots de passe ne correspondent pas";
		}
		
		if(erreur != null)
		{
			req.setAttribute("erreur", erreur);
			req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
			return;
		}
		
		try
		{
			if(UtilisateurDAO.creer(user, pass))
			{
				req.setAttribute("message","Compte cree, tu peux te connecter");
				req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
			}
			else
			{
				req.setAttribute("erreur", "Cet identifiant n'est pas disponible");
				req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
			}
		}
		catch(SQLException e)
		{
			throw new ServletException(e);
		}
	}

}
