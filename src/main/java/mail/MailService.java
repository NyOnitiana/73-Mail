package mail;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

public class MailService
{
	// ---------- connexion à Dovecot (IMAP) ----------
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

	// ---------- liste des mails de la boîte de réception ----------
	public static List<MailResume> listerMails(Store store) throws MessagingException
	{
		List<MailResume> mailList = new ArrayList<MailResume>();
		SimpleDateFormat format = new SimpleDateFormat("d MMM HH:mm", Locale.FRENCH);

		Folder dossier = store.getFolder("INBOX");
		dossier.open(Folder.READ_ONLY);

		try
		{
			for (Message m : dossier.getMessages())
			{
				int num = m.getMessageNumber();

				// expéditeur : le nom s'il existe, sinon la partie avant le @
				String from;
				Address[] address = m.getFrom();
				if (address != null && address.length > 0)
				{
					if (address[0] instanceof InternetAddress)
					{
						InternetAddress ia = (InternetAddress) address[0];
						String nom = ia.getPersonal();
						if (nom != null && !nom.isEmpty())
						{
							from = nom;
						}
						else
						{
							String adresse = ia.getAddress();
							if (adresse != null && adresse.contains("@"))
							{
								from = adresse.substring(0, adresse.indexOf('@'));
							}
							else
							{
								from = adresse;
							}
						}
					}
					else
					{
						from = address[0].toString();
					}
				}
				else
				{
					from = "inconnue";
				}
				if (from == null)
				{
					from = "inconnue";
				}

				// sujet
				String subject = m.getSubject();
				if (subject == null || subject.isEmpty())
				{
					subject = "(sans sujet)";
				}

				// date courte
				String date = "";
				if (m.getSentDate() != null)
				{
					date = format.format(m.getSentDate());
				}

				// preview vide, tous "lus", aucun favori (pour l'instant)
				mailList.add(new MailResume(num, from, subject, "", date, true, false));
			}
		}
		finally
		{
			dossier.close();
		}

		return mailList;
	}

	// ---------- lecture du texte d'un mail ----------
	public static String lireMail(Store store, int num) throws MessagingException, IOException
	{
		Folder dossier = store.getFolder("INBOX");
		dossier.open(Folder.READ_ONLY);

		String texte;
		try
		{
			Message m = dossier.getMessage(num);
			texte = extraireTexte(m);
		}
		finally
		{
			dossier.close();
		}
		return texte;
	}

	// cherche le premier texte lisible, y compris dans les mails à plusieurs parties
	static String extraireTexte(Part p) throws MessagingException, IOException
	{
		if (p.isMimeType("text/plain"))
		{
			return (String) p.getContent();
		}
		if (p.isMimeType("multipart/*"))
		{
			Multipart mp = (Multipart) p.getContent();
			for (int i = 0; i < mp.getCount(); i++)
			{
				BodyPart partie = mp.getBodyPart(i);
				String texte = extraireTexte(partie);
				if (!texte.isEmpty())
				{
					return texte;
				}
			}
		}
		return "";
	}

	// ---------- envoi d'un mail (SMTP, Postfix) ----------
	public static void envoyer(String from, String to, String sujet, String corps) throws MessagingException
	{
		Properties props = new Properties();
		props.put("mail.smtp.host", "127.0.0.1");
		props.put("mail.smtp.port", "25");
		Session session = Session.getInstance(props);

		MimeMessage msg = new MimeMessage(session);
		msg.setFrom(new InternetAddress(from));
		msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
		msg.setSubject(sujet, "UTF-8");
		msg.setText(corps, "UTF-8");
		Transport.send(msg);
	}
}