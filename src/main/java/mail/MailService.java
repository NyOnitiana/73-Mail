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
	
	//lister mail dans la corbeille
	public static List<MailMessage> listerTrash(Store store) throws MessagingException, IOException
	{
		List<MailMessage> liste = new ArrayList<>();
		
		Folder dossier = store.getFolder("Trash");
		
		//verifier si le dossier existe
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
				
				//Extraire le contenu
				String contenu = extraireTexte(m);
				
				//sujet
				String sujet = m.getSubject();
				if(sujet==null || sujet.isEmpty())
				{
					sujet = "(sans sujet)";
				}
				
				//expediteur
				String nom = "inconnu";
				String adresse = "";
				Address[] auteurs = m.getFrom();
				if(auteurs!=null && auteurs.length > 0 && auteurs[0] instanceof InternetAddress)
				{
					InternetAddress ia = (InternetAddress) auteurs[0];
					adresse = ia.getAddress();
					
					nom = ia.getPersonal();
					if(nom == null && adresse.contains("@"))
					{
						nom = adresse.substring(0, adresse.indexOf('@'));
					}
					else if(adresse != null)
					{
						nom = adresse;
					}
				}
				
				//date
				String dateLabel = "";
				String dateISO = "";
				
				Date date = m.getSentDate();
				if(date == null)
				{
					date = m.getReceivedDate();
				}
				if(date != null)
				{
					dateLabel = new SimpleDateFormat("d MMM yyyy HH:mm", Locale.FRENCH).format(date);
					dateISO = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX").format(date);
				}
				
				//apercu
				String apercu = contenu.replace("\r", " ").replace("\n", " ").trim();
				if(apercu.length() > 100)
				{
					apercu = apercu.substring(0, 100);
				}
				
				//creer l'objet MailMessage
				MailMessage mail = new MailMessage(num, sujet, nom, adresse, dateLabel, dateISO, apercu, contenu);
				
				liste.add(mail);
			}
		}
		finally
		{
			dossier.close(false);
		}
		
		Collections.reverse(liste);
		return liste;
	}
	
	//Lire une conversation
	public static List<MailMessage> lireConversation(Store store, String dossierOriginal, int numOriginal) throws MessagingException, IOException
	{
		List<MailMessage> messages = new ArrayList<>();
		
		//Lire le message original
		MailMessage original = lireMessage(store, dossierOriginal, numOriginal);
		messages.add(original);
		
		String sujetOriginal = normaliserSujet(original.getSubject());
		String expediteurOriginal = original.getSenderEmail();
		if(expediteurOriginal == null || expediteurOriginal.isEmpty())
		{
			return messages;
		}
		
		Folder sent = store.getFolder("Sent");
		
		if(!sent.exists())
		{
			return messages;
		}
		
		sent.open(Folder.READ_ONLY);
		
		try
		{
			Message[] envoyes = sent.getMessages();
			
			for(Message m : envoyes)
			{
				//sujet du message envoye
				String sujetEnvoye = m.getSubject();
				if(sujetEnvoye==null)
				{
					sujetEnvoye="";
				}
				
				//verifier si le sujetcorrespond au mail original
				if(!normaliserSujet(sujetEnvoye).equals(sujetOriginal))
				{
					continue;
				}
				
				//verifier si le mail a ete envoye a l'expediteur original
				Address[] destinataires = m.getRecipients(Message.RecipientType.TO);
				
				boolean destinataireCorrespond = false;
				if(destinataires != null)
				{
					for(Address adresse : destinataires)
					{
						if(adresse instanceof InternetAddress)
						{
							String email = ((InternetAddress) adresse).getAddress();
							
							if(email != null && email.equalsIgnoreCase(expediteurOriginal))
							{
								destinataireCorrespond = true;
								break;
							}
						}
					}
				}
				
				if(!destinataireCorrespond)
				{
					continue;
				}
				
				//COnstruire le message envoye
				String contenu = extraireTexte(m);
				String nom = "Moi";
				String email="";
				
				Address[] auteurs = m.getFrom();
				
				if(auteurs!= null && auteurs.length > 0 && auteurs[0] instanceof InternetAddress)
				{
					InternetAddress ia = (InternetAddress) auteurs[0];
					
					email = ia.getAddress();
					
					if(ia.getPersonal()!=null && !ia.getPersonal().isEmpty())
					{
						nom = ia.getPersonal();
					}
					else if(email != null && email.contains("@"))
					{
						nom = email.substring(0, email.indexOf('@'));
					}
				}
				
				String dateLabel = "";
				String dateISO = "";
				
				Date date = m.getSentDate();
				if(date != null)
				{
					dateLabel = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.FRENCH).format(date);
					dateISO = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX").format(date);
				}
				
				String preview = contenu.replace("\r", " ").replace("\n", " ").trim();
				
				preview = preview.substring(0, Math.min(preview.length(), 100));
				
				MailMessage reponse = new MailMessage(m.getMessageNumber(), sujetEnvoye, nom, email, dateLabel, dateISO, preview, contenu);
				
				messages.add(reponse);
			}
		}
		finally
		{
			sent.close();
		}
		
		//Trier les messages chronologiquement
	    messages.sort((a, b) -> {
	        String dateA = a.getDateISO();
	        String dateB = b.getDateISO();

	        if (dateA == null || dateA.isEmpty()) {
	            return -1;
	        }

	        if (dateB == null || dateB.isEmpty()) {
	            return 1;
	        }

	        return dateA.compareTo(dateB);
	    });
        
	    return messages;
	}
	
	//Normaliser le sujet pour comparer "Re: test" avec "test"
	private static String normaliserSujet(String sujet)
	{
		if(sujet == null)
		{
			return "";
		}
		
		sujet = sujet.trim();
		//Retirer les prefixe Re: successifs
		while(sujet.toLowerCase(Locale.ROOT).startsWith("re:"))
		{
			sujet = sujet.substring(3).trim();
		}
		
		return sujet.toLowerCase();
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
	
	//suppression de message
	public static void supprimerMail(Store store, String currentFolder, int id) throws MessagingException
	{
		Folder source = store.getFolder(currentFolder);
		Folder trash = store.getFolder("Trash");
		
		if(currentFolder.equals("Trash"))
		{
			source.open(Folder.READ_WRITE);
			try
			{
				Message msg = source.getMessage(id);
				msg.setFlag(Flags.Flag.DELETED, true);
			}
			finally
			{
				if(source.isOpen())
				{
					source.close(true);
				}
			}
			
		}
		else if(currentFolder.equals("INBOX") || currentFolder.equals("Sent"))
		{
			if(!trash.exists())
			{
				trash.create(Folder.HOLDS_MESSAGES);				
			}
			
			source.open(Folder.READ_WRITE);
			trash.open(Folder.READ_WRITE);
			
			try
			{
				Message msg = source.getMessage(id);
				//creer une copie
				MimeMessage copie = new MimeMessage((MimeMessage) msg);
				
				//memoriser le dossier d'origine
				copie.setHeader("X-Original-Folder", currentFolder);
				
				//conserver les indicateurs du message
				copie.setFlags(msg.getFlags(), true);
				
				//ajouter la copie dans trash
				copie.saveChanges();
				trash.appendMessages(new Message[] { copie });
				
				//supprimer le message original
				msg.setFlag(Flags.Flag.DELETED, true);
			}
			finally
			{
				if(trash.isOpen())
				{
					trash.close(false);
				}
				if(source.isOpen())
				{
					source.close(true);
				}
			}
		}
	}
	
	//restauration de message
	public static void restaurerMail(Store store, int id) throws MessagingException
	{
		Folder trash = store.getFolder("Trash");
		trash.open(Folder.READ_WRITE);
		
		Folder destination = null;
		
		try
		{
			//Recuperer le message dans Trash
			Message msg = trash.getMessage(id);
			
			//recuperer le dossier d'origine
			String[] originalFolder = msg.getHeader("X-Original-Folder");
			
			if(originalFolder == null || originalFolder.length == 0)
			{
				throw new MessagingException("Dossier d'origine introuvable");
			}
			
			String dossierNom = originalFolder[0];
			
			//verifier que le dosssier est autorise
			if(!dossierNom.equals("INBOX") && !dossierNom.equals("Sent"))
			{
				throw new MessagingException("Dossier d'origine invalide");
			}
			
			destination = store.getFolder(dossierNom);
			
			//creer une copie du messsage
			MimeMessage copie = new MimeMessage((MimeMessage) msg);
			
			//retirer l'en-tete utilise pour la restauration
			copie.removeHeader("X-Original-Folder");;
			
			//conserver les indicateurs
			copie.setFlags(msg.getFlags(), true);
			destination.appendMessages(new Message[] { copie });
			
			//supprimer le message de trash
			msg.setFlag(Flags.Flag.DELETED, true);
		}
		finally
		{
			if(destination != null && destination.isOpen())
			{
				destination.close(false);
			}
			if(trash.isOpen())
			{
				trash.close(true);
			}
		}
	}
}