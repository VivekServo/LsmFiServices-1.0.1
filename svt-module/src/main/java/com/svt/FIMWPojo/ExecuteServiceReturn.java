package com.svt.FIMWPojo;

public class ExecuteServiceReturn {
	
	 private String type;
	 private FIXML FIXML;
	 
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public FIXML getFIXML() {
		return FIXML;
	}
	public void setFIXML(FIXML fIXML) {
		FIXML = fIXML;
	}
	
	@Override
	public String toString() {
		return "ExecuteServiceReturn [type=" + type + ", FIXML=" + FIXML + "]";
	}

}
