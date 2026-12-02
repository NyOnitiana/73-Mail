package mail;

public class MailEnvoye 
{
	private int id;
	private String recipient, subject, preview, dateLabel;
	
	public MailEnvoye(int id, String recipient, String subject, String preview, String dateLabel)
	{
		this.id = id;
		this.recipient = recipient;
		this.subject = subject;
		this.preview = preview;
		this.dateLabel = dateLabel;
	}
	
	public int getId()
	{
		return id;
	}
	public String getRecipient()
	{
		return recipient;
	}
	public String getSubject()
	{
		return subject;
	}
	public String getPreview()
	{
		return preview;
	}
	public String getDateLabel()
	{
		return dateLabel;
	}
}
