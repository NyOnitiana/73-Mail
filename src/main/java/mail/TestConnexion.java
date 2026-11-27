package mail;

import java.io.IOException;
import java.util.List;

import jakarta.mail.MessagingException;
import jakarta.mail.Store;

public class TestConnexion
{
	public static void main(String[] args)
	{
		String utilisateur = "nyonitiana";
		String motDePasse = "Dandadan.";

		try
		{
			// 1. connexion
			Store store = MailService.connecter(utilisateur, motDePasse);
			System.out.println("Connecte !");

			// 2. liste des mails
			List<MailResume> liste = MailService.listerMails(store);
			System.out.println(liste.size() + " mails");
			for (MailResume r : liste)
			{
				System.out.println(r.getNum() + " | " + r.getFrom() + " | " + r.getSubject() + " | " + r.getDate());
			}

			// 3. lecture d'un mail (le dernier)
			if (!liste.isEmpty())
			{
				int dernier = liste.get(liste.size() - 1).getNum();
				System.out.println("----- mail " + dernier + " -----");
				System.out.println(MailService.lireMail(store, dernier));
			}

			store.close();
		}
		catch (MessagingException e)
		{
			e.printStackTrace();
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}
}