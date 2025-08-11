package com.svt.FIMWPojo;

public class Envelope {
	
	private Body Body;

	public Body getBody() {
		return Body;
	}

	public void setBody(Body body) {
		Body = body;
	}

	@Override
	public String toString() {
		return "Envelope [Body=" + Body + "]";
	}
	
}
