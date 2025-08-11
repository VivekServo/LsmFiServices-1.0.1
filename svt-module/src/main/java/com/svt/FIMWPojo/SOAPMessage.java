package com.svt.FIMWPojo;

public class SOAPMessage {
	
	 private Envelope Envelope;

	public Envelope getEnvelope() {
		return Envelope;
	}

	public void setEnvelope(Envelope envelope) {
		Envelope = envelope;
	}

	@Override
	public String toString() {
		return "SOAPMessage [Envelope=" + Envelope + "]";
	}
	 
}
