package com.svt.FIMWPojo;

public class FIXML {
	
	private String schemaLocation;
    private Header Header;
    private BodyContent Body;
    
	public String getSchemaLocation() {
		return schemaLocation;
	}
	public void setSchemaLocation(String schemaLocation) {
		this.schemaLocation = schemaLocation;
	}
	public Header getHeader() {
		return Header;
	}
	public void setHeader(Header header) {
		Header = header;
	}
	public BodyContent getBody() {
		return Body;
	}
	public void setBody(BodyContent body) {
		Body = body;
	}
	@Override
	public String toString() {
		return "FIXML [schemaLocation=" + schemaLocation + ", Header=" + Header + ", Body=" + Body + "]";
	}
    
}
