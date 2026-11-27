package mail;

public class MailResume {
	private int num;
	private String from;
	private String subject;
	private String date;
	
	public MailResume(int num, String from, String subject, String date)
	{
		this.num = num;
		this.from = from;
		this.subject = subject;
		this.date = date;
	}
	
	public int getNum()
	{
		return num;
	}
	public String getFrom()
	{
		return from;
	}
	public String getSubject()
	{
		return subject;
	}
	public String getDate()
	{
		return date;
	}
}
