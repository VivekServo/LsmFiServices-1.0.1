package com.svt.FIMWPojo;

public class ResponseHeader {
	
	private String RequestMessageKey;
	private String ResponseMessageInfo;
	private String ResponseHeader;
	private String UBUSTransaction;
	private String HostTransaction;
	
	public String getRequestMessageKey() {
		return RequestMessageKey;
	}
	public void setRequestMessageKey(String requestMessageKey) {
		RequestMessageKey = requestMessageKey;
	}
	public String getResponseMessageInfo() {
		return ResponseMessageInfo;
	}
	public void setResponseMessageInfo(String responseMessageInfo) {
		ResponseMessageInfo = responseMessageInfo;
	}
	public String getResponseHeader() {
		return ResponseHeader;
	}
	public void setResponseHeader(String responseHeader) {
		ResponseHeader = responseHeader;
	}
	public String getUBUSTransaction() {
		return UBUSTransaction;
	}
	public void setUBUSTransaction(String uBUSTransaction) {
		UBUSTransaction = uBUSTransaction;
	}
	public String getHostTransaction() {
		return HostTransaction;
	}
	public void setHostTransaction(String hostTransaction) {
		HostTransaction = hostTransaction;
	}
	@Override
	public String toString() {
		return "ResponseHeader [RequestMessageKey=" + RequestMessageKey + ", ResponseMessageInfo=" + ResponseMessageInfo
				+ ", ResponseHeader=" + ResponseHeader + ", UBUSTransaction=" + UBUSTransaction + ", HostTransaction="
				+ HostTransaction + "]";
	}

}
