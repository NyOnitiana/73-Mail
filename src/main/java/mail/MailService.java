package mail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import jakarta.mail.Address;
import jakarta.mail.BodyPart;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class MailService {
	public static Store connecter(String utilisateur, String motDePasse) throws MessagingException
	{
		Properties props = new Properties();
		props.put("mail.store.protocol", "imap");
		props.put("mail.imap.host", "127.0.0.1");
		props.put("mail.imap.port", "143");
		
		
		Session session = Session.getInstance(props);

		Store store = session.getStore("imap");
		store.connect(utilisateur, motDePasse);
			
		return store;
	}
	
	public static List<MailResume> listerMails(Store store) throws MessagingException
	{
		ArrayList<MailResume> mailList = new ArrayList<MailResume> ();
		int num;
		String from, subject, date;
		Folder dossier = store.getFolder("INBOX");
		dossier.open(Folder.READ_ONLY);
		try
		{
			for (Message m : dossier.getMessages())
			{
				num = m.getMessageNumber();
				Address[] address = m.getFrom();
				if(address != null && address.length > 0)
				{
					from = address[0].toString();
				}
				else
				{
					from = "inconnue";
				}
				String s = m.getSubject();
				if(s!= null)
				{
					subject = s;
				}
				else
				{
					subject = "sans sujet";
				}
				date = String.valueOf(m.getSentDate());
				
				MailResume mr = new MailResume(num, from, subject, date);
				mailList.add(mr);
			}	
		}
		finally
		{
			dossier.close();			
		}
		
		return mailList;
	}
	
	static String extraireTexte(Part p) throws MessagingException, IOException
	{
		if(p.isMimeType("text/plain"))
		{
			return (String) p.getContent();
		}
		if(p.isMimeType("multipart/*"))
		{
			Multipart mp = (Multipart) p.getContent();
			for(int i = 0; i < mp.getCount(); i++)
			{
				BodyPart partie = mp.getBodyPart(i);
				String texte = extraireTexte(partie);
				if (!texte.isEmpty())
					return texte;
			}
		}
		return "";
	}
	
	public static String lireMail(Store store, int num) throws MessagingException, IOException
	{
		Folder dossier = store.getFolder("INBOX");
		Message m;
		String texte;
		dossier.open(Folder.READ_ONLY);
		
		try
		{
			m = dossier.getMessage(num);
			texte = extraireTexte(m);
		}
		finally
		{
			dossier.close();
		}
		return texte;
	}
	
	public static void envoyer(String from, String to, String sujet, String corps) throws MessagingException
	{
		Properties props = new Properties();
		props.put("mail.smtp.host", "127.0.0.1");
		props.put("mail.smtp.port", "25");
		Session session = Session.getInstance(props);		
			
		MimeMessage msg = new MimeMessage(session);
		msg.setFrom(new InternetAddress(from));
		msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
		msg.setSubject(sujet, "UTF-8");;
		msg.setText(corps, "UTF-8");
		Transport.send(msg);

	}
}
