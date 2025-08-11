package com.svt.FIMWPojo;

public class Header {
	
   private String ResponseHeader;

public String getResponseHeader() {
	return ResponseHeader;
}

public void setResponseHeader(String responseHeader) {
	ResponseHeader = responseHeader;
}

@Override
public String toString() {
	return "Header [ResponseHeader=" + ResponseHeader + "]";
}
   
}
