package mail;

import java.sql.SQLException;

public class TestBase 
{
	public static void main(String[] args)
	{
		try
		{
		    System.out.println(UtilisateurDAO.creer("marie", "motdepasse123"));  // true
		    System.out.println(UtilisateurDAO.creer("marie", "autrechose"));     // false
		}
		catch (SQLException e)
		{
		    e.printStackTrace();
		}
	}
}
