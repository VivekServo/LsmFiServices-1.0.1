package com.svt.FIMWPojo;

public class MainFIPojo {
	
	private String MessageType;
    private String ProcCode;
    private String ActCode;
    private SOAPMessage SOAPMessage;
    
	public String getMessageType() {
		return MessageType;
	}
	public void setMessageType(String messageType) {
		MessageType = messageType;
	}
	public String getProcCode() {
		return ProcCode;
	}
	public void setProcCode(String procCode) {
		ProcCode = procCode;
	}
	public String getActCode() {
		return ActCode;
	}
	public void setActCode(String actCode) {
		ActCode = actCode;
	}
	public SOAPMessage getSOAPMessage() {
		return SOAPMessage;
	}
	public void setSOAPMessage(SOAPMessage sOAPMessage) {
		SOAPMessage = sOAPMessage;
	}
	@Override
	public String toString() {
		return "MainFIPojo [MessageType=" + MessageType + ", ProcCode=" + ProcCode + ", ActCode=" + ActCode
				+ ", SOAPMessage=" + SOAPMessage + "]";
	}
        
}
