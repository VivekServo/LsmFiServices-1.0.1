package com.svt.FIMWPojo;

public class ResponseMessageInfo {
	
	private String BankId;
	private String TimeZone;
	private String MessageDateTime;
	
	public String getBankId() {
		return BankId;
	}
	public void setBankId(String bankId) {
		BankId = bankId;
	}
	public String getTimeZone() {
		return TimeZone;
	}
	public void setTimeZone(String timeZone) {
		TimeZone = timeZone;
	}
	public String getMessageDateTime() {
		return MessageDateTime;
	}
	public void setMessageDateTime(String messageDateTime) {
		MessageDateTime = messageDateTime;
	}
	@Override
	public String toString() {
		return "ResponseMessageInfo [BankId=" + BankId + ", TimeZone=" + TimeZone + ", MessageDateTime="
				+ MessageDateTime + "]";
	}

}
