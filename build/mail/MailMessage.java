package mail;

public class MailMessage 
{
	private int id;
	private String subject;
	private String senderName;
	private String senderEmail;
	private String dateLabel;
	private String dateISO;
	private String preview;
	private String content;
	
	public MailMessage(int id, String subject, String senderName, String senderEmail, String dateLabel, String dateISO, String preview, String content)
	{
		this.id = id;
		this.subject = subject;
		this.senderName = senderName;
		this.senderEmail = senderEmail;
		this.dateLabel = dateLabel;
		this.dateISO = dateISO;
		this.preview = preview;
		this.content = content;
	}
	
	public String getSenderInitial()
	{
		if(senderName == null || senderName.isEmpty())
		{
			return "?";
		}
		return senderName.substring(0, 1).toUpperCase();
	}
	
	public int getId()
	{
		return id;
	}
	public String getSubject()
	{
		return subject;
	}
	public String getSenderName()
	{
		return senderName;
	}
	public String getSenderEmail()
	{
		return senderEmail;
	}
	public String getDateLabel()
	{
		return dateLabel;
	}
	public String getDateISO()
	{
		return dateISO;
	}
	public String getPreview()
	{
		return preview;
	}
	public String getContent()
	{
		return content;
	}
}
