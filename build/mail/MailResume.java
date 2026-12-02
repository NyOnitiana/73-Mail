package mail;

public class MailResume
{
	private int id;
	private String senderName;
	private String subject;
	private String preview;
	private String dateLabel;
	private boolean read;
	private boolean starred;

	public MailResume(int id, String senderName, String subject,
			String preview, String dateLabel, boolean read, boolean starred)
	{
		this.id = id;
		this.senderName = senderName;
		this.subject = subject;
		this.preview = preview;
		this.dateLabel = dateLabel;
		this.read = read;
		this.starred = starred;
	}

	public int getId()
	{
		return id;
	}

	public String getSenderName()
	{
		return senderName;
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

	public boolean isRead()
	{
		return read;
	}

	public boolean isStarred()
	{
		return starred;
	}
}