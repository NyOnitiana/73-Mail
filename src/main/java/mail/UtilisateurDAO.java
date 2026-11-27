package mail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import org.mindrot.jbcrypt.BCrypt;


public class UtilisateurDAO 
{
	public static boolean creer(String login, String motDePasse) throws SQLException
	{
		String hash = BCrypt.hashpw(motDePasse, BCrypt.gensalt());
		String sql = "INSERT INTO utilisateurs (login, mot_de_passe) VALUES (?, ?)";
		
		try (Connection c = BaseDeDonnees.connecter();
				PreparedStatement ps = c.prepareStatement(sql))
		{
			ps.setString(1, login);
			ps.setString(2, hash);
			ps.executeUpdate();
			
			return true;
		}
		catch(SQLIntegrityConstraintViolationException e)
		{
			return false; 
		}
	}
}
