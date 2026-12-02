package mail;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class BaseDeDonnees 
{
	private static final String URL = "jdbc:mysql://localhost:3306/mail73?useSSL=false&allowPublicKeyRetrieval=true";
	private static final String UTILISATEUR = "mail73_app";
	private static final String MOT_DE_PASSE = "mail73";
	
	public static Connection connecter() throws SQLException
	{
	    try
	    {
	        Class.forName("com.mysql.cj.jdbc.Driver");
	    }
	    catch (ClassNotFoundException e)
	    {
	        throw new SQLException("Pilote MySQL introuvable dans WEB-INF/lib", e);
	    }
	    return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
	}
}
