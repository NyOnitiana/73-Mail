package model;

import java.sql.Timestamp;

public class Message {
	private long id;
	private String sender;
	private String recipient;
	private String text;
	private Timestamp sentAt;
	
	public Message() {
		
	}
	
    public Message(String sender, String recipient, String text) {
        this.sender = sender;
        this.recipient = recipient;
        this.text = text;
    }
    
	public long getId() {
		return id;
	}
	public void setId(long Id) {
		this.id = Id;
	}
	
	public String getSender() {
		return sender;
	}
	public void setSender(String Sender) {
		this.sender = Sender;
	}
	
	public String getRecipient() {
		return recipient;
	}
	public void setRecipient(String Recipient) {
		this.recipient = Recipient;
	}
	
	public String getText() {
		return text;
	}
	public void setText(String Text) {
		this.text = Text;
	}
	public Timestamp getSentat() {
		return sentAt;
	}
	public void setSentat(Timestamp Sentat) {
		this.sentAt = Sentat;
	}
}