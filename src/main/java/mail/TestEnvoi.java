package mail;

import java.util.Properties;

import jakarta.mail.MessagingException;

public class TestEnvoi 
{
	public static void main(String[] args)
	{
		Properties props = new Properties();
		props.put("mail.smtp.host", "127.0.0.1");
		props.put("mail.smtp.port", "25");
		
		try
		{
			MailService.envoyer("nyonitiana@73mail.mg", "nyonitiana@73mail.mg", "test service", "via MailService");
		}
		catch (MessagingException e)
		{
			e.printStackTrace();
		}
	}

}
