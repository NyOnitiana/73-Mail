package mail;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import jakarta.mail.Address;
import jakarta.mail.BodyPart;
import jakarta.mail.Flags;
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
	//connexion à Dovecot (IMAP)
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

	//liste des mails de la boîte de réception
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
				mailList.add(new MailResume(num, from, subject, "", date, m.isSet(Flags.Flag.SEEN), m.isSet(Flags.Flag.FLAGGED)));
			}
		}
		finally
		{
			dossier.close();
		}

		return mailList;
	}
	
	public static MailMessage lireMessage(Store store, String dossierNom, int num) throws MessagingException, IOException
	{
		String contenu, sujet, nom, adresse, dateLabel, dateISO, apercu;
		nom = "inconnu";
		adresse = "";
		dateLabel = "";
		dateISO = "";
		Folder dossier = store.getFolder(dossierNom);
		dossier.open(Folder.READ_WRITE);
		
		try
		{
			Message m = dossier.getMessage(num);
			contenu = MailService.extraireTexte(m);
			sujet = m.getSubject();
			if(sujet == null || sujet.isEmpty())
			{
				sujet = "(sans sujet)";
			}
			
			Address[] auteurs = m.getFrom();
			if(auteurs != null && auteurs.length > 0 && auteurs[0] instanceof InternetAddress)
			{
				InternetAddress ia = (InternetAddress) auteurs[0];
				if(ia.getAddress() != null)
				{
					adresse = ia.getAddress();
				}
				nom = ia.getPersonal();
				if(nom == null || nom.isEmpty())
				{
					if(adresse.contains("@"))
					{
						nom = adresse.substring(0, adresse.indexOf('@'));
					}
					else
					{
						nom = adresse;
					}
				}
			}
			
			Date envoi = m.getSentDate();
			if(envoi != null)
			{
				dateLabel = new SimpleDateFormat("d MMM yyyy HH:mm", Locale.FRENCH).format(envoi);
				dateISO = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX").format(envoi);
			}
			
			apercu = contenu.replace("\r", " ").replace("\n", " ");		
			if(apercu.length() > 100)
			{
				apercu = apercu.substring(0, 100);
			}
			
			return new MailMessage(num, sujet, nom, adresse, dateLabel, dateISO, apercu, contenu);
		}
		finally
		{
			dossier.close();
		}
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

	//envoi d'un mail (SMTP, Postfix)
	public static MimeMessage envoyer(String from, String to, String sujet, String corps) throws MessagingException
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
		msg.setSentDate(new java.util.Date());
		Transport.send(msg);
		return msg;
	}
	
	public static void sauverEnvoye(Store store, MimeMessage msg) throws MessagingException
	{
		Folder envoyes = store.getFolder("Sent");
		if(!envoyes.exists())
		{
			envoyes.create(Folder.HOLDS_MESSAGES);
		}
		msg.setFlag(Flags.Flag.SEEN, true);
		envoyes.appendMessages(new Message[] { msg });
	}
	
	public static List<MailEnvoye> listerEnvoyes(Store store) throws MessagingException
	{
		List<MailEnvoye> liste = new ArrayList<MailEnvoye>();
		SimpleDateFormat format = new SimpleDateFormat("d MMM HH:mm", Locale.FRENCH);
		
		Folder dossier = store.getFolder("Sent");
		if(!dossier.exists())
		{
			return liste;
		}
		dossier.open(Folder.READ_ONLY);
		
		try
		{
			for(Message m : dossier.getMessages())
			{
				int num = m.getMessageNumber();
		        String destinataire = "inconnu";

				Address[] dest = m.getRecipients(Message.RecipientType.TO);
				if(dest != null && dest.length > 0)
				{
					if(dest[0] instanceof InternetAddress)
					{
						String adr = ((InternetAddress) dest[0]).getAddress();
						if(adr != null && !adr.isEmpty())
						{
							destinataire = adr;
						}
					}
					else
					{
						destinataire = dest[0].toString();
					}
				}
				String sujet = m.getSubject();
				if(sujet == null || sujet.isEmpty())
				{
					sujet = "(sans sujet)";
				}
				
				String date = "";
				if(m.getSentDate() != null)
				{
					date = format.format(m.getSentDate());
				}
				
				liste.add(new MailEnvoye(num, destinataire, sujet, "", date));
			}
		}
		finally
		{
			dossier.close();
		}
		Collections.reverse(liste);
		return liste;
	}
}